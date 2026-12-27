package com.northfield.ductflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.ductflow.R
import com.northfield.ductflow.domain.DuctVelocityZone
import com.northfield.ductflow.domain.RoomLoadResult
import com.northfield.ductflow.ui.theme.DuctFlowColors
import com.northfield.ductflow.ui.theme.IbmPlexMonoFamily
import com.northfield.ductflow.ui.theme.LocalIsDarkTheme
import com.northfield.ductflow.ui.theme.PlusJakartaSansFamily
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun FloorZoneCanvas(
    roomResults: List<RoomLoadResult>,
    selectedRoomId: String?,
    trunkCfm: Int,
    onSelectRoom: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val bgColor = if (isDark) Color(0xFF0A1622) else Color(0xFFE9EFF6)
    val gridColor = if (isDark) Color(0xFF193047) else Color(0xFFD0DCE9)
    val barTrackColor = if (isDark) Color(0xFF476480) else Color(0xFF7D92A8)
    val cardFill = if (isDark) Color(0xFF14283D) else Color(0xFFFFFFFF)
    val cardStroke = if (isDark) Color(0xFF6685A4) else Color(0xFF60778F)
    val selectedStroke = MaterialTheme.colorScheme.primary
    val primaryInk = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val supplyColor = MaterialTheme.colorScheme.primary
    val returnColor = MaterialTheme.colorScheme.secondary

    var zoom by rememberSaveable { mutableFloatStateOf(1.0f) }
    var panX by rememberSaveable { mutableFloatStateOf(0f) }
    var panY by rememberSaveable { mutableFloatStateOf(0f) }
    val panOffset = Offset(panX, panY)
    val textMeasurer = rememberTextMeasurer()

    val blockRects = remember(roomResults, fontScale) {
        buildRoomRects(roomResults, fontScale)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .testTag("floor_zone_canvas"),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(roomResults) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            zoom = (zoom * gestureZoom).coerceIn(0.65f, 2.4f)
                            panX += pan.x
                            panY += pan.y
                        }
                    }
                    .pointerInput(blockRects) {
                        detectTapGestures { tap ->
                            val worldTap = Offset(
                                x = (tap.x - panOffset.x) / zoom,
                                y = (tap.y - panOffset.y) / zoom,
                            )
                            val hit = blockRects.firstOrNull { (_, rect) -> rect.contains(worldTap) }
                            if (hit != null) {
                                onSelectRoom(hit.first.room.id)
                            }
                        }
                    },
            ) {
                val gridStep = 40f * zoom
                val startX = ((panOffset.x % gridStep) + gridStep) % gridStep
                val startY = ((panOffset.y % gridStep) + gridStep) % gridStep

                var gx = startX
                while (gx < size.width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(gx, 0f),
                        end = Offset(gx, size.height),
                        strokeWidth = 1f,
                    )
                    gx += gridStep
                }
                var gy = startY
                while (gy < size.height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1f,
                    )
                    gy += gridStep
                }

                // Draw central plenum trunk schematic spine
                if (blockRects.isNotEmpty()) {
                    val trunkY = 26f * zoom + panOffset.y
                    val trunkStartX = 24f * zoom + panOffset.x
                    val trunkEndX = 560f * zoom + panOffset.x
                    drawLine(
                        color = supplyColor.copy(alpha = 0.65f),
                        start = Offset(trunkStartX, trunkY),
                        end = Offset(trunkEndX, trunkY),
                        strokeWidth = 5f * zoom,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f)),
                    )
                }

                for ((result, worldRect) in blockRects) {
                    val screenTopLeft = Offset(
                        x = worldRect.left * zoom + panOffset.x,
                        y = worldRect.top * zoom + panOffset.y,
                    )
                    val screenSize = Size(
                        width = worldRect.width * zoom,
                        height = worldRect.height * zoom,
                    )
                    val isSelected = result.room.id == selectedRoomId
                    val acousticColor = velocityColor(result.branchDuct.velocityZone, isDark)

                    // Branch tap line from plenum spine to room center-top
                    val tapStart = Offset(screenTopLeft.x + screenSize.width * 0.5f, 26f * zoom + panOffset.y)
                    val tapEnd = Offset(screenTopLeft.x + screenSize.width * 0.5f, screenTopLeft.y)
                    drawLine(
                        color = acousticColor.copy(alpha = 0.7f),
                        start = tapStart,
                        end = tapEnd,
                        strokeWidth = 2.5f * zoom,
                    )

                    drawRoundRect(
                        color = cardFill,
                        topLeft = screenTopLeft,
                        size = screenSize,
                        cornerRadius = CornerRadius(12f * zoom, 12f * zoom),
                    )
                    drawRoundRect(
                        color = if (isSelected) selectedStroke else cardStroke,
                        topLeft = screenTopLeft,
                        size = screenSize,
                        cornerRadius = CornerRadius(12f * zoom, 12f * zoom),
                        style = Stroke(width = if (isSelected) 3.5f else 1.5f),
                    )

                    // Acoustic velocity strip on left edge
                    drawRoundRect(
                        color = acousticColor,
                        topLeft = Offset(screenTopLeft.x + 3f, screenTopLeft.y + 8f),
                        size = Size(5f * zoom, (screenSize.height - 16f).coerceAtLeast(8f)),
                        cornerRadius = CornerRadius(4f, 4f),
                    )

                    val padX = screenTopLeft.x + 14f * zoom
                    val padY = screenTopLeft.y + 10f * zoom
                    val maxLabelWidth = (screenSize.width - 24f * zoom).roundToInt().coerceAtLeast(16)
                    if (screenSize.width > 95f && screenSize.height > 75f) {
                        drawCompactLabel(
                            textMeasurer = textMeasurer,
                            text = result.room.name.take(18),
                            topLeft = Offset(padX, padY),
                            maxWidthPx = maxLabelWidth,
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (12f * zoom).coerceIn(9f, 16f).sp,
                                color = primaryInk,
                            ),
                        )
                        val cfmLabel = "${result.supplyCfm} CFM · " +
                            "${result.branchDuct.standardRoundDiameterIn}\" Rd"
                        drawCompactLabel(
                            textMeasurer = textMeasurer,
                            text = cfmLabel,
                            topLeft = Offset(padX, padY + 19f * fontScale * zoom),
                            maxWidthPx = maxLabelWidth,
                            style = TextStyle(
                                fontFamily = IbmPlexMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (11f * zoom).coerceIn(8f, 15f).sp,
                                color = supplyColor,
                            ),
                        )
                        drawCompactLabel(
                            textMeasurer = textMeasurer,
                            text = "${result.totalCoolingBtu} BTU · ${result.branchDuct.velocityFpm} FPM",
                            topLeft = Offset(padX, padY + 35f * fontScale * zoom),
                            maxWidthPx = maxLabelWidth,
                            style = TextStyle(
                                fontFamily = IbmPlexMonoFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = (10f * zoom).coerceIn(7f, 13f).sp,
                                color = secondaryInk,
                            ),
                        )

                        // Supply / Return CFM balance bar at bottom of room block
                        val barWidth = (screenSize.width - 26f * zoom).coerceAtLeast(24f)
                        val barY = screenTopLeft.y + screenSize.height - 20f * zoom
                        val maxRef = trunkCfm.coerceAtLeast(100).toFloat()
                        val supplyRatio = (result.supplyCfm / maxRef).coerceIn(0.08f, 1f)
                        val returnRatio = (result.returnCfm / maxRef).coerceIn(0f, 1f)

                        drawRoundRect(
                            color = barTrackColor,
                            topLeft = Offset(padX, barY),
                            size = Size(barWidth, 5f * zoom),
                            cornerRadius = CornerRadius(3f, 3f),
                        )
                        drawRoundRect(
                            color = supplyColor,
                            topLeft = Offset(padX, barY),
                            size = Size(barWidth * supplyRatio, 5f * zoom),
                            cornerRadius = CornerRadius(3f, 3f),
                        )
                        if (returnRatio > 0f) {
                            drawRoundRect(
                                color = returnColor,
                                topLeft = Offset(padX, barY + 7f * zoom),
                                size = Size(barWidth * returnRatio, 4f * zoom),
                                cornerRadius = CornerRadius(3f, 3f),
                            )
                        }
                    }
                }
            }

            // Floating CAD Zoom & Fit Controls
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoom = (zoom - 0.2f).coerceAtLeast(0.65f) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ZoomOut,
                                contentDescription = "Zoom out",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%.0f%%", zoom * 100f),
                            style = TextStyle(
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        IconButton(
                            onClick = { zoom = (zoom + 0.2f).coerceAtMost(2.4f) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ZoomIn,
                                contentDescription = "Zoom in",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                zoom = 1.0f
                                panX = 0f
                                panY = 0f
                            },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("reset_canvas_zoom"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CenterFocusStrong,
                                contentDescription = stringResource(R.string.action_reset_view),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildRoomRects(
    roomResults: List<RoomLoadResult>,
    fontScale: Float,
): List<Pair<RoomLoadResult, Rect>> =
    roomResults.mapIndexed { idx, result ->
        val col = idx % 2
        val row = idx / 2
        val scale = fontScale.coerceAtLeast(1f)
        val baseX = if (result.room.canvasX > 0f) result.room.canvasX else 32f + col * 265f
        val baseY = if (result.room.canvasY > 0f) result.room.canvasY else 48f + row * (150f * scale)
        val w = (sqrt(result.room.floorAreaSqFt.toFloat()).coerceIn(12f, 28f) * 10.5f)
            .coerceIn(175f, 250f)
        val h = 112f * scale
        result to Rect(baseX, baseY, baseX + w, baseY + h)
    }

private fun velocityColor(
    zone: DuctVelocityZone,
    isDark: Boolean,
): Color {
    val quiet = if (isDark) DuctFlowColors.AcousticQuietDark else DuctFlowColors.AcousticQuietLight
    val optimal = if (isDark) DuctFlowColors.AcousticOptimalDark else DuctFlowColors.AcousticOptimalLight
    val caution = if (isDark) DuctFlowColors.AcousticCautionDark else DuctFlowColors.AcousticCautionLight
    val noisy = if (isDark) DuctFlowColors.AcousticNoisyDark else DuctFlowColors.AcousticNoisyLight
    return when (zone) {
        DuctVelocityZone.QUIET -> quiet
        DuctVelocityZone.OPTIMAL -> optimal
        DuctVelocityZone.CAUTION -> caution
        DuctVelocityZone.NOISY -> noisy
    }
}

private fun DrawScope.drawCompactLabel(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    maxWidthPx: Int,
    style: TextStyle,
) {
    runCatching {
        val measured = textMeasurer.measure(
            text = text,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = maxWidthPx),
        )
        drawText(textLayoutResult = measured, topLeft = topLeft)
    }
}
