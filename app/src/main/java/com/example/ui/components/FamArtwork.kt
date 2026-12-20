package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters

/**
 * Tactile spring press-scale clickable modifier for authentic native fintech responsiveness.
 */
fun Modifier.bounceClickable(
    scaleDown: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
}

/**
 * Photorealistic vintage perforated postage-stamp hero card ("tap to scan")
 * backed by studio-rendered artwork with crisp cutout text and subtle idle float.
 */
@Composable
fun TapToScanStampCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "stamp_float")
    val floatY by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stamp_float_y"
    )

    Box(
        modifier = modifier
            .size(268.dp)
            .graphicsLayer { translationY = floatY }
            .bounceClickable(scaleDown = 0.95f, onClick = onClick)
            .testTag("home_tap_to_scan_stamp"),
        contentAlignment = Alignment.Center
    ) {
        // Warm ambient ember shadow under stamp
        Box(
            modifier = Modifier
                .size(220.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x33D4961E), Color.Transparent)
                    )
                )
        )

        Image(
            painter = painterResource(id = R.drawable.img_tap_to_scan_stamp_1797750579397),
            contentDescription = "Tap to scan QR code",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
        )

        // Subtle postmark label positioned inside the inked rubber stamp ring
        Text(
            text = "SECURED\nMONEY",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 6.5.sp,
                lineHeight = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            ),
            color = Color(0xBB1E170D),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 52.dp, top = 66.dp)
                .rotate(-24f)
        )

        // Crisp torn-paper cutout labels matching authentic FamPay stamp collage
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(x = 18.dp, y = (-26).dp)
        ) {
            Box(
                modifier = Modifier
                    .rotate(-5f)
                    .shadow(7.dp, RoundedCornerShape(3.dp))
                    .background(Color(0xFFE6DFD4), RoundedCornerShape(3.dp))
                    .border(0.6.dp, Color(0x38000000), RoundedCornerShape(3.dp))
                    .padding(horizontal = 15.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "tap to",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = (-0.7).sp
                    ),
                    color = Color(0xFF1A1610)
                )
            }
            Spacer(Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .offset(x = 12.dp)
                    .rotate(2.6f)
                    .shadow(8.dp, RoundedCornerShape(3.dp))
                    .background(Color(0xFFDBD2C4), RoundedCornerShape(3.dp))
                    .border(0.6.dp, Color(0x38000000), RoundedCornerShape(3.dp))
                    .padding(horizontal = 19.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "scan",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 31.sp,
                        letterSpacing = (-0.9).sp
                    ),
                    color = Color(0xFF17130E)
                )
            }
        }
    }
}

/**
 * Brushed steel double-loop paperclip pinning the Total Spends card to the tilted Category card.
 */
@Composable
fun PaperclipGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.width(46.dp).height(140.dp)) {
        val w = size.width
        val h = size.height
        rotate(degrees = -12f) {
            // Soft cast shadow on card underneath
            val shadowOuter = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 8.dp.toPx(),
                        top = 8.dp.toPx(),
                        right = w - 2.dp.toPx(),
                        bottom = h,
                        cornerRadius = CornerRadius(17.dp.toPx(), 17.dp.toPx())
                    )
                )
            }
            drawPath(
                shadowOuter,
                color = Color(0x66000000),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )

            // Outer brushed metallic wire
            val outer = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 4.dp.toPx(),
                        top = 4.dp.toPx(),
                        right = w - 4.dp.toPx(),
                        bottom = h - 4.dp.toPx(),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                    )
                )
            }
            drawPath(
                outer,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF2B2B2E), Color(0xFF9E9EA4), Color(0xFF3E3E42), Color(0xFF7A7A80))
                ),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
            // Thin specular highlight ridge
            drawPath(
                outer,
                brush = Brush.linearGradient(
                    listOf(Color(0x44FFFFFF), Color(0x99FFFFFF), Color(0x22FFFFFF))
                ),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Inner metallic wire loop
            val inner = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 10.dp.toPx(),
                        top = 12.dp.toPx(),
                        right = w - 10.dp.toPx(),
                        bottom = h - 24.dp.toPx(),
                        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                    )
                )
            }
            drawPath(
                inner,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF8C8C92), Color(0xFF3A3A3D), Color(0xFFB5B5BA))
                ),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Luxury matte obsidian prepaid card with embossed gold EMV chip, contactless icon,
 * top-edge glass sheen, and geometric brushed bronze/orange "X" facet graphic.
 */
