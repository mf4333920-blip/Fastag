package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.TestModePill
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
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Rewards", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                    TestModePill("TEST COINS")
                }

                // Top 3 counter pills matching video 1:46 (Coins | Rewards | Vouchers)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RewardStatPill(
                        icon = Icons.Rounded.MonetizationOn,
                        value = "${profile.rewardsCoins}",
                        tint = AmberGlow,
                        modifier = Modifier.weight(1f)
                    )
                    RewardStatPill(
                        icon = Icons.Rounded.EmojiEvents,
                        value = com.example.util.Formatters.formatInr(profile.keeperRewardsPaise, showDecimals = false),
                        tint = EmberOrange,
                        modifier = Modifier.weight(1f)
                    )
                    RewardStatPill(
                        icon = Icons.Rounded.ConfirmationNumber,
                        value = "${claimed.size}/4",
                        tint = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Hero Coin Balance Banner
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF2B1300), Color(0xFF18100A), Color(0xFF121212))
                                )
                            )
                            .padding(22.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Your FamCoins", style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
                                Text(
                                    text = "${profile.rewardsCoins}",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AmberGlow
                                )
                                Text(
                                    text = "Simulated reward points • no cash value",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SilverSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(SoftEmberTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, null, tint = AmberGlow, modifier = Modifier.size(34.dp))
                            }
                        }
                    }
                }

                Button(
                    onClick = onScanQrClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Rounded.QrCodeScanner, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Scan QR to Earn +10 Coins", style = MaterialTheme.typography.labelLarge)
                }

                Text("Claimable Milestones", style = MaterialTheme.typography.titleMedium, color = PureWhite)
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
                    .padding(horizontal = 20.dp)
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

        // Test Vouchers & Perks 2x2 Storefront matching video 1:58-2:00
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Tech & Game Steals (Test)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VoucherStealTile("Gaming Pack", "Win 2x Coins", Icons.Rounded.SportsEsports, EmberOrange, Modifier.weight(1f))
                    VoucherStealTile("Shopping Perk", "Up to 5% Coins", Icons.Rounded.ShoppingBag, AmberGlow, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VoucherStealTile("Gift Cards", "Test voucher box", Icons.Rounded.CardGiftcard, Color(0xFF22C55E), Modifier.weight(1f))
                    VoucherStealTile("QR Streak", "Scan to unlock", Icons.Rounded.QrCodeScanner, EmberOrange, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RewardStatPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF161619),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = PureWhite
            )
        }
    }
}

@Composable
private fun VoucherStealTile(
    title: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = GraphiteCard,
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier.height(112.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                Text(badge, style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
    }
}
