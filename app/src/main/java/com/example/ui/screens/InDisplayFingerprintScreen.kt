package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.security.BiometricAvailability
import com.example.security.BiometricHelper
import com.example.security.BiometricHelper.findFragmentActivity
import com.example.ui.components.InDisplayFingerprintPad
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
import com.example.util.Formatters
import com.example.viewmodel.PendingPayment
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun InDisplayFingerprintScreen(
    isPaymentMode: Boolean,
    pendingPayment: PendingPayment?,
    hapticsEnabled: Boolean,
    isProcessing: Boolean,
    onAuthorized: () -> Unit,
    onBack: () -> Unit
) {
    if (isPaymentMode) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val availability = remember(context) { BiometricHelper.checkAvailability(context) }
    var scanning by remember { mutableStateOf(false) }
    var verified by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }

    val triggerRealPrompt: () -> Unit = {
        statusText = null
        when (val status = BiometricHelper.checkAvailability(context)) {
            BiometricAvailability.Ready -> {
                val activity = context.findFragmentActivity()
                if (activity == null) {
                    statusText = "Unable to open device biometric prompt."
                } else {
                    scanning = true
                    BiometricHelper.launchPrompt(
                        activity = activity,
                        title = if (isPaymentMode) "Confirm with Fingerprint" else "Unlock FamApp",
                        subtitle = if (isPaymentMode && pendingPayment != null) {
                            "Approve ${Formatters.formatInr(pendingPayment.amountPaise)} to ${pendingPayment.receiverName}"
                        } else {
                            "Place your finger on the in-display sensor"
                        },
                        negativeButtonText = "Cancel",
                        onSuccess = {
                            scanning = false
                            verified = true
                            statusText = "Fingerprint verified"
                            scope.launch {
                                delay(280)
                                onAuthorized()
                            }
                        },
                        onError = { err ->
                            scanning = false
                            statusText = err
                        }
                    )
                }
            }
            is BiometricAvailability.Unavailable -> {
                scanning = false
                statusText = status.reason
            }
        }
    }

    LaunchedEffect(Unit) {
        if (availability is BiometricAvailability.Ready) {
            delay(250)
            triggerRealPrompt()
        } else if (availability is BiometricAvailability.Unavailable) {
            statusText = availability.reason
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Subtle ember-orange radial optical aura near the under-display thumb zone
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF0A0908),
                            0.62f to Color(0xFF080808),
                            0.84f to Color(0xFF1A0E04),
                            1.0f to Color(0xFF0A0704)
                        )
                    )
                )
        )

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
                if (isPaymentMode) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("fp_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            tint = PureWhite
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                TestModePill("FINGERPRINT LOCK")
                Spacer(Modifier.size(48.dp))
            }

            // Center title + optional payment card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SoftEmberTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (verified) Icons.Rounded.Shield else Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = if (verified) StatusSuccess else EmberOrange,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = if (isPaymentMode) "Confirm Payment" else "Unlock FamApp",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isPaymentMode) {
                        "Place your finger on the glowing in-display sensor to record this test payment."
                    } else {
                        "Place your finger on the glowing in-display sensor to open your wallet."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                if (isPaymentMode && pendingPayment != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GraphiteCard,
                        border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = pendingPayment.receiverName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Text(
                                    text = "${pendingPayment.receiverHandle} • Test transfer",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverSecondary
                                )
                            }
                            Text(
                                text = Formatters.formatInr(pendingPayment.amountPaise),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmberOrange
                            )
                        }
                    }
                }
            }

            // Bottom Optical In-Display Thumb Sensor Zone
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 26.dp)
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = EmberOrange,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(30.dp)
                    )
                }

                if (statusText != null) {
                    Text(
                        text = statusText!!,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = if (verified) StatusSuccess else AmberGlow,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                InDisplayFingerprintPad(
                    onTapSensor = {
                        if (!isProcessing && !verified) triggerRealPrompt()
                    },
                    size = 96.dp,
                    scanning = scanning,
                    verified = verified,
                    label = when {
                        verified -> "Verified"
                        scanning -> "Scanning fingerprint..."
                        availability is BiometricAvailability.Ready -> "Touch optical sensor"
                        else -> "Sensor unavailable on device"
                    },
                    hapticsEnabled = hapticsEnabled
                )

                // Honest test-wallet continuation ONLY when device has no enrolled biometric hardware/finger
                if (availability is BiometricAvailability.Unavailable && !verified) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            verified = true
                            onAuthorized()
                        },
                        enabled = !isProcessing,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("fp_continue_no_sensor_button")
                    ) {
                        Text(
                            text = if (isPaymentMode) "Confirm Test Payment" else "Continue to Wallet",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp
                            ),
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}
