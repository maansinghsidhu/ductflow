package com.northfield.ductflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.northfield.ductflow.ui.DialAdjustTarget
import com.northfield.ductflow.ui.DuctulatorState
import com.northfield.ductflow.ui.components.DuctulatorDial
import com.northfield.ductflow.ui.theme.monoTelemetryStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DuctulatorScreen(
    state: DuctulatorState,
    summary: ProjectLoadSummary?,
    onSelectAdjustTarget: (DialAdjustTarget) -> Unit,
    onCfmChanged: (Int) -> Unit,
    onFrictionChanged: (Double) -> Unit,
    onRectHeightChanged: (Int) -> Unit,
    onTrunkModeChanged: (Boolean) -> Unit,
    onSyncToRoom: (String) -> Unit,
    onSyncToTrunk: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("ductulator_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = state.adjustTarget == DialAdjustTarget.CFM,
                onClick = { onSelectAdjustTarget(DialAdjustTarget.CFM) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("dial_mode_cfm"),
            ) {
                Text(stringResource(R.string.duct_dial_cfm), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = state.adjustTarget == DialAdjustTarget.FRICTION_RATE,
                onClick = { onSelectAdjustTarget(DialAdjustTarget.FRICTION_RATE) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("dial_mode_friction"),
            ) {
                Text(stringResource(R.string.duct_dial_friction), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        DuctulatorDial(
            sizing = state.sizingResult,
            adjustTarget = state.adjustTarget,
            onCfmChanged = onCfmChanged,
            onFrictionChanged = onFrictionChanged,
        )

        // Room & Trunk Quick Sync Strip
        if (summary != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.isTrunkMode && state.linkedRoomId == null,
                    onClick = onSyncToTrunk,
                    label = { Text(stringResource(R.string.duct_main_trunk_chip, summary.totalSupplyCfm)) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sync_main_trunk_chip"),
                )
                for (row in summary.roomResults) {
                    FilterChip(
                        selected = state.linkedRoomId == row.room.id,
                        onClick = { onSyncToRoom(row.room.id) },
                        label = { Text("${row.room.name} (${row.supplyCfm})") },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
        }

        // Precision Sliders & Presets
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.duct_airflow_rate),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    Text(
                        text = "${state.cfm} CFM",
                        style = monoTelemetryStyle(15f, FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = state.cfm.toFloat(),
                    onValueChange = { onCfmChanged((it / 10f).toInt() * 10) },
                    valueRange = 50f..2500f,
                    modifier = Modifier.testTag("ductulator_cfm_slider"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(100, 200, 400, 600, 1000, 1400).forEach { preset ->
                        FilterChip(
                            selected = state.cfm == preset,
                            onClick = { onCfmChanged(preset) },
                            label = { Text("$preset") },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cfm_preset_$preset"),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.duct_friction_loss_rate),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.2f", state.frictionRate)} in.wc/100ft",
                        style = monoTelemetryStyle(14f, FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Slider(
                    value = state.frictionRate.toFloat(),
                    onValueChange = { onFrictionChanged((Math.round(it * 100.0) / 100.0)) },
                    valueRange = 0.04f..0.25f,
                    modifier = Modifier.testTag("ductulator_friction_slider"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.duct_trunk_limits_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (state.isTrunkMode) {
                                stringResource(R.string.duct_trunk_limits_trunk)
                            } else {
                                stringResource(R.string.duct_trunk_limits_branch)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.isTrunkMode,
                        onCheckedChange = onTrunkModeChanged,
                        modifier = Modifier.testTag("trunk_mode_switch"),
                    )
                }

                Text(stringResource(R.string.duct_rect_depth), style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(6, 8, 10, 12).forEach { depth ->
                        FilterChip(
                            selected = state.rectangularHeightIn == depth,
                            onClick = { onRectHeightChanged(depth) },
                            label = { Text("$depth\" H") },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
            }
        }

        // Manual D Physics Telemetry Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            FlowRow(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TelemetryBlock(
                    stringResource(R.string.duct_exact_round),
                    "${state.sizingResult.exactRoundDiameterIn}\"",
                )
                TelemetryBlock(
                    stringResource(R.string.duct_std_sheet_metal),
                    "${state.sizingResult.standardRoundDiameterIn}\" Ø",
                )
                TelemetryBlock(
                    stringResource(R.string.duct_rect_equivalent),
                    "${state.sizingResult.rectangularWidthIn}×${state.sizingResult.rectangularHeightIn}\"",
                )
                TelemetryBlock(
                    stringResource(R.string.duct_actual_friction),
                    "${String.format(Locale.US, "%.3f", state.sizingResult.actualFrictionPer100Ft)}\" wc",
                )
                TelemetryBlock(
                    stringResource(R.string.duct_acoustic_rating),
                    state.sizingResult.velocityZone.label,
                )
            }
        }
    }
}

@Composable
private fun TelemetryBlock(
    label: String,
    value: String,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = monoTelemetryStyle(14f, FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
