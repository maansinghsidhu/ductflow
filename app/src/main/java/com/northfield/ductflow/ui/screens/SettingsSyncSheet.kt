package com.northfield.ductflow.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.ductflow.BuildConfig
import com.northfield.ductflow.R
import com.northfield.ductflow.data.billing.EntitlementState
import com.northfield.ductflow.data.local.StudioPreferences
import com.northfield.ductflow.data.local.ThemeModePreference
import com.northfield.ductflow.data.sync.CloudSyncState
import com.northfield.ductflow.domain.ClimateZonePreset
import com.northfield.ductflow.domain.HvacProject
import com.northfield.ductflow.ui.theme.monoTelemetryStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSyncSheet(
    activeProject: HvacProject?,
    preferences: StudioPreferences,
    entitlement: EntitlementState,
    cloudSync: CloudSyncState,
    onUpdateProject: (HvacProject) -> Unit,
    onThemeModeChanged: (ThemeModePreference) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    onMetricDisplayChanged: (Boolean) -> Unit,
    onDebugProPreviewChanged: (Boolean) -> Unit,
    onGoogleSignIn: (Activity?) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
            )

            if (activeProject != null) {
                Text(stringResource(R.string.settings_climate_targets), style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ClimateZonePreset.entries.forEach { zone ->
                        FilterChip(
                            selected = activeProject.climateZone == zone,
                            onClick = {
                                onUpdateProject(
                                    activeProject.copy(
                                        climateZone = zone,
                                        summerOutdoorF = zone.summerOutdoorF,
                                        winterOutdoorF = zone.winterOutdoorF,
                                        designGrainsDiff = zone.designGrainsDiff,
                                    ),
                                )
                            },
                            label = { Text(zone.code) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }

                val wcText = String.format(Locale.US, "%.2f", activeProject.targetStaticPressureWc)
                Text(
                    text = stringResource(R.string.settings_target_static_wc, wcText),
                    style = monoTelemetryStyle(13f, FontWeight.SemiBold),
                )
                Slider(
                    value = activeProject.targetStaticPressureWc.toFloat(),
                    onValueChange = { wc ->
                        val rounded = Math.round(wc * 20.0) / 20.0
                        onUpdateProject(activeProject.copy(targetStaticPressureWc = rounded))
                    },
                    valueRange = 0.30f..0.90f,
                )
            }

            HorizontalDivider()

            Text(stringResource(R.string.settings_appearance_units), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeModePreference.entries.forEach { mode ->
                    FilterChip(
                        selected = preferences.themeMode == mode,
                        onClick = { onThemeModeChanged(mode) },
                        label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }

            SettingToggleRow(
                title = stringResource(R.string.settings_dynamic_color_title),
                subtitle = stringResource(R.string.settings_dynamic_color_subtitle),
                checked = preferences.useDynamicColor,
                onCheckedChange = onDynamicColorChanged,
                testTag = "dynamic_color_switch",
            )
            SettingToggleRow(
                title = stringResource(R.string.settings_metric_title),
                subtitle = stringResource(R.string.settings_metric_subtitle),
                checked = preferences.useMetricDisplay,
                onCheckedChange = onMetricDisplayChanged,
                testTag = "metric_units_switch",
            )
            if (BuildConfig.DEBUG) {
                SettingToggleRow(
                    title = stringResource(R.string.settings_debug_title),
                    subtitle = stringResource(R.string.settings_debug_subtitle, entitlement.tier.name),
                    checked = entitlement.isDebugPreviewEnabled,
                    onCheckedChange = onDebugProPreviewChanged,
                    testTag = "settings_debug_pro_switch",
                )
            }

            HorizontalDivider()

            Text(stringResource(R.string.settings_cloud_sync_title), style = MaterialTheme.typography.titleMedium)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (cloudSync.isSignedIn) {
                            stringResource(
                                R.string.settings_cloud_signed_in,
                                cloudSync.userEmail ?: cloudSync.userId.orEmpty(),
                            )
                        } else if (cloudSync.isFirebaseConfigured) {
                            stringResource(R.string.settings_cloud_tenant_hint, BuildConfig.FIREBASE_TENANT_ID)
                        } else {
                            stringResource(R.string.settings_cloud_offline_hint)
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (!cloudSync.statusMessage.isNullOrBlank()) {
                        Text(
                            text = cloudSync.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!cloudSync.isSignedIn) {
                            OutlinedButton(
                                onClick = { onGoogleSignIn(activity) },
                                enabled = cloudSync.isFirebaseConfigured && !cloudSync.isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text(stringResource(R.string.action_google_sign_in))
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                enabled = !cloudSync.isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text(stringResource(R.string.action_sign_out))
                            }
                        }
                        Button(
                            onClick = onSyncNow,
                            enabled = !cloudSync.isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cloud_sync_now_button"),
                        ) {
                            Text(stringResource(R.string.action_sync_now))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val noBrowserMsg = stringResource(R.string.settings_no_browser_toast)
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)),
                            )
                        }.onFailure {
                            Toast.makeText(
                                context,
                                noBrowserMsg,
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_privacy_policy))
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_done))
                }
            }
            Spacer(Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
