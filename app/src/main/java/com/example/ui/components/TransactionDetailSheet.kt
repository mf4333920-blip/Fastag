package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessTint
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningTint
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transaction: TransactionEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val credit = transaction.isCredit()
    val testUtr = Formatters.deriveSimulatedTestUtr(transaction.referenceId, transaction.timestampMs)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaction Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close details",
                        tint = SilverSecondary
                    )
                }
            }

            // Prominent simulated test notice (never misleading real receipt)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StatusWarningTint,
                border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = StatusWarning,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Simulated test transaction — not a real bank or UPI payment receipt.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = StatusWarning
                    )
                }
            }

            // Amount summary card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(if (credit) StatusSuccessTint else EmberOrange.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = transaction.categoryIcon(),
                            contentDescription = null,
                            tint = if (credit) StatusSuccess else EmberOrange,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Text(
                        text = "${if (credit) "+" else "-"}${Formatters.formatInr(transaction.amountPaise)}",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (credit) StatusSuccess else PureWhite
                    )
                    TestModePill(label = "SIMULATED • ${transaction.status}")
                }
            }

            // Metadata table
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    DetailLine("Reference ID", transaction.referenceId, mono = true)
                    HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    DetailLine("Test UTR (Simulated)", testUtr, mono = true)
                    HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    DetailLine("Counterparty", transaction.counterpartyName)
                    HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    DetailLine("Handle", transaction.counterpartyHandle, mono = true)
                    HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    DetailLine("Category", transaction.categoryLabel())
                    HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    DetailLine("Format", formatSourceLabel(transaction.sourceFormat))
                    HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                    DetailLine("Date & Time", Formatters.formatFullDateTime(transaction.timestampMs))
                    if (transaction.note.isNotBlank()) {
                        HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 8.dp))
                        DetailLine("Note", transaction.note)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val summary = buildString {
                            appendLine("FamApp — Simulated Test Transaction Summary")
                            appendLine("Note: This is a simulated test record. No real funds were transferred.")
                            appendLine("Title: ${transaction.title}")
                            appendLine("Amount: ${Formatters.formatInr(transaction.amountPaise)}")
                            appendLine("Handle: ${transaction.counterpartyHandle}")
                            appendLine("Reference: ${transaction.referenceId}")
                            appendLine("Test UTR (Simulated): $testUtr")
                            appendLine("Time: ${Formatters.formatFullDateTime(transaction.timestampMs)}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share test summary"))
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = EmberOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Share Summary", color = PureWhite)
                }

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier
                        .weight(0.7f)
                        .height(52.dp)
                ) {
                    Text("Done", color = PureWhite)
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SilverSecondary
        )
        Text(
            text = value,
            style = if (mono) {
                MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            },
            color = PureWhite
        )
    }
}

private fun formatSourceLabel(format: String): String = when (format) {
    "UPI_SIM" -> "UPI Format (Simulated)"
    "BANK_SIM" -> "Funding Source (Simulated)"
    "BILL_SIM" -> "Bill Payment (Simulated)"
    "KEEPER_SIM" -> "Keeper Savings Jar (Simulated)"
    else -> "FamApp Handle (Simulated)"
}
