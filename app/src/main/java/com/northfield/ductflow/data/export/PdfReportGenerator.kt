package com.northfield.ductflow.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.ductflow.domain.ProjectLoadSummary
import com.northfield.ductflow.domain.ScheduleCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

class ExportCoordinator(private val context: Context) {
    private val exportDir: File
        get() = File(context.cacheDir, "exports").apply { mkdirs() }

    suspend fun writeCsvFile(summary: ProjectLoadSummary): Uri =
        withContext(Dispatchers.IO) {
            val slug = safeFileSlug(summary.project.name)
            val file = File(exportDir, "$slug-duct-schedule.csv")
            file.writeText(ScheduleCodec.exportCsv(summary), Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

    suspend fun writePermitPdfFile(summary: ProjectLoadSummary): Uri =
        withContext(Dispatchers.IO) {
            val slug = safeFileSlug(summary.project.name)
            val file = File(exportDir, "$slug-manual-j-d-report.pdf")
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
            val page = doc.startPage(pageInfo)
            val paints = PdfPaints()

            drawPdfHeader(page.canvas, summary, paints)
            var y = drawSummarySection(page.canvas, summary, paints, startY = 112f)
            y = drawRoomScheduleSection(page.canvas, summary, paints, startY = y)
            drawEquipmentSection(page.canvas, summary, paints, startY = y)
            page.canvas.drawText(
                "Generated offline by DuctFlow CAD Studio · Northfield Software LTD",
                32f,
                764f,
                paints.footer,
            )

            doc.finishPage(page)
            file.outputStream().use { out -> doc.writeTo(out) }
            doc.close()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

    private fun drawPdfHeader(
        canvas: Canvas,
        summary: ProjectLoadSummary,
        paints: PdfPaints,
    ) {
        canvas.drawRect(0f, 0f, 612f, 84f, paints.headerBg)
        canvas.drawRect(0f, 80f, 612f, 84f, paints.accent)
        canvas.drawText("DuctFlow Permit Heat-Load & Duct Report", 32f, 36f, paints.title)
        canvas.drawText(
            "${summary.project.name}  |  ${summary.project.climateZone.label}",
            32f,
            58f,
            paints.subHeader,
        )
    }

    private fun drawSummarySection(
        canvas: Canvas,
        summary: ProjectLoadSummary,
        paints: PdfPaints,
        startY: Float,
    ): Float {
        var y = startY
        val tons = String.format(Locale.US, "%.2f", summary.designTons)
        val friction = String.format(Locale.US, "%.2f", summary.project.targetFrictionRate)
        val trunk = summary.mainTrunkDuct
        canvas.drawText("1. Manual J Block-Load & Static Pressure Summary", 32f, y, paints.section)
        y += 18f
        canvas.drawText(
            "Total Cooling: ${summary.totalCoolingBtu} BTU/h ($tons Tons)   " +
                "Sensible: ${summary.totalSensibleCoolingBtu}   Latent: ${summary.totalLatentCoolingBtu}",
            32f,
            y,
            paints.mono,
        )
        y += 15f
        canvas.drawText(
            "Total Heating: ${summary.totalHeatingBtu} BTU/h   " +
                "Supply CFM: ${summary.totalSupplyCfm}   Return CFM: ${summary.totalReturnCfm}",
            32f,
            y,
            paints.mono,
        )
        y += 15f
        canvas.drawText(
            "Main Supply Trunk @ $friction in.wc/100ft: ${trunk.standardRoundDiameterIn}\" Rd / " +
                "${trunk.rectangularWidthIn}x${trunk.rectangularHeightIn}\" Rect (${trunk.velocityFpm} FPM)",
            32f,
            y,
            paints.mono,
        )
        y += 22f
        canvas.drawLine(32f, y, 580f, y, paints.rule)
        return y + 20f
    }

    private fun drawRoomScheduleSection(
        canvas: Canvas,
        summary: ProjectLoadSummary,
        paints: PdfPaints,
        startY: Float,
    ): Float {
        var y = startY
        canvas.drawText("2. Room-by-Room Load & Manual D Fabrication Schedule", 32f, y, paints.section)
        y += 18f
        val header = String.format(
            Locale.US,
            "%-18s %6s %8s %8s %6s %5s %8s %7s",
            "Zone",
            "SqFt",
            "CoolBTU",
            "HeatBTU",
            "CFM",
            "Regs",
            "Branch",
            "FPM",
        )
        canvas.drawText(header, 32f, y, paints.mono)
        y += 8f
        canvas.drawLine(32f, y, 580f, y, paints.rule)
        y += 14f

        for (row in summary.roomResults.take(22)) {
            val branch = "${row.branchDuct.standardRoundDiameterIn}\"/" +
                "${row.branchDuct.rectangularWidthIn}x${row.branchDuct.rectangularHeightIn}"
            val line = String.format(
                Locale.US,
                "%-18s %6.0f %8d %8d %6d %5d %8s %7d",
                row.room.name.take(17),
                row.room.floorAreaSqFt,
                row.totalCoolingBtu,
                row.heatingBtu,
                row.supplyCfm,
                row.registerCount,
                branch,
                row.branchDuct.velocityFpm,
            )
            canvas.drawText(line, 32f, y, paints.mono)
            y += 15f
        }

        y += 10f
        canvas.drawLine(32f, y, 580f, y, paints.rule)
        return y + 20f
    }

    private fun drawEquipmentSection(
        canvas: Canvas,
        summary: ProjectLoadSummary,
        paints: PdfPaints,
        startY: Float,
    ) {
        var y = startY
        canvas.drawText("3. Heat Pump Staging & Static Headroom Matrix", 32f, y, paints.section)
        y += 18f
        for (eq in summary.equipmentComparison) {
            val headroom = String.format(Locale.US, "%.2f", eq.staticPressureHeadroomWc)
            canvas.drawText(
                "${eq.stageName}: ${eq.ratedTons}T | Part-Load ${eq.partLoadCfm} CFM | " +
                    "Headroom $headroom in.wc | ${eq.annualEnergyDelta}",
                32f,
                y,
                paints.body,
            )
            y += 14f
        }
    }

    fun launchShareUri(
        uri: Uri,
        mimeType: String,
        chooserTitle: String,
    ) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    fun launchSharePlainText(
        text: String,
        chooserTitle: String,
    ) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun safeFileSlug(name: String): String =
        name.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(36)
            .ifBlank { "ductflow-project" }

    private class PdfPaints {
        val headerBg = Paint().apply { color = Color.rgb(13, 27, 42) }
        val accent = Paint().apply { color = Color.rgb(0, 131, 143) }
        val title = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        val subHeader = Paint().apply {
            color = Color.rgb(181, 197, 214)
            textSize = 10f
            isAntiAlias = true
        }
        val footer = Paint().apply {
            color = Color.rgb(90, 108, 125)
            textSize = 10f
            isAntiAlias = true
        }
        val section = Paint().apply {
            color = Color.rgb(0, 109, 119)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        val body = Paint().apply {
            color = Color.rgb(15, 30, 46)
            textSize = 9.5f
            isAntiAlias = true
        }
        val mono = Paint().apply {
            color = Color.rgb(15, 30, 46)
            textSize = 9f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val rule = Paint().apply {
            color = Color.rgb(205, 216, 228)
            strokeWidth = 1f
        }
    }
}
