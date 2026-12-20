package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.ui.components.PaperclipGraphic
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.bounceClickable
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.viewmodel.WalletUiState

@Composable
fun SpendsScreen(
    uiState: WalletUiState,
    onToggleVisibility: () -> Unit,
    onUpdateWeeklyBudget: (Long) -> Unit,
    onSeeAllHistory: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var cardPage by remember { mutableIntStateOf(0) } // 0 = Top Categories, 1 = Inflow/Outflow summary
    var showBudgetDialog by remember { mutableStateOf(false) }

    val hide = uiState.preferences.hideBalance
    val barColors = listOf(
        Color(0xFF1BB34E), // #1 People — Green
        Color(0xFFFF6B00), // #2 Food — Ember Orange
        Color(0xFFD98A00), // #3 Others — Warm Amber
        Color(0xFFC44D2C)  // #4 Shopping — Deep Coral
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row: "A summary of your spends" + eye button + month pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 18.dp)
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "A summary of your spends",
                    style = MaterialTheme.typography.titleSmall,
                    color = SilverSecondary,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF141416),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = onToggleVisibility, modifier = Modifier.testTag("spends_toggle_visibility")) {
                            Icon(
                                imageVector = if (hide) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle spends visibility",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF141416),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Dec 2026", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                            Icon(Icons.Rounded.CalendarMonth, null, tint = SilverSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Insight Card with sparkle icon and corner rivets
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0E0E10),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Four subtle corner rivets
                    listOf(
                        Alignment.TopStart, Alignment.TopEnd,
                        Alignment.BottomStart, Alignment.BottomEnd
                    ).forEach { align ->
                        Box(
                            modifier = Modifier
                                .align(align)
                                .padding(7.dp)
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF333338))
                        )
                    }

                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AmberGlow,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (hide) "Spending summary masked.\nTap eye icon to reveal test totals."
                            else "Total test spends: ${Formatters.formatInr(uiState.totalSpendsPaise, showDecimals = false)}.\nKeep tabs on your weekly budget.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = PureWhite
                        )
                    }
                }
            }
        }

        // Signature Paperclip-Pinned Stacked Card matching Screenshot_20261219-212932_3387808d.png
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(386.dp)
            ) {
                // Top crisp off-white Total Spends + Weekly Budget card with punch-hole grommet
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFF3F3F3),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .testTag("spends_total_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 46.dp, end = 22.dp, top = 18.dp, bottom = 18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Spends",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF1E1E1E)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (hide) "₹ •••••" else Formatters.formatInr(uiState.totalSpendsPaise),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = SpaceGroteskFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp
                                        ),
                                        color = Color(0xFF111111)
                                    )
                                    Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF666666))
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFDCDCDC))
                                    .clickable { showBudgetDialog = true }
                                    .padding(start = 46.dp, end = 22.dp, top = 14.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Weekly Budget",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF424242)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (hide) "₹ ••• left" else "${Formatters.formatInr(uiState.weeklyBudgetLeftPaise, showDecimals = false)} left",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF191919)
                                    )
                                    Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF666666), modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // Realistic punched hole where the paperclip attaches
                        Box(
                            modifier = Modifier
                                .padding(start = 18.dp, top = 21.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg)
                                .border(1.5.dp, Color(0xFFC8C8C8), CircleShape)
                        )
                    }
                }

                // Tilted Dark Graphite Category / Cash Flow Card below with smooth spring flip
                val tiltAngle by animateFloatAsState(
                    targetValue = if (cardPage == 0) 2.3f else -1.8f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 320f),
                    label = "card_tilt"
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF1A1A1D),
                    border = BorderStroke(1.dp, Color(0xFF323236)),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 112.dp, start = 14.dp, end = 6.dp)
                        .rotate(tiltAngle)
                        .bounceClickable(scaleDown = 0.98f) { cardPage = if (cardPage == 0) 1 else 0 }
                        .testTag("spends_category_tilted_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Punched grommet on lower dark card matching paperclip lower loop
                        Box(
                            modifier = Modifier
                                .padding(start = 16.dp, top = 16.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A0A0C))
                                .border(1.2.dp, Color(0xFF3B3B40), CircleShape)
                        )

                        AnimatedContent(
                            targetState = cardPage,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "spends_card_page"
                        ) { page ->
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (page == 0) "Category" else "Cash Flow",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                                        color = SilverSecondary,
                                        modifier = Modifier.padding(start = 28.dp)
                                    )
                                    Icon(Icons.Rounded.NorthEast, null, tint = SilverSecondary, modifier = Modifier.size(18.dp))
                                }

                                if (page == 0) {
                                    Text(
                                        text = "Your top categories",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = SpaceGroteskFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PureWhite
                                    )
                                    val cats = uiState.topCategories
                                    val widths = listOf(1f, 0.90f, 0.80f, 0.70f)
                                    cats.forEachIndexed { idx, summary ->
                                        Surface(
                                            shape = CircleShape,
                                            color = barColors.getOrElse(idx) { EmberOrange },
                                            border = BorderStroke(0.6.dp, Color(0x33FFFFFF)),
                                            shadowElevation = 4.dp,
                                            modifier = Modifier
                                                .fillMaxWidth(widths.getOrElse(idx) { 0.68f })
                                                .height(38.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "#${idx + 1} ${summary.category}",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = PureWhite
                                                )
                                                Text(
                                                    text = if (hide) summary.emoji else Formatters.formatInr(summary.amountPaise, showDecimals = false),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = PureWhite
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Wallet overview",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = SpaceGroteskFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PureWhite
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    SummaryFlowPill("Test Inflow", "+${Formatters.formatInr(uiState.filteredInflowPaise, showDecimals = false)}", StatusSuccess)
                                    SummaryFlowPill("Test Outflow", "-${Formatters.formatInr(uiState.filteredOutflowPaise, showDecimals = false)}", EmberOrange)
                                    SummaryFlowPill("Keeper Jar", Formatters.formatInr(uiState.profile?.keeperBalancePaise ?: 0L, showDecimals = false), AmberGlow)
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }

                // Brushed Metallic Paperclip pinning both punch-hole grommets
                PaperclipGraphic(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 2.dp, y = 26.dp)
                )
            }

            // Pager indicator "1/2 •"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFD6D6D6),
                    modifier = Modifier.bounceClickable(scaleDown = 0.9f) { cardPage = if (cardPage == 0) 1 else 0 }
                ) {
                    Text(
                        text = "${cardPage + 1}/2",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ObsidianBg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (cardPage == 1) EmberOrange else Color(0xFF424242))
                )
            }
        }

        // History Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.History, null, tint = PureWhite, modifier = Modifier.size(20.dp))
                    Text(
                        text = "History",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                }
                TextButton(onClick = onSeeAllHistory, modifier = Modifier.testTag("spends_see_all")) {
                    Text("See all", color = EmberOrange, fontWeight = FontWeight.Bold)
                    Icon(Icons.Rounded.ChevronRight, null, tint = EmberOrange, modifier = Modifier.size(18.dp))
                }
            }
        }

        items(uiState.transactions.take(6), key = { it.id }) { tx ->
            TransactionRowCard(
                transaction = tx,
                onClick = { onTransactionClick(tx) },
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }
    }

    if (showBudgetDialog) {
        var budgetInput by remember {
            mutableStateOf(((uiState.profile?.weeklyBudgetPaise ?: 5_000_00L) / 100L).toString())
        }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = CharcoalSurface,
            titleContentColor = PureWhite,
            title = { Text("Set Weekly Budget") },
            text = {
                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Weekly Budget (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rupees = budgetInput.toLongOrNull() ?: 5000L
                        onUpdateWeeklyBudget(rupees * 100L)
                        showBudgetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("Cancel", color = SilverSecondary)
                }
            }
        )
    }
}

@Composable
private fun SummaryFlowPill(label: String, value: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF262629),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = SilverSecondary)
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
        }
    }
}