@Composable
fun FamXPrepaidCard(
    holderName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF151517),
        shadowElevation = 14.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Deep matte charcoal horizontal sheen
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF1B1B1E), Color(0xFF101012), Color(0xFF181410)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )

                // Sculpted metallic amber/bronze "X" facets on right
                val topFacet = Path().apply {
                    moveTo(w * 0.56f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h * 0.34f)
                    lineTo(w * 0.72f, h * 0.52f)
                    close()
                }
                drawPath(
                    topFacet,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFC98B20), Color(0xFF8F590B)),
                        start = Offset(w * 0.6f, 0f),
                        end = Offset(w, h * 0.4f)
                    )
                )

                val bottomFacet = Path().apply {
                    moveTo(w * 0.72f, h * 0.48f)
                    lineTo(w, h * 0.68f)
                    lineTo(w, h)
                    lineTo(w * 0.56f, h)
                    close()
                }
                drawPath(
                    bottomFacet,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFA0640C), Color(0xFF5D3604)),
                        start = Offset(w * 0.7f, h * 0.5f),
                        end = Offset(w, h)
                    )
                )

                val crossDiag = Path().apply {
                    moveTo(w * 0.44f, 0f)
                    lineTo(w * 0.56f, 0f)
                    lineTo(w * 0.76f, h * 0.5f)
                    lineTo(w * 0.56f, h)
                    lineTo(w * 0.44f, h)
                    lineTo(w * 0.64f, h * 0.5f)
                    close()
                }
                drawPath(
                    crossDiag,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF452905), Color(0xFF7D4B08), Color(0xFF331D03))
                    )
                )

                // Razor-thin specular sheen highlight sweeping diagonally
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, Color(0x40FFE1A8), Color.Transparent)),
                    start = Offset(w * 0.15f, 0f),
                    end = Offset(w * 0.65f, h),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Subtle rim border around card
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x11FFFFFF), Color(0x22FF8A00))),
                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "fam",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 27.sp
                                ),
                                color = PureWhite
                            )
                            Text(
                                text = "X",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 29.sp
                                ),
                                color = EmberOrange
                            )
                        }
                        Text(
                            text = holderName.uppercase(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color(0xFFC8C8C8)
                        )
                    }

                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = null,
                        tint = Color(0xAAFFFFFF),
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Embossed metallic EMV chip
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFE5C16A), Color(0xFFB38629), Color(0xFFF0D488))
                            )
                        )
                        .border(0.8.dp, Color(0x884A3206), RoundedCornerShape(6.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val lineC = Color(0x664A3206)
                        drawLine(lineC, Offset(0f, size.height * 0.35f), Offset(size.width, size.height * 0.35f), 0.9.dp.toPx())
                        drawLine(lineC, Offset(0f, size.height * 0.65f), Offset(size.width, size.height * 0.65f), 0.9.dp.toPx())
                        drawLine(lineC, Offset(size.width * 0.38f, 0f), Offset(size.width * 0.38f, size.height), 0.9.dp.toPx())
                        drawLine(lineC, Offset(size.width * 0.66f, 0f), Offset(size.width * 0.66f, size.height), 0.9.dp.toPx())
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Prepaid", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA0A0A0))
                    Text(
                        "FamCard",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "TEST",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmberOrange,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0x38FF6B00))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * Photorealistic studio-rendered 3D glass savings jar filled with coins,
 * seamlessly blended on obsidian black with a realistic hanging kraft price tag.
 */
@Composable
fun KeeperJarGraphic(
    keeperBalancePaise: Long,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(300.dp)
            .height(340.dp),
        contentAlignment = Alignment.Center
    ) {
        // Warm ambient rim glow behind glass jar
        Box(
            modifier = Modifier
                .size(280.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x2EFF8A00), Color(0x10FFD46B), Color.Transparent)
                    )
                )
        )

        Image(
            painter = painterResource(id = R.drawable.img_keeper_jar_1797750582745),
            contentDescription = "Keeper glass savings jar",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Realistic draped twine cord from jar glass shoulder to tag eyelets
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val neckY = size.height * 0.245f
            val tagY = size.height * 0.455f
            val leftNeck = Offset(cx - 68.dp.toPx(), neckY)
            val rightNeck = Offset(cx + 68.dp.toPx(), neckY)
            val leftEyelet = Offset(cx - 86.dp.toPx(), tagY)
            val rightEyelet = Offset(cx + 86.dp.toPx(), tagY)

            val leftCord = Path().apply {
                moveTo(leftNeck.x, leftNeck.y)
                quadraticTo(cx - 94.dp.toPx(), size.height * 0.34f, leftEyelet.x, leftEyelet.y)
            }
            val rightCord = Path().apply {
                moveTo(rightNeck.x, rightNeck.y)
                quadraticTo(cx + 94.dp.toPx(), size.height * 0.34f, rightEyelet.x, rightEyelet.y)
            }
            drawPath(leftCord, color = Color(0x66000000), style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round))
            drawPath(leftCord, color = Color(0xFFD5A174), style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
            drawPath(rightCord, color = Color(0x66000000), style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round))
            drawPath(rightCord, color = Color(0xFFD5A174), style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
        }

        // Hanging warm kraft-cream tag centered across the clear middle glass section
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF3E2D4),
            shadowElevation = 16.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0C8B4)),
            modifier = Modifier
                .width(208.dp)
                .offset(y = (-8).dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFAF0E6), Color(0xFFEAD1BC))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Metal eyelet holes on left & right edge
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .align(Alignment.CenterStart)
                        .offset(x = (-10).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF281D15))
                        .border(1.5.dp, Color(0xFFC29773), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF281D15))
                        .border(1.5.dp, Color(0xFFC29773), CircleShape)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Keeper balance",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF2C221A)
                    )
                    Text(
                        text = Formatters.formatInr(keeperBalancePaise, showDecimals = false),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp
                        ),
                        color = Color(0xFF15120F)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 12.dp, y = (-12).dp)
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1A1D))
                        .border(1.dp, Color(0x55FFFFFF), CircleShape)
                        .bounceClickable(onClick = onEditClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit Keeper balance",
                        tint = PureWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Glossy 3D metallic brushed gold coin button with crisp recessed slot and tilted rate badge.
 */
@Composable
fun GoldSaveCoinButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(108.dp)
            .height(116.dp)
            .bounceClickable(scaleDown = 0.92f, onClick = onClick)
            .testTag("keeper_save_coin_button"),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .shadow(16.dp, CircleShape, ambientColor = AmberGlow, spotColor = AmberGlow)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFFEE9C), Color(0xFFE0A426), Color(0xFF8C5A06)),
                        center = Offset(32f, 24f),
                        radius = 126f
                    )
                )
                .border(3.5.dp, Color(0xFFC48814), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color(0x55FFF6CC), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(5.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF231905))
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF1F1604)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = EmberOrange,
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(0.6.dp, Color(0x66FFFFFF)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-8).dp)
                .rotate(-4f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Test Earn",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 9.sp),
                    color = PureWhite
                )
                Text(
                    text = "5% / YEAR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 11.sp
                    ),
                    color = PureWhite
                )
            }
        }
    }
}

