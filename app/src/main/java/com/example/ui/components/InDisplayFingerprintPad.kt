package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusSuccess

/**
 * Optical under-display fingerprint sensor pad with breathing ember halo,
 * rotating laser scan arc, and tactile haptic response.
 */
@Composable
fun InDisplayFingerprintPad(
    onTapSensor: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    scanning: Boolean = false,
    verified: Boolean = false,
    label: String? = "Touch sensor to unlock",
    hapticsEnabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val infinite = rememberInfiniteTransition(label = "in_display_fp")

    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fp_pulse"
    )
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (scanning) 950 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fp_sweep"
    )
    val laserY by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fp_laser"
    )

    val coreScale by animateFloatAsState(
        targetValue = if (verified) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fp_verified_scale"
    )

    val accentColor = when {
        verified -> StatusSuccess
        scanning -> AmberGlow
        else -> EmberOrange
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size + 32.dp)
                .clip(CircleShape)
                .bounceClickable(scaleDown = 0.91f) {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onTapSensor()
                }
                .testTag("in_display_fingerprint_sensor"),
            contentAlignment = Alignment.Center
        ) {
            // Soft outer optical bloom + rotating precision ring + inner scan bar
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = coreScale
                        scaleY = coreScale
                    }
            ) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val baseRadius = size.toPx() / 2f

                // Outer breathing radial optical glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (scanning) 0.44f else 0.24f),
                            accentColor.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * pulse * 1.38f
                    ),
                    radius = baseRadius * pulse * 1.38f,
                    center = center
                )

                // Dark glass optical lens disk
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1F1C1A), Color(0xFF0A0A0B))
                    ),
                    radius = baseRadius,
                    center = center
                )

                // Precision subtle inner hairline
                drawCircle(
                    color = accentColor.copy(alpha = 0.35f),
                    radius = baseRadius,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )

                // Rotating optical scan arc
                val arcRadius = baseRadius + 5.dp.toPx()
                drawArc(
                    color = accentColor.copy(alpha = if (scanning) 0.95f else 0.55f),
                    startAngle = sweepAngle,
                    sweepAngle = if (scanning) 110f else 68f,
                    useCenter = false,
                    topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                    size = Size(arcRadius * 2f, arcRadius * 2f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Secondary counter-arc for high-tech OLED sensor realism
                drawArc(
                    color = PureWhite.copy(alpha = 0.22f),
                    startAngle = -sweepAngle * 0.7f,
                    sweepAngle = 44f,
                    useCenter = false,
                    topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                    size = Size(arcRadius * 2f, arcRadius * 2f),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Horizontal optical laser bar when actively scanning
                if (scanning) {
                    val yPos = center.y - baseRadius + (baseRadius * 2f * laserY)
                    val halfW = baseRadius * 0.65f
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, accentColor, PureWhite, accentColor, Color.Transparent),
                            startX = center.x - halfW,
                            endX = center.x + halfW
                        ),
                        start = Offset(center.x - halfW, yPos),
                        end = Offset(center.x + halfW, yPos),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Crisp glowing fingerprint ridge glyph
            Icon(
                imageVector = Icons.Rounded.Fingerprint,
                contentDescription = "In-display fingerprint sensor",
                tint = if (verified) StatusSuccess else PureWhite.copy(alpha = 0.92f),
                modifier = Modifier.size(size * 0.54f)
            )
        }

        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                ),
                color = if (verified) StatusSuccess else SilverSecondary,
                modifier = Modifier.padding(top = 0.dp)
            )
        }
    }
}
