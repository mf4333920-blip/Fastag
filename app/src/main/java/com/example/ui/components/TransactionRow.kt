package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TxType
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SoftEmberTint
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessTint
import com.example.util.Formatters

fun TransactionEntity.isCredit(): Boolean =
    type == TxType.RECEIVED.name || type == TxType.ADDED.name || type == TxType.KEEPER_WITHDRAW.name

fun TransactionEntity.categoryIcon(): ImageVector = when (type) {
    TxType.ADDED.name -> Icons.Rounded.AddCard
    TxType.RECEIVED.name -> Icons.Rounded.ArrowDownward
    TxType.QR_PAY.name -> Icons.Rounded.QrCode2
    TxType.BILL.name -> Icons.Rounded.Receipt
    TxType.KEEPER_SAVE.name, TxType.KEEPER_WITHDRAW.name -> Icons.Rounded.LocalCafe
    else -> Icons.Rounded.ArrowUpward
}

fun TransactionEntity.categoryLabel(): String = when (type) {
    TxType.ADDED.name -> "Added Funds"
    TxType.RECEIVED.name -> "Received"
    TxType.QR_PAY.name -> "QR Payment"
    TxType.BILL.name -> "Bill Payment"
    TxType.KEEPER_SAVE.name -> "Keeper Save"
    TxType.KEEPER_WITHDRAW.name -> "Keeper Withdraw"
    else -> "Sent"
}

@Composable
fun TransactionRowCard(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val credit = transaction.isCredit()
    val iconTint: Color = if (credit) StatusSuccess else EmberOrange
    val iconBg: Color = if (credit) StatusSuccessTint else SoftEmberTint

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = GraphiteCard,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = transaction.categoryIcon(),
                    contentDescription = transaction.categoryLabel(),
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (transaction.isSimulated) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ElevatedCard)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text("TEST", style = MaterialTheme.typography.labelSmall, color = EmberOrange)
                        }
                    }
                }
                Text(
                    text = Formatters.formatRelativeDate(transaction.timestampMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverSecondary,
                    maxLines = 1
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (credit) "+" else "-"}${Formatters.formatInr(transaction.amountPaise, showDecimals = false)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (credit) StatusSuccess else PureWhite
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = transaction.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverSecondary.copy(alpha = 0.7f)
                )
            }
        }
    }
}