/**
 * Tiny realistic steel binder clip holding the tilted Autosave status tag.
 */
@Composable
fun BinderClipAutosaveBadge(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(56.dp)
            .height(34.dp)
            .rotate(24f),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Paper status tag
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = if (active) StatusSuccess else Color(0xFFEB4E4E),
            shadowElevation = 6.dp,
            border = androidx.compose.foundation.BorderStroke(0.6.dp, Color(0x44000000)),
            modifier = Modifier.padding(bottom = 1.dp)
        ) {
            Text(
                text = if (active) "active" else "inactive",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp
                ),
                color = ObsidianBg,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
            )
        }

        // Miniature dark metallic binder clip jaws & wire loops
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = 20.dp, height = 16.dp)
        ) {
            val w = size.width
            val h = size.height
            drawLine(
                color = Color(0xFFB5B5BE),
                start = Offset(w * 0.30f, h * 0.70f),
                end = Offset(w * 0.50f, h * 0.12f),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF8C8C94),
                start = Offset(w * 0.70f, h * 0.70f),
                end = Offset(w * 0.50f, h * 0.12f),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawRoundRect(
                color = Color(0xFF1F1F24),
                topLeft = Offset(w * 0.20f, h * 0.55f),
                size = androidx.compose.ui.geometry.Size(w * 0.60f, h * 0.45f),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawLine(
                color = Color(0x66FFFFFF),
                start = Offset(w * 0.26f, h * 0.65f),
                end = Offset(w * 0.74f, h * 0.65f),
                strokeWidth = 0.8.dp.toPx()
            )
        }
    }
}

