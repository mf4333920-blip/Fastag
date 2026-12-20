package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.FamXPrepaidCard
import com.example.ui.components.bounceClickable
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.util.QrCodeUtils
import com.example.viewmodel.WalletUiState

@Composable
fun AccountsScreen(
    uiState: WalletUiState,
    onToggleVisibility: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onCopyHandle: () -> Unit,
    onEditProfileClick: () -> Unit,
    onMonthlyRewindClick: () -> Unit,
    onViewHistoryClick: () -> Unit = {},
    onManageContactsClick: () -> Unit = {},
    onManagePinClick: () -> Unit = {},
    onToggleAlerts: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val context = LocalContext.current
    val qrPayload = remember(profile.fullName, profile.walletHandle) {
        QrCodeUtils.buildFamAppUri(profile.fullName, profile.walletHandle)
    }
    val qrBitmap = remember(qrPayload) {
        QrCodeUtils.generateQrBitmap(qrPayload, 520)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Check Balance Header matching Screenshot_20261219-212935_90b4dd8e.png
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 18.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Check Balance",
                    style = MaterialTheme.typography.titleSmall,
                    color = SilverSecondary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.preferences.hideBalance) "₹ XXXX"
                        else Formatters.formatInr(profile.balancePaise, showDecimals = false),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite,
                        modifier = Modifier.testTag("accounts_balance_text")
                    )
                    IconButton(
                        onClick = onToggleVisibility,
                        modifier = Modifier.testTag("accounts_toggle_visibility")
                    ) {
                        Icon(
                            imageVector = if (uiState.preferences.hideBalance) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle balance",
                            tint = SilverSecondary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1D1D1F),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onAddMoneyClick,
                            modifier = Modifier.testTag("accounts_add_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add money", tint = PureWhite)
                        }
                    }
                }
            }
        }

        // Photorealistic QR Code Frame with floating 3D notes & ₹ coins
        item {
            Box(
                modifier = Modifier.size(278.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFF12100E),
                    border = BorderStroke(1.dp, Color(0xFF33291E)),
                    shadowElevation = 18.dp,
                    modifier = Modifier.size(268.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_qr_backdrop_1797750876456),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Crisp ivory QR code card nestled cleanly inside the dark center frame
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF7F2EC),
                    shadowElevation = 16.dp,
                    modifier = Modifier.size(164.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Wallet QR code for ${profile.walletHandle}",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // Handle copy pill + Edit + Share icon buttons
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF141416),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCopyHandle)
                        .testTag("accounts_copy_handle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = profile.walletHandle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = PureWhite
                        )
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy handle", tint = PureWhite, modifier = Modifier.size(16.dp))
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF141416),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = onEditProfileClick, modifier = Modifier.testTag("accounts_edit_profile")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF141416),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "FamApp test wallet handle: ${profile.walletHandle}")
                            }
                            context.startActivity(Intent.createChooser(intent, "Share handle"))
                        },
                        modifier = Modifier.testTag("accounts_share_handle")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share handle", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // FamX Prepaid Card + Cashback Strip
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .bounceClickable(scaleDown = 0.98f, onClick = onEditProfileClick)
                        .testTag("accounts_card_edit_name")
                ) {
                    FamXPrepaidCard(holderName = profile.fullName)
                }

                Surface(
                    shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                    color = Color(0xFF9E4400),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1% test cashback on all FamCard payments",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }
            }
        }

        // Monthly Rewind Banner Card with studio-rendered fanned currency notes & sticky note arrow
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, Color(0xFF3A361E)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(152.dp)
                    .bounceClickable(scaleDown = 0.98f, onClick = onMonthlyRewindClick)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rewind_notes_1797750877375),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE816190C),
                                        Color(0xCC16190C),
                                        Color(0x2216190C)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "MONTHLY REWIND",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp
                                ),
                                color = Color(0xFFF7E28C)
                            )
                            Text(
                                text = "See how you spent\nlast month",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 24.sp
                                ),
                                color = PureWhite
                            )
                        }

                        Button(
                            onClick = onMonthlyRewindClick,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("accounts_monthly_rewind_button")
                        ) {
                            Text("Let's go", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Manage your money section matching video Wallet tab
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Manage your money",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SilverSecondary,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ManageMoneyRow(
                            icon = Icons.Rounded.History,
                            title = "View FamApp transactions",
                            subtitle = "Full test payment ledger & filters",
                            onClick = onViewHistoryClick
                        )
                        ManageMoneyRow(
                            icon = Icons.Rounded.CreditCard,
                            title = "Saved payment modes",
                            subtitle = "Local FamApp test wallet only",
                            onClick = onAddMoneyClick
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, null, tint = EmberOrange, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Transaction alerts", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text("Local in-app notifications", style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
                            }
                            Switch(
                                checked = uiState.preferences.alertsEnabled,
                                onCheckedChange = onToggleAlerts,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PureWhite,
                                    checkedTrackColor = EmberOrange
                                )
                            )
                        }
                    }
                }
            }
        }

        // FamApp wallet details section matching video
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "FamApp wallet details",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SilverSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ManageMoneyRow(
                            icon = Icons.Rounded.Groups,
                            title = "Manage beneficiaries",
                            subtitle = "Saved test contacts & handles",
                            onClick = onManageContactsClick
                        )
                        ManageMoneyRow(
                            icon = Icons.Rounded.Lock,
                            title = "In-display fingerprint lock",
                            subtitle = if (uiState.preferences.biometricEnabled) "Fingerprint verification active" else "Tap to test optical sensor",
                            onClick = onManagePinClick
                        )
                        ManageMoneyRow(
                            icon = Icons.Rounded.Security,
                            title = "Profile & spend limits",
                            subtitle = "Monthly limit: ${Formatters.formatInr(profile.monthlyLimitPaise, showDecimals = false)}",
                            onClick = onEditProfileClick
                        )
                    }
                }
            }
        }

        // Things to keep in mind safety tips matching video footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Things to keep in mind",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SilverSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SafetyTipCard(
                        text = "Do not send money to unknown IDs",
                        modifier = Modifier.weight(1f)
                    )
                    SafetyTipCard(
                        text = "Keep fingerprint lock turned on",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ManageMoneyRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = EmberOrange, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SilverSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SafetyTipCard(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF141416),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Shield, null, tint = EmberOrange, modifier = Modifier.size(20.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite
            )
        }
    }
}
