package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.security.BiometricAvailability
import com.example.security.BiometricHelper
import com.example.security.BiometricHelper.findFragmentActivity
import com.example.ui.components.InDisplayFingerprintPad
import com.example.ui.components.TestModePill
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SoftEmberTint
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorTint
import com.example.util.Formatters
import com.example.viewmodel.WalletUiState

@Composable
fun ProfileScreen(
    uiState: WalletUiState,
    onCopyHandle: () -> Unit,
    onSaveProfile: (name: String, email: String, phone: String, handle: String, limitPaise: Long, onResult: (Boolean, String?) -> Unit) -> Unit,
    onSetupOrChangePin: () -> Unit,
    onRemovePin: () -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit = {},
    onToggleHideBalance: (Boolean) -> Unit,
    onToggleAlerts: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onLogout: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) BackHandler(onBack = onBack)
    val context = LocalContext.current
    val profile = uiState.profile ?: return
    var showEditDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showFingerprintSheet by remember { mutableStateOf(false) }
    var fpStatusMessage by remember { mutableStateOf<String?>(null) }
    var fpScanning by remember { mutableStateOf(false) }
    var fpVerified by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onBack != null) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = PureWhite
                                )
                            }
                        }
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureWhite
                        )
                    }
                    TestModePill("LOCAL ACCOUNT")
                }

                // Profile Hero Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.famapp_avatar_1797749224552),
                            contentDescription = stringResource(R.string.cd_profile_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .border(2.dp, EmberOrange, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = profile.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Text(
                                text = profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onCopyHandle)
                            ) {
                                Text(
                                    text = profile.walletHandle,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = EmberOrange
                                )
                                Icon(Icons.Rounded.ContentCopy, null, tint = EmberOrange, modifier = Modifier.size(13.dp))
                            }
                        }
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("profile_edit_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = EmberOrange)
                        }
                    }
                }
            }
        }

        // Security section
        item {
            SectionGroup(title = "Security", modifier = Modifier.padding(horizontal = 20.dp)) {
                ProfileNavRow(
                    icon = Icons.Rounded.Pin,
                    title = if (uiState.hasPinConfigured) "Change Payment PIN" else "Set Payment PIN",
                    subtitle = if (uiState.hasPinConfigured) {
                        "Configured • ${uiState.configuredPinLength}-digit salted hash"
                    } else {
                        "Protect payments with a 4 or 6 digit PIN"
                    },
                    onClick = onSetupOrChangePin,
                    testTag = "profile_pin_row"
                )
                HorizontalDivider(color = CardBorder)
                ProfileSwitchRow(
                    icon = Icons.Rounded.Lock,
                    title = "App Lock on Launch",
                    subtitle = "Require PIN or fingerprint when opening FamApp",
                    checked = uiState.preferences.appLockEnabled,
                    onCheckedChange = onToggleAppLock,
                    testTag = "profile_applock_switch"
                )
                HorizontalDivider(color = CardBorder)
                ProfileSwitchRow(
                    icon = Icons.Rounded.Fingerprint,
                    title = "In-Display Fingerprint",
                    subtitle = "Use device biometric sensor on lock & PIN screen",
                    checked = uiState.preferences.biometricEnabled,
                    onCheckedChange = onToggleBiometric,
                    testTag = "profile_biometric_switch"
                )
                HorizontalDivider(color = CardBorder)
                ProfileNavRow(
                    icon = Icons.Rounded.Fingerprint,
                    title = "Test Fingerprint Sensor",
                    subtitle = "Open optical under-display scanner",
                    onClick = {
                        fpStatusMessage = null
                        fpVerified = false
                        fpScanning = false
                        showFingerprintSheet = true
                    },
                    testTag = "profile_test_fingerprint_row"
                )
                HorizontalDivider(color = CardBorder)
                ProfileSwitchRow(
                    icon = Icons.Rounded.VisibilityOff,
                    title = "Hide Balance by Default",
                    subtitle = "Mask wallet amount on Home screen",
                    checked = uiState.preferences.hideBalance,
                    onCheckedChange = onToggleHideBalance,
                    testTag = "profile_hide_balance_switch"
                )
                if (uiState.hasPinConfigured) {
                    HorizontalDivider(color = CardBorder)
                    ProfileNavRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = "Remove Payment PIN",
                        subtitle = "Clear saved PIN hash and disable App Lock",
                        iconTint = StatusError,
                        onClick = onRemovePin,
                        testTag = "profile_remove_pin_row"
                    )
                }
            }
        }

        // Preferences section
        item {
            SectionGroup(title = "Preferences", modifier = Modifier.padding(horizontal = 20.dp)) {
                ProfileSwitchRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Payment Alerts",
                    subtitle = "Show badge for simulated activity",
                    checked = uiState.preferences.alertsEnabled,
                    onCheckedChange = onToggleAlerts,
                    testTag = "profile_alerts_switch"
                )
                HorizontalDivider(color = CardBorder)
                ProfileSwitchRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Keypad Haptics",
                    subtitle = "Subtle vibration when entering PIN",
                    checked = uiState.preferences.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    testTag = "profile_haptics_switch"
                )
                HorizontalDivider(color = CardBorder)
                ProfileNavRow(
                    icon = Icons.Rounded.DeleteSweep,
                    title = "Clear Test History",
                    subtitle = "Remove all recorded test transactions",
                    onClick = { showClearDialog = true },
                    testTag = "profile_clear_history_row"
                )
                HorizontalDivider(color = CardBorder)
                ProfileNavRow(
                    icon = Icons.Rounded.Info,
                    title = "About FamApp Wallet",
                    subtitle = "Monthly limit: ${Formatters.formatInr(profile.monthlyLimitPaise, showDecimals = false)}",
                    onClick = { showInfoDialog = true },
                    testTag = "profile_about_row"
                )
            }
        }

        // Logout CTA
        item {
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = StatusErrorTint,
                    contentColor = StatusError
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(54.dp)
                    .testTag("profile_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Log Out", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = profile.fullName,
            initialEmail = profile.email,
            initialPhone = profile.phone,
            initialHandle = profile.walletHandle,
            initialLimitRupees = (profile.monthlyLimitPaise / 100L).toString(),
            onDismiss = { showEditDialog = false },
            onSave = { name, email, phone, handle, limitPaise, onErr ->
                onSaveProfile(name, email, phone, handle, limitPaise) { ok, err ->
                    if (ok) showEditDialog = false else onErr(err ?: "Could not save profile.")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = CharcoalSurface,
            titleContentColor = PureWhite,
            textContentColor = SilverSecondary,
            title = { Text("Log out of FamApp?") },
            text = { Text("Your local profile, encrypted PIN hash, and test transactions remain saved on this device.") },
            confirmButton = {
                Button(
                    onClick = { showLogoutDialog = false; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) { Text("Log Out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = SilverSecondary)
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CharcoalSurface,
            titleContentColor = PureWhite,
            textContentColor = SilverSecondary,
            title = { Text("Clear test history?") },
            text = { Text("This deletes all saved transaction entries from local storage while keeping your wallet balance and profile.") },
            confirmButton = {
                Button(
                    onClick = { showClearDialog = false; onClearHistory() },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = SilverSecondary)
                }
            }
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = CharcoalSurface,
            titleContentColor = PureWhite,
            textContentColor = SilverSecondary,
            title = { Text("FamApp Prototype") },
            text = {
                Text(
                    "FamApp is a local wallet UI prototype built for testing flows such as QR scanning, encrypted Payment PIN verification, and ledger tracking. It is not connected to real banking or UPI networks, and no real money is transferred."
                )
            },
            confirmButton = {
                Button(
                    onClick = { showInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) { Text("Got it") }
            }
        )
    }

    if (showFingerprintSheet) {
        AlertDialog(
            onDismissRequest = { showFingerprintSheet = false },
            containerColor = ObsidianBg,
            titleContentColor = PureWhite,
            textContentColor = SilverSecondary,
            title = {
                Text(
                    text = "In-Display Fingerprint",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Touch the glowing optical sensor below to verify using your device biometrics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverSecondary
                    )
                    InDisplayFingerprintPad(
                        onTapSensor = {
                            fpStatusMessage = null
                            when (val status = BiometricHelper.checkAvailability(context)) {
                                BiometricAvailability.Ready -> {
                                    val activity = context.findFragmentActivity()
                                    if (activity == null) {
                                        fpStatusMessage = "Unable to open biometric prompt on this device."
                                    } else {
                                        fpScanning = true
                                        BiometricHelper.launchPrompt(
                                            activity = activity,
                                            title = "Verify Fingerprint",
                                            subtitle = "Touch your fingerprint sensor to test FamApp lock",
                                            negativeButtonText = "Cancel",
                                            onSuccess = {
                                                fpScanning = false
                                                fpVerified = true
                                                fpStatusMessage = "Fingerprint verified successfully."
                                            },
                                            onError = { err ->
                                                fpScanning = false
                                                fpStatusMessage = err
                                            }
                                        )
                                    }
                                }
                                is BiometricAvailability.Unavailable -> {
                                    fpScanning = false
                                    fpStatusMessage = status.reason
                                }
                            }
                        },
                        size = 86.dp,
                        scanning = fpScanning,
                        verified = fpVerified,
                        label = when {
                            fpVerified -> "Verified"
                            fpScanning -> "Scanning..."
                            else -> "Tap optical sensor"
                        },
                        hapticsEnabled = uiState.preferences.hapticsEnabled
                    )
                    if (fpStatusMessage != null) {
                        Text(
                            text = fpStatusMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (fpVerified) com.example.ui.theme.StatusSuccess else EmberOrange
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showFingerprintSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SectionGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = SilverSecondary,
            modifier = Modifier.padding(start = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = GraphiteCard,
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: androidx.compose.ui.graphics.Color = EmberOrange,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (iconTint == StatusError) StatusErrorTint else SoftEmberTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = SilverSecondary)
    }
}

@Composable
private fun ProfileSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SoftEmberTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = EmberOrange, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = EmberOrange,
                uncheckedThumbColor = SilverSecondary,
                uncheckedTrackColor = ObsidianBg,
                uncheckedBorderColor = CardBorder
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    initialHandle: String,
    initialLimitRupees: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Long, (String) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf(initialPhone) }
    var handle by remember { mutableStateOf(initialHandle) }
    var limit by remember { mutableStateOf(initialLimitRupees) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        titleContentColor = PureWhite,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    label = { Text("Email") },
                    singleLine = true,
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = { Text("Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it; error = null },
                    label = { Text("Wallet Handle") },
                    singleLine = true,
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = limit,
                    onValueChange = { limit = it.filter { c -> c.isDigit() }; error = null },
                    label = { Text("Monthly Limit (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limitPaise = (limit.toLongOrNull() ?: 0L) * 100L
                    onSave(name, email, phone, handle, limitPaise) { msg -> error = msg }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverSecondary)
            }
        }
    )
}
