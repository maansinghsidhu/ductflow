package com.northfield.ductflow.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

/**
 * Safe CSV, Plain-Text, and bounded JSON schedule import/export utilities.
 */
object ScheduleCodec {
    const val MAX_IMPORT_JSON_BYTES = 1_048_576
    const val MAX_PROJECTS_IN_IMPORT = 50
    const val MAX_ROOMS_PER_IMPORT = 200

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val dangerousPrefixChars = setOf('=', '+', '-', '@', '\t', '\r')

    /**
     * Neutralizes spreadsheet formula injection (CWE-1236) and applies RFC-4180 CSV quoting.
     */
    fun sanitizeCsvCell(raw: String): String {
        val trimmedLeading = raw.trimStart()
        val neutralized = if (trimmedLeading.isNotEmpty() && trimmedLeading[0] in dangerousPrefixChars) {
            "'$raw"
        } else {
            raw
        }
        val needsQuoting = neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuoting) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportCsv(summary: ProjectLoadSummary): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Project,Zone,Room,Area_SqFt,Sensible_BTU,Latent_BTU,Total_Cool_BTU,Heat_BTU," +
                "Supply_CFM,Return_CFM,Registers,CFM_Per_Reg,Branch_Round_In,Branch_Rect_In,Velocity_FPM,Noise_Zone",
        )
        for (row in summary.roomResults) {
            val branchRect = "${row.branchDuct.rectangularWidthIn}x${row.branchDuct.rectangularHeightIn}"
            val cells = listOf(
                summary.project.name,
                summary.project.climateZone.code,
                row.room.name,
                String.format(Locale.US, "%.0f", row.room.floorAreaSqFt),
                row.sensibleCoolingBtu.toString(),
                row.latentCoolingBtu.toString(),
                row.totalCoolingBtu.toString(),
                row.heatingBtu.toString(),
                row.supplyCfm.toString(),
                row.returnCfm.toString(),
                row.registerCount.toString(),
                row.cfmPerRegister.toString(),
                "${row.branchDuct.standardRoundDiameterIn}\"",
                branchRect,
                row.branchDuct.velocityFpm.toString(),
                row.branchDuct.velocityZone.label,
            )
            sb.appendLine(cells.joinToString(",") { sanitizeCsvCell(it) })
        }
        val trunkRect = "${summary.mainTrunkDuct.rectangularWidthIn}x${summary.mainTrunkDuct.rectangularHeightIn}"
        val summaryCells = listOf(
            summary.project.name,
            summary.project.climateZone.code,
            "TOTAL MAIN TRUNK",
            String.format(Locale.US, "%.0f", summary.roomResults.sumOf { it.room.floorAreaSqFt }),
            summary.totalSensibleCoolingBtu.toString(),
            summary.totalLatentCoolingBtu.toString(),
            summary.totalCoolingBtu.toString(),
            summary.totalHeatingBtu.toString(),
            summary.totalSupplyCfm.toString(),
            summary.totalReturnCfm.toString(),
            summary.roomResults.sumOf { it.registerCount }.toString(),
            "-",
            "${summary.mainTrunkDuct.standardRoundDiameterIn}\"",
            trunkRect,
            summary.mainTrunkDuct.velocityFpm.toString(),
            summary.mainTrunkDuct.velocityZone.label,
        )
        sb.appendLine(summaryCells.joinToString(",") { sanitizeCsvCell(it) })
        return sb.toString()
    }

    fun exportPlainText(summary: ProjectLoadSummary): String {
        val sb = StringBuilder()
        sb.appendLine("DUCTFLOW SHEET-METAL & LOAD SCHEDULE")
        sb.appendLine("Project: ${summary.project.name}")
        val tons = String.format(Locale.US, "%.2f", summary.designTons)
        sb.appendLine(
            "Design: ${summary.project.climateZone.label} | " +
                "Cooling ${summary.totalCoolingBtu} BTU/h ($tons T) | " +
                "Heating ${summary.totalHeatingBtu} BTU/h",
        )
        sb.appendLine(
            "Main Supply Trunk: ${summary.totalSupplyCfm} CFM @ ${
                String.format(Locale.US, "%.2f", summary.project.targetFrictionRate)
            } in.wc/100ft -> ${summary.mainTrunkDuct.standardRoundDiameterIn}\" Rd / " +
                "${summary.mainTrunkDuct.rectangularWidthIn}x${summary.mainTrunkDuct.rectangularHeightIn}\" Rect " +
                "(${summary.mainTrunkDuct.velocityFpm} FPM)",
        )
        sb.appendLine(
            "Main Return Trunk: ${summary.totalReturnCfm} CFM -> " +
                "${summary.mainReturnDuct.standardRoundDiameterIn}\" Rd / " +
                "${summary.mainReturnDuct.rectangularWidthIn}x${summary.mainReturnDuct.rectangularHeightIn}\" Rect",
        )
        sb.appendLine("----------------------------------------")
        for (row in summary.roomResults) {
            val branchDesc = "${row.branchDuct.standardRoundDiameterIn}\" Rd " +
                "(${row.branchDuct.velocityFpm} FPM ${row.branchDuct.velocityZone.label})"
            sb.appendLine(
                "${row.room.name}: ${row.supplyCfm} CFM | " +
                    "${row.registerCount} reg @ ${row.cfmPerRegister} CFM | " +
                    "Branch $branchDesc | Cool ${row.totalCoolingBtu} / Heat ${row.heatingBtu} BTU",
            )
        }
        return sb.toString().trimEnd()
    }

    fun exportProjectJson(
        projects: List<HvacProject>,
        rooms: List<RoomBlock>,
        exportedAtEpochMs: Long,
    ): String {
        val payload = ProjectBackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = exportedAtEpochMs,
            projects = projects.take(MAX_PROJECTS_IN_IMPORT),
            rooms = rooms.take(MAX_ROOMS_PER_IMPORT),
        )
        return json.encodeToString(payload)
    }

    fun importProjectJson(rawJson: String): Result<ProjectBackupPayload> =
        runCatching {
            val bytes = rawJson.toByteArray(Charsets.UTF_8)
            require(bytes.size <= MAX_IMPORT_JSON_BYTES) {
                "Backup exceeds maximum allowed size (${MAX_IMPORT_JSON_BYTES / 1024} KB)."
            }
            val parsed = json.decodeFromString<ProjectBackupPayload>(rawJson)
            require(parsed.projects.size <= MAX_PROJECTS_IN_IMPORT) {
                "Backup contains more than $MAX_PROJECTS_IN_IMPORT projects."
            }
            require(parsed.rooms.size <= MAX_ROOMS_PER_IMPORT) {
                "Backup contains more than $MAX_ROOMS_PER_IMPORT rooms."
            }
            val sanitizedRooms = parsed.rooms.map { room ->
                room.copy(
                    name = room.name.take(80).ifBlank { "Zone" },
                    floorAreaSqFt = room.floorAreaSqFt.coerceIn(16.0, 10_000.0),
                    ceilingHeightFt = room.ceilingHeightFt.coerceIn(6.0, 30.0),
                    exteriorWallAreaSqFt = room.exteriorWallAreaSqFt.coerceIn(0.0, 8_000.0),
                    wallRValue = room.wallRValue.coerceIn(1.0, 60.0),
                    ceilingRValue = room.ceilingRValue.coerceIn(1.0, 80.0),
                    floorRValue = room.floorRValue.coerceIn(1.0, 60.0),
                    windowAreaSqFt = room.windowAreaSqFt.coerceIn(0.0, 2_500.0),
                    windowUValue = room.windowUValue.coerceIn(0.15, 1.30),
                    windowShgc = room.windowShgc.coerceIn(0.10, 0.90),
                    shadingMultiplier = room.shadingMultiplier.coerceIn(0.20, 1.0),
                    infiltrationAch = room.infiltrationAch.coerceIn(0.05, 2.50),
                    occupantCount = room.occupantCount.coerceIn(0, 50),
                    internalWatts = room.internalWatts.coerceIn(0.0, 25_000.0),
                )
            }
            val sanitizedProjects = parsed.projects.map { project ->
                project.copy(
                    name = project.name.take(80).ifBlank { "Imported Residence" },
                    address = project.address.take(120),
                    targetFrictionRate = project.targetFrictionRate.coerceIn(0.03, 0.30),
                    targetStaticPressureWc = project.targetStaticPressureWc.coerceIn(0.20, 1.20),
                    trunkHeightInches = project.trunkHeightInches.coerceIn(4, 24),
                )
            }
            parsed.copy(projects = sanitizedProjects, rooms = sanitizedRooms)
        }
}
