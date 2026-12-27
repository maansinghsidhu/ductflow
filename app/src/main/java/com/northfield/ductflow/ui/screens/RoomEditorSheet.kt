package com.northfield.ductflow.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.ductflow.R
import com.northfield.ductflow.domain.RoomBlock
import com.northfield.ductflow.domain.WindowOrientation

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun RoomEditorSheet(
    initialRoom: RoomBlock,
    onSave: (RoomBlock) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.name) }
    var areaText by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.floorAreaSqFt.toInt().toString()) }
    var heightText by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.ceilingHeightFt.toString()) }
    var wallAreaText by rememberSaveable(initialRoom.id) {
        mutableStateOf(initialRoom.exteriorWallAreaSqFt.toInt().toString())
    }
    var windowAreaText by rememberSaveable(initialRoom.id) {
        mutableStateOf(initialRoom.windowAreaSqFt.toInt().toString())
    }
    var wallRText by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.wallRValue.toInt().toString()) }
    var ceilingRText by rememberSaveable(initialRoom.id) {
        mutableStateOf(initialRoom.ceilingRValue.toInt().toString())
    }
    var shgcText by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.windowShgc.toString()) }
    var occupantsText by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.occupantCount.toString()) }
    var wattsText by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.internalWatts.toInt().toString()) }
    var orientation by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.primaryWindowOrientation) }
    var hasReturn by rememberSaveable(initialRoom.id) { mutableStateOf(initialRoom.hasDedicatedReturn) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Text(
                    text = stringResource(R.string.room_editor_title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                val emptyNameErr = stringResource(R.string.room_error_empty_name)
                val invalidAreaErr = stringResource(R.string.room_error_invalid_area)
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val area = areaText.toDoubleOrNull()
                        if (trimmedName.isEmpty()) {
                            validationError = emptyNameErr
                            return@Button
                        }
                        if (area == null || area <= 0.0) {
                            validationError = invalidAreaErr
                            return@Button
                        }
                        val updated = initialRoom.copy(
                            name = trimmedName.take(60),
                            floorAreaSqFt = area.coerceIn(16.0, 10_000.0),
                            ceilingHeightFt = (heightText.toDoubleOrNull() ?: 9.0).coerceIn(6.0, 30.0),
                            exteriorWallAreaSqFt = (wallAreaText.toDoubleOrNull() ?: 160.0).coerceIn(0.0, 8_000.0),
                            windowAreaSqFt = (windowAreaText.toDoubleOrNull() ?: 32.0).coerceIn(0.0, 2_500.0),
                            wallRValue = (wallRText.toDoubleOrNull() ?: 15.0).coerceIn(1.0, 60.0),
                            ceilingRValue = (ceilingRText.toDoubleOrNull() ?: 38.0).coerceIn(1.0, 80.0),
                            windowShgc = (shgcText.toDoubleOrNull() ?: 0.30).coerceIn(0.10, 0.90),
                            occupantCount = (occupantsText.toIntOrNull() ?: 1).coerceIn(0, 50),
                            internalWatts = (wattsText.toDoubleOrNull() ?: 250.0).coerceIn(0.0, 25_000.0),
                            primaryWindowOrientation = orientation,
                            hasDedicatedReturn = hasReturn,
                        )
                        onSave(updated)
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("room_save_button"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        validationError = null
                    },
                    label = { Text(stringResource(R.string.room_field_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_name_input"),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = areaText,
                        onValueChange = {
                            areaText = it
                            validationError = null
                        },
                        label = { Text(stringResource(R.string.room_field_area)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_area_input"),
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text(stringResource(R.string.room_field_ceiling)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wallAreaText,
                        onValueChange = { wallAreaText = it },
                        label = { Text(stringResource(R.string.room_field_ext_wall)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = windowAreaText,
                        onValueChange = { windowAreaText = it },
                        label = { Text(stringResource(R.string.room_field_window)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_window_input"),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wallRText,
                        onValueChange = { wallRText = it },
                        label = { Text(stringResource(R.string.room_field_wall_r)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = ceilingRText,
                        onValueChange = { ceilingRText = it },
                        label = { Text(stringResource(R.string.room_field_ceiling_r)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = shgcText,
                        onValueChange = { shgcText = it },
                        label = { Text(stringResource(R.string.room_field_shgc)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = occupantsText,
                        onValueChange = { occupantsText = it },
                        label = { Text(stringResource(R.string.room_field_occupants)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = wattsText,
                    onValueChange = { wattsText = it },
                    label = { Text(stringResource(R.string.room_field_watts)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(stringResource(R.string.room_window_exposure), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindowOrientation.entries.forEach { dir ->
                        FilterChip(
                            selected = orientation == dir,
                            onClick = { orientation = dir },
                            label = { Text(dir.label) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.room_dedicated_return),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                    )
                    Switch(
                        checked = hasReturn,
                        onCheckedChange = { hasReturn = it },
                    )
                }
                Spacer(modifier = Modifier.padding(bottom = 8.dp))
            }
        }
    }
}
