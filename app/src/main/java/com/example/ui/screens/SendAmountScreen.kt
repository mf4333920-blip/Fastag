package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ContactEntity
import com.example.data.local.TxType
import com.example.ui.components.TestModePill
import com.example.ui.components.bounceClickable
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.viewmodel.PendingPayment

/**
 * Full-screen FamPay-style payment composer with integrated 3x4 numeric keypad,
 * clear SIMULATED TEST disclosure, and PIN authorization handoff.
 */
@Composable
fun SendAmountScreen(
    receiver: ContactEntity,
    availableBalancePaise: Long,
    onBack: () -> Unit,
    onProceedToPin: (PendingPayment) -> Unit,
    initialAmountPaise: Long? = null,
    initialNote: String = "",
    sourceFormat: String = "FAMAPP"
) {
    BackHandler(onBack = onBack)
    val haptic = LocalHapticFeedback.current

    var amountInput by remember(receiver, initialAmountPaise) {
        mutableStateOf(
            initialAmountPaise?.takeIf { it >= 100L }?.let { Formatters.formatRupeesPlain(it) } ?: "0"
        )
    }
    var noteText by remember(receiver, initialNote) { mutableStateOf(initialNote) }
    var showNoteField by remember(receiver, initialNote) { mutableStateOf(initialNote.isNotBlank()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val parsedPaise = Formatters.parseRupeesToPaise(amountInput)
    val canPay = parsedPaise != null && parsedPaise in 100L..availableBalancePaise

    fun appendDigit(digit: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMessage = null
        if (digit == ".") {
            if (!amountInput.contains(".")) {
                amountInput += "."
            }
            return
        }
        val next = if (amountInput == "0") digit else amountInput + digit
        // Restrict to 2 decimals and sensible max length
        val dotIndex = next.indexOf(".")
        if (dotIndex != -1 && next.length - dotIndex - 1 > 2) return
        if (next.replace(".", "").length > 7) return
        amountInput = next
    }

    fun backspace() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMessage = null
        amountInput = if (amountInput.length <= 1) "0" else amountInput.dropLast(1)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Subtle top warm glow behind receiver header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x28FF6B00), Color(0x0D1A1208), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Back + Test disclosure pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("send_amount_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                TestModePill("TEST TRANSFER")
                Spacer(Modifier.size(48.dp))
            }

            // Receiver avatar + Name + Handle + Amount Display
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF2E2E33), Color(0xFF1A1A1D)))
                        )
                        .border(1.5.dp, EmberOrange.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Formatters.initialsFor(receiver.name),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = receiver.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite
                    )
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = StatusSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "${receiver.handle} • Simulated transfer",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = SilverSecondary
                )

                Spacer(Modifier.height(6.dp))

                // Centered Hero Amount Pill matching video 0:42-0:44
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF1A1A1D),
                    border = BorderStroke(
                        1.dp,
                        if (errorMessage != null) StatusError else Color(0xFF333338)
                    ),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = "₹ $amountInput",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp
                        ),
                        color = if (amountInput == "0") SilverSecondary else PureWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 14.dp)
                    )
                }

                // Inline Add a note toggle
                if (!showNoteField) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF161618),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.bounceClickable(scaleDown = 0.94f) { showNoteField = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, null, tint = EmberOrange, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (noteText.isBlank()) "Add a note" else noteText,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (noteText.isBlank()) SilverSecondary else PureWhite
                            )
                        }
                    }
                } else {
                    AnimatedVisibility(visible = true) {
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { if (it.length <= 40) noteText = it },
                            placeholder = { Text("Add a short note", color = SilverSecondary) },
                            singleLine = true,
                            colors = famTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .testTag("send_amount_note_input")
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusError
                    )
                }
            }

            // Bottom wallet bar + Pay CTA + 3x4 numeric keypad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF141416),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, null, tint = EmberOrange, modifier = Modifier.size(18.dp))
                            Text(
                                text = "FamApp Test Wallet",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                        }
                        Text(
                            text = "Balance: ${Formatters.formatInr(availableBalancePaise)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = SilverSecondary
                        )
                    }
                }

                Button(
                    onClick = {
                        when {
                            parsedPaise == null || parsedPaise < 100L -> {
                                errorMessage = "Enter at least ₹1 to proceed."
                            }
                            parsedPaise > availableBalancePaise -> {
                                errorMessage = "Amount exceeds available test balance."
                            }
                            else -> onProceedToPin(
                                PendingPayment(
                                    receiverName = receiver.name,
                                    receiverHandle = receiver.handle,
                                    amountPaise = parsedPaise,
                                    txType = if (receiver.isMerchant || sourceFormat == "UPI_SIM") TxType.QR_PAY else TxType.SENT,
                                    note = noteText.trim(),
                                    sourceFormat = sourceFormat
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canPay) PureWhite else Color(0xFF2B2B30),
                        contentColor = if (canPay) ObsidianBg else SilverSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("send_amount_pay_button")
                ) {
                    Text(
                        text = if (parsedPaise != null && parsedPaise >= 100L) {
                            "Pay ${Formatters.formatInr(parsedPaise, showDecimals = false)} (Test)"
                        } else {
                            "Enter Amount"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // Clean 3x4 numeric keypad matching video 0:44
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf(".", "0", "DEL")
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { key ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF141416),
                                    border = BorderStroke(1.dp, Color(0xFF222226)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .bounceClickable(scaleDown = 0.94f) {
                                            if (key == "DEL") backspace() else appendDigit(key)
                                        }
                                        .testTag("keypad_${if (key == "DEL") "del" else key}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                contentDescription = "Backspace",
                                                tint = PureWhite,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = SpaceGroteskFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = PureWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
