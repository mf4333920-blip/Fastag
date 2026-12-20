package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.SponsorsCarouselSection
import com.example.ui.components.bounceClickable
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SoftEmberTint
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.viewmodel.WalletUiState

private data class RewardMilestone(
    val id: String,
    val title: String,
    val subtitle: String,
    val coins: Int,
    val icon: ImageVector
)

@Composable
fun RewardsScreen(
    uiState: WalletUiState,
    onClaimReward: (id: String, coins: Int) -> Unit,
    onScanQrClick: () -> Unit,
    onOpenRechargeCode: () -> Unit = onScanQrClick,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val claimed = uiState.claimedRewardIdSet

    val milestones = listOf(
        RewardMilestone("rw_qr_scan", "QR Explorer Bonus", "Scan a test QR code from camera or gallery", 50, Icons.Rounded.QrCodeScanner),
        RewardMilestone("rw_streak", "Daily Check-in", "Claim today's bonus test coins", 30, Icons.Rounded.LocalFireDepartment),
        RewardMilestone("rw_keeper", "Keeper Saver", "Save funds in your emergency jar", 75, Icons.Rounded.EmojiEvents),
        RewardMilestone("rw_gift", "Welcome Reward", "Bonus coins for setting up FamApp", 100, Icons.Rounded.CardGiftcard)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top glowing counter pills matching Screenshot_20261220-173359_5ee5fd38.png
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlowingRewardPill(
                    icon = Icons.Rounded.MonetizationOn,
                    value = "${profile.rewardsCoins}",
                    accent = EmberOrange,
                    modifier = Modifier.weight(1f)
                )
                GlowingRewardPill(
                    icon = Icons.Rounded.EmojiEvents,
                    value = Formatters.formatInr(profile.keeperRewardsPaise, showDecimals = false),
                    accent = AmberGlow,
                    modifier = Modifier.weight(1f)
                )
                GlowingRewardPill(
                    icon = Icons.Rounded.ConfirmationNumber,
                    value = "${claimed.size}/4",
                    accent = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Exclusive Giveaways Hero Smartphone Stage Banner
        item {
            Surface(
                shape = RoundedCornerShape(0.dp),
                color = Color(0xFF0E0905),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .bounceClickable(scaleDown = 0.99f, onClick = onOpenRechargeCode)
                    .testTag("rewards_giveaway_banner")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rewards_phone_1797768419989),
                        contentDescription = "Exclusive giveaways stage",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xEE080808),
                                        0.48f to Color(0x880A0704),
                                        1.0f to Color(0x00000000)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Exclusive Giveaways",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFE5FF4D)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "with",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontStyle = FontStyle.Italic
                                ),
                                color = PureWhite
                            )
                            Text(
                                text = "FamApp",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = EmberOrange
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = PureWhite,
                            modifier = Modifier
                                .bounceClickable(scaleDown = 0.94f, onClick = onOpenRechargeCode)
                                .testTag("rewards_know_more_button")
                        ) {
                            Text(
                                text = "Know more",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianBg,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Insider Perforated Coupon Ticket Card matching screenshot
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1A1816),
                        border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.6f)),
                        modifier = Modifier.rotate(-4f)
                    ) {
                        Text(
                            text = "insider",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "Insane deals, for the Fam!",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite
                    )
                }

                // Perforated Ticket Container
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF18181A),
                    border = BorderStroke(1.dp, Color(0xFF2D2D32)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .bounceClickable(scaleDown = 0.97f, onClick = onOpenRechargeCode)
                        .testTag("rewards_insider_ticket")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Creative Pro Pass",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = EmberOrange
                                )
                                Text(
                                    text = "Create stunning posts, videos & more",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 20.sp
                                    ),
                                    color = PureWhite
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "₹4000",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = SilverSecondary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(AmberGlow)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "TEST PERK",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = ObsidianBg
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight()
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_rewards_insider_1797768418160),
                                    contentDescription = "Creative editor pass preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // Dashed vertical tear line + top/bottom cutout notches
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val tearX = size.width * 0.525f
                            drawLine(
                                color = Color(0xFF4A4A52),
                                start = Offset(tearX, 16.dp.toPx()),
                                end = Offset(tearX, size.height - 16.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                            )
                            drawCircle(color = ObsidianBg, radius = 9.dp.toPx(), center = Offset(tearX, 0f))
                            drawCircle(color = ObsidianBg, radius = 9.dp.toPx(), center = Offset(tearX, size.height))
                        }
                    }
                }
            }
        }

        // Limited Edition Header + 2-Column Perforated Deal Cards
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "limited  ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Normal
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "EDITION",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        ),
                        color = EmberOrange
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NotchedEditionCard(
                        imageRes = R.drawable.img_deal_earbuds_1797767464320,
                        brand = "AUDIO LAB",
                        line1 = "Grab earbuds",
                        strikePrice = "₹2999",
                        dealPrice = "Test perk",
                        onClick = onOpenRechargeCode,
                        modifier = Modifier.weight(1f)
                    )
                    NotchedEditionCard(
                        imageRes = R.drawable.img_deal_streetwear_1797767465782,
                        brand = "STREET DROP",
                        line1 = "Limited apparel",
                        strikePrice = "₹999",
                        dealPrice = "20% coins",
                        onClick = onOpenRechargeCode,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Official Partners & Sponsors Strip
        item {
            SponsorsCarouselSection(
                onSponsorClick = { onOpenRechargeCode() },
                title = "Sponsored Drops",
                subtitle = "PARTNERS • TEST",
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        // Claimable Milestones Section (working interactive coins!)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Claimable Milestones", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                Text("Test coins only", style = MaterialTheme.typography.labelSmall, color = SilverSecondary)
            }
        }

        items(milestones, key = { it.id }) { item ->
            val isClaimed = claimed.contains(item.id)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(SoftEmberTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, null, tint = EmberOrange, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
                    }
                    if (isClaimed) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                            Text("Claimed", style = MaterialTheme.typography.labelMedium, color = StatusSuccess)
                        }
                    } else {
                        Button(
                            onClick = { onClaimReward(item.id, item.coins) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("claim_reward_${item.id}")
                        ) {
                            Text("+${item.coins}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onScanQrClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.QrCodeScanner, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Scan QR to Earn +10 Coins", style = MaterialTheme.typography.labelLarge, color = PureWhite)
            }
        }
    }
}

