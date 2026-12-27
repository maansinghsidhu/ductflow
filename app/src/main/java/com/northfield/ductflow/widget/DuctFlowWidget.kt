package com.northfield.ductflow.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.ductflow.MainActivity
import com.northfield.ductflow.R
import com.northfield.ductflow.data.local.DuctFlowDatabase
import com.northfield.ductflow.data.local.PreferencesRepository
import com.northfield.ductflow.data.local.toDomain
import com.northfield.ductflow.domain.ManualJEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class DuctFlowWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DuctFlowWidget()
}

class DuctFlowWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val snapshot = withContext(Dispatchers.IO) {
            val db = DuctFlowDatabase.getInstance(context)
            val dao = db.ductFlowDao()
            val prefs = PreferencesRepository(context).getSnapshot()
            val projects = dao.getAllProjects().map { it.toDomain() }
            val activeProject = projects.firstOrNull { it.id == prefs.activeProjectId }
                ?: projects.firstOrNull()
            if (activeProject == null) {
                WidgetTelemetry(
                    projectName = "Oakridge Ranch",
                    coolingBtu = 24800,
                    heatingBtu = 31200,
                    totalCfm = 1040,
                    staticPressureWc = 0.50,
                )
            } else {
                val rooms = dao.getRoomsForProject(activeProject.id).map { it.toDomain() }
                val summary = ManualJEngine.calculateProjectSummary(activeProject, rooms)
                WidgetTelemetry(
                    projectName = activeProject.name,
                    coolingBtu = summary.totalCoolingBtu,
                    heatingBtu = summary.totalHeatingBtu,
                    totalCfm = summary.totalSupplyCfm,
                    staticPressureWc = activeProject.targetStaticPressureWc,
                )
            }
        }

        provideContent {
            DuctFlowWidgetContent(snapshot)
        }
    }
}

private data class WidgetTelemetry(
    val projectName: String,
    val coolingBtu: Int,
    val heatingBtu: Int,
    val totalCfm: Int,
    val staticPressureWc: Double,
)

@Composable
private fun DuctFlowWidgetContent(data: WidgetTelemetry) {
    val context = LocalContext.current
    val bg = ColorProvider(Color(0xFF0D1B2A))
    val cyan = ColorProvider(Color(0xFF4DD0E1))
    val amber = ColorProvider(Color(0xFFFF9142))
    val ink = ColorProvider(Color(0xFFEEF4FA))
    val muted = ColorProvider(Color(0xFFB5C5D6))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_brand_title),
                style = TextStyle(color = cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "${String.format(Locale.US, "%.2f", data.staticPressureWc)} in.wc",
                style = TextStyle(color = amber, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
        }

        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = data.projectName,
            maxLines = 1,
            style = TextStyle(color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold),
        )

        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.widget_cooling_upper),
                    style = TextStyle(color = muted, fontSize = 10.sp),
                )
                Text(
                    text = "${data.coolingBtu} BTU",
                    style = TextStyle(color = cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                )
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.widget_heating_upper),
                    style = TextStyle(color = muted, fontSize = 10.sp),
                )
                Text(
                    text = "${data.heatingBtu} BTU",
                    style = TextStyle(color = amber, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                )
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.widget_airflow_upper),
                    style = TextStyle(color = muted, fontSize = 10.sp),
                )
                Text(
                    text = "${data.totalCfm} CFM",
                    style = TextStyle(color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
