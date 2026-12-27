package com.northfield.ductflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.ductflow.domain.DuctSizingResult
import com.northfield.ductflow.domain.DuctVelocityZone
import com.northfield.ductflow.ui.DialAdjustTarget
import com.northfield.ductflow.ui.theme.DuctFlowColors
import com.northfield.ductflow.ui.theme.LocalIsDarkTheme
import com.northfield.ductflow.ui.theme.monoTelemetryStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DuctulatorDial(
    sizing: DuctSizingResult,
    adjustTarget: DialAdjustTarget,
    onCfmChanged: (Int) -> Unit,
    onFrictionChanged: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val haptics = LocalHapticFeedback.current
    var lastHapticBucket by remember { mutableIntStateOf(-1) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackBg = if (isDark) Color(0xFF476480) else Color(0xFF8CA0B5)
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)

    val zoneColor = when (sizing.velocityZone) {
        DuctVelocityZone.QUIET -> {
            if (isDark) DuctFlowColors.AcousticQuietDark else DuctFlowColors.AcousticQuietLight
        }
        DuctVelocityZone.OPTIMAL -> {
            if (isDark) DuctFlowColors.AcousticOptimalDark else DuctFlowColors.AcousticOptimalLight
        }
        DuctVelocityZone.CAUTION -> {
            if (isDark) DuctFlowColors.AcousticCautionDark else DuctFlowColors.AcousticCautionLight
        }
        DuctVelocityZone.NOISY -> {
            if (isDark) DuctFlowColors.AcousticNoisyDark else DuctFlowColors.AcousticNoisyLight
        }
    }

    val startAngleDeg = 135f
    val sweepTotalDeg = 270f
    val outerFraction = when (adjustTarget) {
        DialAdjustTarget.CFM -> ((sizing.cfm - 50f) / (2500f - 50f)).coerceIn(0f, 1f)
        DialAdjustTarget.FRICTION_RATE ->
            (((sizing.frictionRatePer100Ft.toFloat()) - 0.04f) / (0.25f - 0.04f)).coerceIn(0f, 1f)
    }
    val innerVelocityFraction = (sizing.velocityFpm / 1400f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .sizeIn(maxWidth = 276.dp, maxHeight = 276.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("ductulator_dial"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(adjustTarget) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = change.position.x - center.x
                        val dy = change.position.y - center.y
                        var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        if (deg < 0f) deg += 360f
                        // Normalize relative to 135° start over 270° clockwise sweep
                        val rel = ((deg - startAngleDeg) + 360f) % 360f
                        val clamped = when {
                            rel <= sweepTotalDeg -> rel / sweepTotalDeg
                            rel > 315f -> 0f
                            else -> 1f
                        }

                        if (adjustTarget == DialAdjustTarget.CFM) {
                            val newCfm = (50 + (clamped * 2450f)).roundToInt()
                            val snapped = ((newCfm / 10.0).roundToInt() * 10).coerceIn(50, 2500)
                            val bucket = snapped / 50
                            if (bucket != lastHapticBucket) {
                                lastHapticBucket = bucket
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onCfmChanged(snapped)
                        } else {
                            val rawFriction = 0.04 + clamped * 0.21
                            val snapped = (Math.round(rawFriction * 100.0) / 100.0).coerceIn(0.04, 0.25)
                            val bucket = (snapped * 100).roundToInt()
                            if (bucket != lastHapticBucket) {
                                lastHapticBucket = bucket
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onFrictionChanged(snapped)
                        }
                    }
                },
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension * 0.43f
            val innerRadius = size.minDimension * 0.31f

            // Outer Dial Background Track
            drawArc(
                color = trackBg,
                startAngle = startAngleDeg,
                sweepAngle = sweepTotalDeg,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2f, outerRadius * 2f),
                style = Stroke(width = 22f, cap = StrokeCap.Round),
            )

            // Outer Dial Active Sweep
            val activeColor = if (adjustTarget == DialAdjustTarget.CFM) primaryColor else secondaryColor
            drawArc(
                color = activeColor,
                startAngle = startAngleDeg,
                sweepAngle = sweepTotalDeg * outerFraction,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2f, outerRadius * 2f),
                style = Stroke(width = 22f, cap = StrokeCap.Round),
            )

            // Graduated Dial Ticks around Outer Ring
            for (i in 0..24) {
                val frac = i / 24f
                val angleRad = (startAngleDeg + sweepTotalDeg * frac) * (PI / 180.0)
                val r1 = outerRadius + 16f
                val r2 = if (i % 4 == 0) outerRadius + 26f else outerRadius + 21f
                drawLine(
                    color = tickColor,
                    start = Offset(
                        x = center.x + (r1 * cos(angleRad)).toFloat(),
                        y = center.y + (r1 * sin(angleRad)).toFloat(),
                    ),
                    end = Offset(
                        x = center.x + (r2 * cos(angleRad)).toFloat(),
                        y = center.y + (r2 * sin(angleRad)).toFloat(),
                    ),
                    strokeWidth = if (i % 4 == 0) 2.5f else 1.2f,
                )
            }

            // Inner Velocity Acoustic Threshold Arc
            drawArc(
                color = trackBg.copy(alpha = 0.85f),
                startAngle = startAngleDeg,
                sweepAngle = sweepTotalDeg,
                useCenter = false,
                topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                size = Size(innerRadius * 2f, innerRadius * 2f),
                style = Stroke(width = 12f, cap = StrokeCap.Round),
            )
            drawArc(
                color = zoneColor,
                startAngle = startAngleDeg,
                sweepAngle = sweepTotalDeg * innerVelocityFraction,
                useCenter = false,
                topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                size = Size(innerRadius * 2f, innerRadius * 2f),
                style = Stroke(width = 12f, cap = StrokeCap.Round),
            )

            // Outer Drag Thumb Knob
            val handleRad = (startAngleDeg + sweepTotalDeg * outerFraction) * (PI / 180.0)
            val handlePos = Offset(
                x = center.x + (outerRadius * cos(handleRad)).toFloat(),
                y = center.y + (outerRadius * sin(handleRad)).toFloat(),
            )
            drawCircle(
                color = if (isDark) Color(0xFF0D1B2A) else Color.White,
                radius = 14f,
                center = handlePos,
            )
            drawCircle(
                color = activeColor,
                radius = 10f,
                center = handlePos,
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "${sizing.standardRoundDiameterIn}\" Ø",
                style = monoTelemetryStyle(26f, FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("dial_round_size"),
            )
            Text(
                text = "${sizing.cfm} CFM · ${sizing.velocityFpm} FPM",
                style = monoTelemetryStyle(12f, FontWeight.SemiBold),
                color = zoneColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("dial_velocity_readout"),
            )
            Text(
                text = "Rect ${sizing.rectangularWidthIn}×${sizing.rectangularHeightIn}\"",
                style = monoTelemetryStyle(11.5f, FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${String.format(Locale.US, "%.2f", sizing.frictionRatePer100Ft)} in.wc/100ft",
                style = monoTelemetryStyle(10.5f, FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
