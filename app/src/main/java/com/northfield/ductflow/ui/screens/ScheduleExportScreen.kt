package com.northfield.ductflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.ductflow.R
import com.northfield.ductflow.domain.ProjectLoadSummary
import com.northfield.ductflow.ui.theme.monoTelemetryStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleExportScreen(
    summary: ProjectLoadSummary?,
    isPro: Boolean,
    onExportCsv: () -> Unit,
    onShareText: () -> Unit,
    onExportPdf: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (summary == null) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("schedule_export_screen"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Text(
                text = stringResource(R.string.schedule_loading),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("schedule_export_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "export_actions") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.schedule_exports_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onExportCsv,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("export_csv_button"),
                        ) {
                            Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_export_csv))
                        }
                        FilledTonalButton(
                            onClick = onShareText,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("share_text_button"),
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_share_text))
                        }
                        FilledTonalButton(
                            onClick = onExportPdf,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("export_pdf_button"),
                        ) {
                            Icon(
                                imageVector = if (isPro) Icons.Outlined.PictureAsPdf else Icons.Outlined.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_export_pdf))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onExportJsonBackup,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("export_json_button"),
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_export_json),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = onImportJsonBackup,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("import_json_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_import_json),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        item(key = "trunk_summary") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.schedule_trunk_sizing_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Design Load: ${String.format(Locale.US, "%.2f", summary.designTons)} Tons · " +
                            "Sensible ${summary.totalSensibleCoolingBtu} / Latent ${summary.totalLatentCoolingBtu} BTU",
                        style = monoTelemetryStyle(12f, FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val supplyRect = "${summary.mainTrunkDuct.rectangularWidthIn}×" +
                        "${summary.mainTrunkDuct.rectangularHeightIn}\" Rect"
                    Text(
                        text = "Supply Trunk: ${summary.totalSupplyCfm} CFM -> " +
                            "${summary.mainTrunkDuct.standardRoundDiameterIn}\" Rd / $supplyRect " +
                            "(${summary.mainTrunkDuct.velocityFpm} FPM · ${summary.mainTrunkDuct.velocityZone.label})",
                        style = monoTelemetryStyle(12f, FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val returnRect = "${summary.mainReturnDuct.rectangularWidthIn}×" +
                        "${summary.mainReturnDuct.rectangularHeightIn}\" Rect"
                    Text(
                        text = "Return Trunk: ${summary.totalReturnCfm} CFM -> " +
                            "${summary.mainReturnDuct.standardRoundDiameterIn}\" Rd / $returnRect " +
                            "(${summary.mainReturnDuct.velocityFpm} FPM)",
                        style = monoTelemetryStyle(12f, FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        items(summary.roomResults, key = { "sched_${it.room.id}" }) { row ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = row.room.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        Text(
                            text = "${row.supplyCfm} CFM · ${row.branchDuct.standardRoundDiameterIn}\" Rd",
                            style = monoTelemetryStyle(13f, FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "Cool ${row.totalCoolingBtu} BTU · Heat ${row.heatingBtu} BTU · " +
                            "${row.registerCount} reg @ ${row.cfmPerRegister} CFM · " +
                            "${row.branchDuct.velocityFpm} FPM (${row.branchDuct.velocityZone.label})",
                        style = monoTelemetryStyle(11.5f, FontWeight.Normal),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "equipment_matrix") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.schedule_equipment_matrix_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        if (!isPro) {
                            OutlinedButton(
                                onClick = onOpenPaywall,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text(stringResource(R.string.action_unlock_pro))
                            }
                        }
                    }

                    val rows = if (isPro) summary.equipmentComparison else summary.equipmentComparison.take(1)
                    rows.forEachIndexed { idx, eq ->
                        if (idx > 0) HorizontalDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${eq.stageName} (${eq.ratedTons} Ton)",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = "Min Stage ${eq.partLoadCfm} CFM · Static Headroom " +
                                    "${String.format(Locale.US, "%.2f", eq.staticPressureHeadroomWc)}\" wc · " +
                                    "${eq.latentRemovalScore} · ${eq.annualEnergyDelta}",
                                style = monoTelemetryStyle(11.5f, FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (!isPro) {
                        Text(
                            text = stringResource(R.string.schedule_equipment_upgrade_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}
