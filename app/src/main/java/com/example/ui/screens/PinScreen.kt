package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.PinVerifyOutcome
import com.example.security.BiometricAvailability
import com.example.security.BiometricHelper
import com.example.security.BiometricHelper.findFragmentActivity
import com.example.ui.components.InDisplayFingerprintPad
import com.example.ui.components.PinDotsIndicator
import com.example.ui.components.SecurePinKeypad
import com.example.ui.components.TestModePill
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SoftEmberTint
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusError
import com.example.util.Formatters
import com.example.viewmodel.PendingPayment
import com.example.viewmodel.PinMode

private enum class PinStage {
    VERIFY_CURRENT,
    ENTER_NEW,
    CONFIRM_NEW,
    VERIFY
}

@Composable
fun PinScreen(
    mode: PinMode,
    configuredPinLength: Int,
    pendingPayment: PendingPayment?,
    hapticsEnabled: Boolean,
    biometricEnabled: Boolean = true,
    isProcessing: Boolean,
    externalFeedback: String?,
    onClearFeedback: () -> Unit,
    onSavePin: (String, (Boolean, String?) -> Unit) -> Unit,
    onVerifyPin: (String, (PinVerifyOutcome) -> Unit) -> Unit,
    onSwitchToChangePin: () -> Unit,
    onPaymentAuthorized: () -> Unit,
    onUnlockAuthorized: () -> Unit,
    onBack: () -> Unit
) {
    val allowBack = mode != PinMode.VERIFY_FOR_UNLOCK
    if (allowBack) {
        BackHandler(onBack = onBack)
    }

    var stage by remember(mode) {
        mutableStateOf(
            when (mode) {
                PinMode.CREATE -> PinStage.ENTER_NEW
                PinMode.CHANGE_PIN -> PinStage.VERIFY_CURRENT
                PinMode.VERIFY_FOR_PAYMENT, PinMode.VERIFY_FOR_UNLOCK -> PinStage.VERIFY
            }
        )
    }

    var selectedLength by remember(mode, configuredPinLength) {
        mutableIntStateOf(
            when (mode) {
                PinMode.CREATE -> 4
                PinMode.CHANGE_PIN -> configuredPinLength
                PinMode.VERIFY_FOR_PAYMENT, PinMode.VERIFY_FOR_UNLOCK -> configuredPinLength
            }
        )
    }

    val context = LocalContext.current
    var enteredDigits by remember { mutableStateOf("") }
    var firstEntryTemp by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var shakeCount by remember { mutableIntStateOf(0) }
    var isLocked by remember { mutableStateOf(false) }
    var biometricScanning by remember { mutableStateOf(false) }
    var biometricVerified by remember { mutableStateOf(false) }

    val showInDisplaySensor = biometricEnabled &&
        (mode == PinMode.VERIFY_FOR_UNLOCK || mode == PinMode.VERIFY_FOR_PAYMENT) &&
        stage == PinStage.VERIFY

    val triggerBiometric: () -> Unit = {
        localError = null
        onClearFeedback()
        when (val status = BiometricHelper.checkAvailability(context)) {
            BiometricAvailability.Ready -> {
                val activity = context.findFragmentActivity()
                if (activity == null) {
                    localError = "Unable to open fingerprint prompt. Use your PIN."
                } else {
                    biometricScanning = true
                    BiometricHelper.launchPrompt(
                        activity = activity,
                        title = if (mode == PinMode.VERIFY_FOR_PAYMENT) "Authorize Payment" else "Unlock FamApp",
                        subtitle = if (mode == PinMode.VERIFY_FOR_PAYMENT && pendingPayment != null) {
                            "Touch sensor to approve ${Formatters.formatInr(pendingPayment.amountPaise)}"
                        } else {
                            "Touch the in-display fingerprint sensor"
                        },
                        onSuccess = {
                            biometricScanning = false
                            biometricVerified = true
                            if (mode == PinMode.VERIFY_FOR_PAYMENT) {
                                onPaymentAuthorized()
                            } else {
                                onUnlockAuthorized()
                            }
                        },
                        onError = { err ->
                            biometricScanning = false
                            localError = err
                        }
                    )
                }
            }
            is BiometricAvailability.Unavailable -> {
                biometricScanning = false
                localError = status.reason
            }
        }
    }

    val activeTargetLength = when (stage) {
        PinStage.VERIFY_CURRENT, PinStage.VERIFY -> configuredPinLength
        PinStage.ENTER_NEW, PinStage.CONFIRM_NEW -> selectedLength
    }

    val errorText = localError ?: externalFeedback

    LaunchedEffect(stage) {
        enteredDigits = ""
        localError = null
        onClearFeedback()
    }

    fun submitCurrent() {
        if (enteredDigits.length != activeTargetLength || isProcessing) return

        when (stage) {
            PinStage.VERIFY_CURRENT -> {
                onVerifyPin(enteredDigits) { outcome ->
                    when (outcome) {
                        PinVerifyOutcome.Success -> {
                            isLocked = false
                            enteredDigits = ""
                            stage = PinStage.ENTER_NEW
                        }
                        is PinVerifyOutcome.WrongPin -> {
                            enteredDigits = ""
                            shakeCount++
                        }
                        is PinVerifyOutcome.LockedOut -> {
                            isLocked = true
                            enteredDigits = ""
                            shakeCount++
                        }
                        PinVerifyOutcome.NotConfigured -> {
                            stage = PinStage.ENTER_NEW
                        }
                    }
                }
            }
            PinStage.ENTER_NEW -> {
                firstEntryTemp = enteredDigits
                enteredDigits = ""
                localError = null
                stage = PinStage.CONFIRM_NEW
            }
            PinStage.CONFIRM_NEW -> {
                if (enteredDigits == firstEntryTemp) {
                    val toSave = enteredDigits
                    firstEntryTemp = ""
                    enteredDigits = ""
                    onSavePin(toSave) { ok, err ->
                        if (!ok) {
                            localError = err ?: "Unable to save PIN."
                            shakeCount++
                        }
                    }
                } else {
                    enteredDigits = ""
                    firstEntryTemp = ""
                    localError = "PINs did not match. Please try again."
                    shakeCount++
                    stage = PinStage.ENTER_NEW
                }
            }
            PinStage.VERIFY -> {
                onVerifyPin(enteredDigits) { outcome ->
                    when (outcome) {
                        PinVerifyOutcome.Success -> {
                            isLocked = false
                            enteredDigits = ""
                            if (mode == PinMode.VERIFY_FOR_PAYMENT) {
                                onPaymentAuthorized()
                            } else {
                                onUnlockAuthorized()
                            }
                        }
                        is PinVerifyOutcome.WrongPin -> {
                            enteredDigits = ""
                            shakeCount++
                        }
                        is PinVerifyOutcome.LockedOut -> {
                            isLocked = true
                            enteredDigits = ""
                            shakeCount++
                        }
                        PinVerifyOutcome.NotConfigured -> {
                            stage = PinStage.ENTER_NEW
                        }
                    }
                }
            }
        }
    }

    val title = when (stage) {
        PinStage.VERIFY_CURRENT -> "Enter Current PIN"
        PinStage.ENTER_NEW -> if (mode == PinMode.CHANGE_PIN) "Create New PIN" else "Create Payment PIN"
        PinStage.CONFIRM_NEW -> "Confirm Your PIN"
        PinStage.VERIFY -> if (mode == PinMode.VERIFY_FOR_PAYMENT) "Authorize Payment" else "Unlock FamApp"
    }

    val subtitle = when (stage) {
        PinStage.VERIFY_CURRENT -> "Verify your existing $configuredPinLength-digit PIN to set a new one."
        PinStage.ENTER_NEW -> "Choose a 4 or 6 digit PIN. Stored only as a salted encrypted hash."
        PinStage.CONFIRM_NEW -> "Re-enter your $selectedLength-digit PIN to confirm."
        PinStage.VERIFY -> if (mode == PinMode.VERIFY_FOR_PAYMENT) {
            "Enter your $configuredPinLength-digit Payment PIN to record this test transfer."
        } else {
            "Enter your $configuredPinLength-digit PIN to access your wallet."
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (allowBack) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pin_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            tint = PureWhite
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                TestModePill("ENCRYPTED PIN")
                Spacer(Modifier.size(48.dp))
            }

            // Center title, optional payment card, length toggle, and masked dots
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(SoftEmberTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = EmberOrange,
                        modifier = Modifier.size(30.dp)
                    )
                }

                AnimatedContent(targetState = title, label = "pin_title") { t ->
                    Text(
                        text = t,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                // Pending payment summary when authorizing a transfer
                if (mode == PinMode.VERIFY_FOR_PAYMENT && pendingPayment != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = GraphiteCard,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    pendingPayment.receiverName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite
                                )
                                Text(
                                    "${pendingPayment.receiverHandle} • Test payment",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverSecondary
                                )
                            }
                            Text(
                                Formatters.formatInr(pendingPayment.amountPaise),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmberOrange
                            )
                        }
                    }
                }

                // 4-digit vs 6-digit toggle when creating/changing
                if (stage == PinStage.ENTER_NEW) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(4, 6).forEach { len ->
                            FilterChip(
                                selected = selectedLength == len,
                                onClick = {
                                    selectedLength = len
                                    enteredDigits = ""
                                    localError = null
                                },
                                label = { Text("$len-digit PIN") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = GraphiteCard,
                                    labelColor = SilverSecondary,
                                    selectedContainerColor = SoftEmberTint,
                                    selectedLabelColor = EmberOrange
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedLength == len,
                                    borderColor = CardBorder,
                                    selectedBorderColor = EmberOrange
                                ),
                                modifier = Modifier.testTag("pin_length_${len}_chip")
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                PinDotsIndicator(
                    pinLength = activeTargetLength,
                    enteredCount = enteredDigits.length,
                    isError = errorText != null,
                    shakeTrigger = shakeCount
                )

                Box(modifier = Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = EmberOrange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (errorText != null) {
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = StatusError,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (mode == PinMode.VERIFY_FOR_PAYMENT || mode == PinMode.VERIFY_FOR_UNLOCK) {
                    TextButton(
                        onClick = onSwitchToChangePin,
                        modifier = Modifier.testTag("pin_change_option_button")
                    ) {
                        Text("Change PIN", color = EmberOrange)
                    }
                }
            }

            // Custom numeric keypad + optional optical in-display fingerprint sensor
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SecurePinKeypad(
                    onDigitPress = { digit ->
                        if (enteredDigits.length < activeTargetLength && !isProcessing) {
                            localError = null
                            onClearFeedback()
                            enteredDigits += digit
                            if (enteredDigits.length == activeTargetLength) {
                                submitCurrent()
                            }
                        }
                    },
                    onBackspace = {
                        if (enteredDigits.isNotEmpty() && !isProcessing) {
                            enteredDigits = enteredDigits.dropLast(1)
                        }
                    },
                    onSubmit = { submitCurrent() },
                    submitEnabled = enteredDigits.length == activeTargetLength,
                    hapticsEnabled = hapticsEnabled,
                    enabled = !isProcessing && !isLocked
                )

                if (showInDisplaySensor) {
                    InDisplayFingerprintPad(
                        onTapSensor = triggerBiometric,
                        size = 64.dp,
                        scanning = biometricScanning,
                        verified = biometricVerified,
                        label = if (biometricVerified) "Verified" else if (biometricScanning) "Scanning..." else "Touch in-display sensor",
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                    )
                } else {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