@Composable
private fun GlowingRewardPill(
    icon: ImageVector,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF131316),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.72f)),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = PureWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NotchedEditionCard(
    imageRes: Int,
    brand: String,
    line1: String,
    strikePrice: String,
    dealPrice: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF151517),
        border = BorderStroke(1.dp, Color(0xFF28282D)),
        modifier = modifier
            .height(238.dp)
            .clip(RoundedCornerShape(22.dp))
            .bounceClickable(scaleDown = 0.96f, onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "$brand $line1",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = brand,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        ),
                        color = PureWhite,
                        maxLines = 1
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = line1,
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strikePrice,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = SilverSecondary
                            )
                            Text(
                                text = dealPrice,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AmberGlow
                            )
                        }
                    }
                }
            }
            // Side tear-notches + dashed line for authentic ticket card feel
            Canvas(modifier = Modifier.fillMaxSize()) {
                val y = size.height * 0.72f
                drawLine(
                    color = Color(0xFF333338),
                    start = Offset(12.dp.toPx(), y),
                    end = Offset(size.width - 12.dp.toPx(), y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
                drawCircle(color = ObsidianBg, radius = 6.dp.toPx(), center = Offset(0f, y))
                drawCircle(color = ObsidianBg, radius = 6.dp.toPx(), center = Offset(size.width, y))
            }
        }
    }
}
