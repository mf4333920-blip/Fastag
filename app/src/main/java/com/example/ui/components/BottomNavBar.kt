package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.MutedAsh

enum class MainTab(val label: String) {
    ACCOUNTS("Accounts"),
    SPENDS("Spends"),
    HOME("Home"),
    REWARDS("Rewards"),
    KEEPER("Keeper")
}

@Composable
fun FamAppBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF0A0A0C),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF141416), Color(0xFF28282C), Color(0xFF141416))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val tint by animateColorAsState(
                        targetValue = if (selected) AmberGlow else MutedAsh,
                        label = "nav_tint_${tab.name}"
                    )
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (selected) 20.dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "nav_indicator_${tab.name}"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                            .testTag("nav_${tab.name.lowercase()}_tab"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 5.dp)
                                .height(2.5.dp)
                                .width(indicatorWidth)
                                .clip(CircleShape)
                                .background(if (selected) EmberOrange else Color.Transparent)
                        )

                        when (tab) {
                            MainTab.ACCOUNTS -> Icon(
                                imageVector = if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            MainTab.SPENDS -> Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(
                                        width = 1.6.dp,
                                        color = tint,
                                        shape = RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NorthEast,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            MainTab.HOME -> FamWingIcon(
                                tint = tint,
                                filled = selected,
                                modifier = Modifier.size(23.dp)
                            )
                            MainTab.REWARDS -> Icon(
                                imageVector = if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            MainTab.KEEPER -> KeeperJarIcon(
                                tint = tint,
                                filled = selected,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.1.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tint,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Minimal stylized winged spark icon echoing the real FamPay center Home emblem.
 */
@Composable
private fun FamWingIcon(
    tint: Color,
    filled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.34f)
            cubicTo(w * 0.36f, h * 0.24f, w * 0.56f, h * 0.32f, w * 0.52f, h * 0.52f)
            cubicTo(w * 0.50f, h * 0.32f, w * 0.66f, h * 0.14f, w * 0.88f, h * 0.18f)
            cubicTo(w * 0.72f, h * 0.30f, w * 0.66f, h * 0.44f, w * 0.82f, h * 0.48f)
            cubicTo(w * 0.64f, h * 0.54f, w * 0.54f, h * 0.68f, w * 0.50f, h * 0.88f)
            cubicTo(w * 0.42f, h * 0.72f, w * 0.36f, h * 0.58f, w * 0.16f, h * 0.54f)
            cubicTo(w * 0.32f, h * 0.48f, w * 0.32f, h * 0.40f, w * 0.18f, h * 0.34f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = if (filled) Fill else Stroke(
                width = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Minimal glass mason jar icon matching the real FamPay Keeper tab silhouette.
 */
@Composable
private fun KeeperJarIcon(
    tint: Color,
    filled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = 1.6.dp.toPx()

        // Jar cap
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.30f, h * 0.10f),
            size = Size(w * 0.40f, h * 0.14f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = if (filled) Fill else Stroke(width = strokeW, join = StrokeJoin.Round)
        )

        // Jar body
        val body = Path().apply {
            moveTo(w * 0.33f, h * 0.25f)
            lineTo(w * 0.67f, h * 0.25f)
            lineTo(w * 0.76f, h * 0.40f)
            lineTo(w * 0.76f, h * 0.82f)
            quadraticTo(w * 0.76f, h * 0.90f, w * 0.64f, h * 0.90f)
            lineTo(w * 0.36f, h * 0.90f)
            quadraticTo(w * 0.24f, h * 0.90f, w * 0.24f, h * 0.82f)
            lineTo(w * 0.24f, h * 0.40f)
            close()
        }
        if (filled) {
            drawPath(body, color = tint.copy(alpha = 0.22f), style = Fill)
        }
        drawPath(
            path = body,
            color = tint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Tiny coin line inside when selected
        if (filled) {
            drawLine(
                color = tint,
                start = Offset(w * 0.36f, h * 0.66f),
                end = Offset(w * 0.64f, h * 0.66f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.40f, h * 0.76f),
                end = Offset(w * 0.60f, h * 0.76f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
