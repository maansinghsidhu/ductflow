package com.northfield.ductflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
fun TelemetryRibbon(
    summary: ProjectLoadSummary?,
    isPro: Boolean,
    useMetric: Boolean,
    onOpenProjectArchive: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(onClick = onOpenProjectArchive)
                        .testTag("project_selector_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = summary?.project?.name ?: stringResource(R.string.ribbon_fallback_project),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = summary?.project?.climateZone?.label
                                    ?: stringResource(R.string.ribbon_fallback_zone),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.ArrowDropDown,
                            contentDescription = "Switch residence",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(onClick = onOpenPaywall)
                        .testTag("tier_badge_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPro) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isPro) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.label_pro_badge)
                            } else {
                                stringResource(R.string.label_free_badge)
                            },
                            style = monoTelemetryStyle(12f, FontWeight.Bold),
                            color = if (isPro) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.action_settings),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (summary != null) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val coolingText = if (useMetric) {
                        String.format(Locale.US, "%.1f kW", summary.totalCoolingBtu / 3412.14)
                    } else {
                        "${formatCompactInt(summary.totalCoolingBtu)} BTU"
                    }
                    val heatingText = if (useMetric) {
                        String.format(Locale.US, "%.1f kW", summary.totalHeatingBtu / 3412.14)
                    } else {
                        "${formatCompactInt(summary.totalHeatingBtu)} BTU"
                    }
                    val flowText = if (useMetric) {
                        "${(summary.totalSupplyCfm * 0.4719).toInt()} L/s"
                    } else {
                        "${summary.totalSupplyCfm} CFM"
                    }
                    val staticText = String.format(
                        Locale.US,
                        "%.2f\" wc",
                        summary.project.targetStaticPressureWc,
                    )

                    TelemetryChip(
                        label = stringResource(R.string.label_cooling_btu),
                        value = coolingText,
                        accentColor = MaterialTheme.colorScheme.primary,
                        testTag = "telemetry_cooling",
                    )
                    TelemetryChip(
                        label = stringResource(R.string.label_heating_btu),
                        value = heatingText,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        testTag = "telemetry_heating",
                    )
                    TelemetryChip(
                        label = stringResource(R.string.label_total_cfm),
                        value = flowText,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        testTag = "telemetry_cfm",
                    )
                    TelemetryChip(
                        label = stringResource(R.string.label_static_pressure),
                        value = staticText,
                        accentColor = MaterialTheme.colorScheme.onSurface,
                        testTag = "telemetry_static",
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryChip(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    testTag: String,
) {
    Surface(
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = label.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = monoTelemetryStyle(12f, FontWeight.Bold),
                color = accentColor,
            )
        }
    }
}

private fun formatCompactInt(value: Int): String =
    if (value >= 1000) {
        String.format(Locale.US, "%,d", value)
    } else {
        value.toString()
    }
