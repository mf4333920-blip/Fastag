package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BinderClipAutosaveBadge
import com.example.ui.components.GoldSaveCoinButton
import com.example.ui.components.KeeperJarGraphic
import com.example.ui.components.SimulatedBanner
import com.example.ui.components.bounceClickable
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.viewmodel.WalletUiState

@Composable
fun KeeperScreen(
    uiState: WalletUiState,
    onProfileClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSaveToKeeper: (Long) -> Unit,
    onWithdrawFromKeeper: (Long) -> Unit,
    onToggleAutosave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val firstName = profile.fullName.substringBefore(" ").ifBlank { "My" }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header: Avatar | "{FirstName}'s Keeper" | Help & History icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = R.drawable.famapp_avatar_1797749224552),
                contentDescription = stringResource(R.string.cd_profile_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, EmberOrange, CircleShape)
                    .clickable(onClick = onProfileClick)
            )
            Text(
                text = "$firstName's Keeper",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = PureWhite
            )
            Row {
                IconButton(onClick = { showHelpDialog = true }) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "Keeper info", tint = PureWhite)
                }
                IconButton(onClick = onHistoryClick) {
                    Icon(Icons.Rounded.History, contentDescription = "Keeper history", tint = PureWhite)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "A saving jar for your\nemergencies",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            ),
            color = PureWhite,
            textAlign = TextAlign.Center
        )

        // Hero Glass Coin Jar Graphic
        KeeperJarGraphic(
            keeperBalancePaise = profile.keeperBalancePaise,
            onEditClick = { showSaveDialog = true }
        )

        // Total Rewards Pill matching screenshot (styled in rich ember-orange!)
        Surface(
            shape = CircleShape,
            color = Color(0xFF9E4200),
            modifier = Modifier
                .clip(CircleShape)
                .clickable { showHelpDialog = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "FamApp",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFFFFD86B)
                )
                Text(
                    text = "Total Rewards  ${Formatters.formatInr(profile.keeperRewardsPaise)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Icon(Icons.Rounded.ChevronRight, null, tint = PureWhite, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(26.dp))

        // Bottom 3-action dock: Withdraw | Gold Save Coin | Autosave
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Withdraw
            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(92.dp)
                    .bounceClickable(scaleDown = 0.92f) { showWithdrawDialog = true }
                    .testTag("keeper_withdraw_button"),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF161618),
                    border = BorderStroke(1.dp, Color(0xFF2B2B2E)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(78.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.WarningAmber, null, tint = SilverSecondary, modifier = Modifier.size(28.dp))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF252528),
                    border = BorderStroke(0.6.dp, CardBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-6).dp)
                ) {
                    Text(
                        text = "Withdraw",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            // Center Gold Save Coin Button
            GoldSaveCoinButton(onClick = { showSaveDialog = true })

            // Autosave with realistic metallic binder clip holding tilted inactive/active tag
            Box(
                modifier = Modifier
                    .width(102.dp)
                    .height(102.dp)
                    .bounceClickable(scaleDown = 0.92f, onClick = onToggleAutosave)
                    .testTag("keeper_autosave_button"),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF161618),
                    border = BorderStroke(1.dp, if (profile.autosaveEnabled) StatusSuccess else Color(0xFF2B2B2E)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(78.dp).offset(y = 10.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Autorenew,
                            null,
                            tint = if (profile.autosaveEnabled) StatusSuccess else PureWhite,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                BinderClipAutosaveBadge(
                    active = profile.autosaveEnabled,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF252528),
                    border = BorderStroke(0.6.dp, CardBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-6).dp)
                ) {
                    Text(
                        text = "Autosave",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        KeeperTransferDialog(
            title = "Save to Keeper",
            subtitle = "Available wallet balance: ${Formatters.formatInr(profile.balancePaise)}",
            ctaLabel = "Save Now",
            onDismiss = { showSaveDialog = false },
            onConfirm = { paise ->
                onSaveToKeeper(paise)
                showSaveDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        KeeperTransferDialog(
            title = "Withdraw from Keeper",
            subtitle = "Available Keeper balance: ${Formatters.formatInr(profile.keeperBalancePaise)}",
            ctaLabel = "Withdraw",
            onDismiss = { showWithdrawDialog = false },
            onConfirm = { paise ->
                onWithdrawFromKeeper(paise)
                showWithdrawDialog = false
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = CharcoalSurface,
            titleContentColor = PureWhite,
            textContentColor = SilverSecondary,
            title = { Text("About Keeper Jar") },
            text = { Text("Keeper lets you set aside simulated funds from your local test wallet into an emergency savings jar. No real interest or banking deposits occur.") },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) { Text("Got it") }
            }
        )
    }
}

@Composable
private fun KeeperTransferDialog(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var input by remember { mutableStateOf("100") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        titleContentColor = PureWhite,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
                SimulatedBanner("Simulated local wallet transfer only.")
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { c -> c.isDigit() || c == '.' }; err = null },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                if (err != null) {
                    Text(err!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paise = Formatters.parseRupeesToPaise(input)
                    if (paise == null) err = "Enter a valid amount." else onConfirm(paise)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) { Text(ctaLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SilverSecondary) }
        }
    )
}
