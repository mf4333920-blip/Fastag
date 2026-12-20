package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.ContactEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TxType
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SoftEmberTint
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessTint
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningTint
import com.example.util.Formatters
import com.example.util.QrCodeUtils
import com.example.viewmodel.PendingPayment

@Composable
fun famTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EmberOrange,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedLabelColor = EmberOrange,
    unfocusedLabelColor = SilverSecondary,
    cursorColor = EmberOrange,
    focusedContainerColor = GraphiteCard,
    unfocusedContainerColor = GraphiteCard,
    errorBorderColor = StatusError
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMoneySheet(
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onConfirmAdd: (amountPaise: Long, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("1000") }
    var noteText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val presets = listOf("500", "1000", "2500", "5000")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SheetHeader("Add Test Funds", onDismiss)

            SimulatedBanner("Adds simulated funds to your local test wallet only. No real bank account is charged.")

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                label = { Text("Amount (₹)") },
                prefix = { Text("₹ ", color = EmberOrange, fontWeight = FontWeight.Bold) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                isError = error != null,
                modifier = Modifier.fillMaxWidth().testTag("add_money_amount_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { amt ->
                    FilterChip(
                        selected = amountText == amt,
                        onClick = { amountText = amt; error = null },
                        label = { Text("+₹$amt") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = GraphiteCard,
                            labelColor = SilverSecondary,
                            selectedContainerColor = SoftEmberTint,
                            selectedLabelColor = EmberOrange
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = amountText == amt,
                            borderColor = CardBorder,
                            selectedBorderColor = EmberOrange
                        )
                    )
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Text(error!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val paise = Formatters.parseRupeesToPaise(amountText)
                    if (paise == null) {
                        error = "Enter an amount between ₹1 and ₹1,00,000."
                    } else {
                        onConfirmAdd(paise, noteText)
                    }
                },
                enabled = !isProcessing,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("confirm_add_money_button")
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Add Simulated Funds", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMoneySheet(
    contacts: List<ContactEntity>,
    availableBalancePaise: Long,
    initialReceiver: ContactEntity? = null,
    onDismiss: () -> Unit,
    onProceed: (PendingPayment) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialReceiver?.name ?: "") }
    var handle by remember { mutableStateOf(initialReceiver?.handle ?: "") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeader("Send Money", onDismiss)

            SimulatedBanner("Simulated transfer only. Verify with your Payment PIN before completing.")

            if (contacts.isNotEmpty()) {
                Text(
                    "Quick Contacts",
                    style = MaterialTheme.typography.labelMedium,
                    color = SilverSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    contacts.forEach { contact ->
                        val selected = handle.equals(contact.handle, ignoreCase = true)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    name = contact.name
                                    handle = contact.handle
                                    error = null
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) EmberOrange else ElevatedCard),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contact.initials,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = contact.name.substringBefore(" "),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) EmberOrange else SilverSecondary
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Recipient Name") },
                singleLine = true,
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("send_name_input")
            )

            OutlinedTextField(
                value = handle,
                onValueChange = { handle = it; error = null },
                label = { Text("Wallet Handle (e.g. rohan@fam)") },
                singleLine = true,
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("send_handle_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                label = { Text("Amount • Available ${Formatters.formatInr(availableBalancePaise)}") },
                prefix = { Text("₹ ", color = EmberOrange, fontWeight = FontWeight.Bold) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("send_amount_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Text(error!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val paise = Formatters.parseRupeesToPaise(amountText)
                    when {
                        name.trim().length < 2 -> error = "Enter recipient name."
                        !handle.trim().contains("@") -> error = "Enter a valid wallet handle."
                        paise == null -> error = "Enter a valid amount."
                        paise > availableBalancePaise -> error = "Amount exceeds available balance."
                        else -> onProceed(
                            PendingPayment(
                                receiverName = name.trim(),
                                receiverHandle = handle.trim().lowercase(),
                                amountPaise = paise,
                                txType = TxType.SENT,
                                note = note.trim(),
                                sourceFormat = "FAMAPP"
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("send_proceed_button")
            ) {
                Text("Continue to PIN", style = MaterialTheme.typography.labelLarge, color = PureWhite)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyQrSheet(
    fullName: String,
    walletHandle: String,
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val payload = remember(fullName, walletHandle) {
        QrCodeUtils.buildFamAppUri(fullName, walletHandle)
    }
    val qrBitmap = remember(payload) {
        QrCodeUtils.generateQrBitmap(payload, 560)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SheetHeader("My Receive QR", onDismiss)

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    TestModePill("TEST RECEIVE QR")

                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(PureWhite)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Scannable QR code for $walletHandle",
                                modifier = Modifier.size(196.dp)
                            )
                        }
                    }

                    Text(
                        text = walletHandle,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                        color = EmberOrange
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(walletHandle))
                        onCopied()
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, null, tint = EmberOrange, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Copy Handle", color = PureWhite)
                }
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "FamApp test wallet handle: $walletHandle ($payload)")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share wallet QR handle"))
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.Rounded.Share, null, tint = PureWhite, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share", color = PureWhite)
                }
            }
        }
    }
}

private data class BillPreset(
    val title: String,
    val handle: String,
    val amountPaise: Long,
    val icon: ImageVector,
    val note: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickBillsSheet(
    onDismiss: () -> Unit,
    onSelectBill: (PendingPayment) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bills = remember {
        listOf(
            BillPreset("Mobile Recharge", "mobile.bills@fam", 299_00L, Icons.Rounded.PhoneAndroid, "28-day prepaid pack"),
            BillPreset("Electricity Bill", "power.bills@fam", 1_420_00L, Icons.Rounded.Bolt, "Monthly power statement"),
            BillPreset("Fiber Broadband", "fiber.bills@fam", 799_00L, Icons.Rounded.Wifi, "High-speed home plan"),
            BillPreset("Transit Pass", "transit.bills@fam", 500_00L, Icons.Rounded.Train, "Monthly metro reload")
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SheetHeader("Bills & Recharge", onDismiss)
            SimulatedBanner("All bill payments are simulated test transactions with no real utility billing.")

            bills.forEach { bill ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            onSelectBill(
                                PendingPayment(
                                    receiverName = bill.title,
                                    receiverHandle = bill.handle,
                                    amountPaise = bill.amountPaise,
                                    txType = TxType.BILL,
                                    note = bill.note,
                                    sourceFormat = "BILL_SIM"
                                )
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SoftEmberTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(bill.icon, null, tint = EmberOrange, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bill.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                            Text(bill.note, style = MaterialTheme.typography.bodySmall, color = SilverSecondary)
                        }
                        Text(
                            Formatters.formatInr(bill.amountPaise, showDecimals = false),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = EmberOrange
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestTransactionResultSheet(
    transaction: TransactionEntity,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val credit = transaction.isCredit()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(StatusSuccessTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Simulated transaction recorded",
                    tint = StatusSuccess,
                    modifier = Modifier.size(44.dp)
                )
            }

            TestModePill("SIMULATED TEST RECORD")

            Text(
                text = if (credit) "Test Funds Added" else "Test Transfer Recorded",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
                textAlign = TextAlign.Center
            )

            Text(
                text = Formatters.formatInr(transaction.amountPaise),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = EmberOrange
            )

            Text(
                text = "${transaction.title} • ${transaction.referenceId}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = SilverSecondary,
                textAlign = TextAlign.Center
            )

            SimulatedBanner("No real banking or UPI funds were moved. This is strictly a simulated test entry.")

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("result_done_button")
            ) {
                Text("Back to Wallet", style = MaterialTheme.typography.labelLarge, color = PureWhite)
            }
        }
    }
}

@Composable
fun SimulatedBanner(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StatusWarningTint,
        border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Info, null, tint = StatusWarning, modifier = Modifier.size(18.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = StatusWarning
            )
        }
    }
}

@Composable
private fun SheetHeader(title: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
        IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SilverSecondary)
        }
    }
}
