package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.local.TxType
import com.example.ui.components.bounceClickable
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.viewmodel.PendingPayment
import kotlin.math.roundToLong

@Composable
fun RechargeCodeScreen(
    availableBalancePaise: Long,
    pastCodeTransactions: List<TransactionEntity>,
    onBack: () -> Unit,
    onCodeCopied: (String) -> Unit,
    onProceedToPin: (PendingPayment) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var amountText by remember { mutableStateOf("200") }
    var showMyCodesSheet by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val rawRupees = amountText.toLongOrNull() ?: 0L
    val clampedRupees = rawRupees.coerceIn(0L, 5000L)
    val discountRupees = if (clampedRupees >= 10L) ((clampedRupees * 0.04).roundToLong()).coerceAtLeast(1L) else 0L
    val payableRupees = (clampedRupees - discountRupees).coerceAtLeast(0L)
    val payablePaise = payableRupees * 100L

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Subtle warm charcoal-slate radial header atmosphere (no blue/purple)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1F1B17), Color(0xFF11100E), ObsidianBg)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Top bar: Back | My Codes pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("recharge_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1D1C1A),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .bounceClickable(scaleDown = 0.94f) { showMyCodesSheet = true }
                        .testTag("recharge_my_codes_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(EmberOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = ObsidianBg, modifier = Modifier.size(13.dp))
                        }
                        Text(
                            text = "My Codes",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Play recharge\ncode",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 40.sp
                    ),
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(14.dp))

                // Chips: Flat 4% off | Win 1x
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF0E2916),
                        border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.LocalOffer, null, tint = StatusSuccess, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Flat 4% off",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = StatusSuccess
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF281A06),
                        border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = AmberGlow, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Win 1x",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AmberGlow
                            )
                        }
                    }
                }

                Spacer(Modifier.height(26.dp))

                // Notched Metallic Voucher Amount Input Card matching Screenshot_20261220-173404_75e93efe.png
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF0E0E10),
                    border = BorderStroke(1.dp, Color(0xFF332E28)),
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF382C21), Color(0xFF211C18))
                                    )
                                )
                                .padding(horizontal = 22.dp, vertical = 22.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "₹",
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontFamily = SpaceGroteskFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = PureWhite
                                        )
                                        BasicTextField(
                                            value = amountText,
                                            onValueChange = { incoming ->
                                                val digits = incoming.filter { it.isDigit() }.take(4)
                                                amountText = digits
                                                error = null
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            cursorBrush = SolidColor(EmberOrange),
                                            textStyle = TextStyle(
                                                fontFamily = SpaceGroteskFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 34.sp,
                                                color = PureWhite
                                            ),
                                            modifier = Modifier
                                                .width(140.dp)
                                                .testTag("recharge_amount_input")
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Min ₹10 - Max ₹5000",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverSecondary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(EmberOrange),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.CardGiftcard, null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = "Play Code",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PureWhite
                                    )
                                }
                            }
                        }

                        // Trapezoid notch transition into dark payable strip
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(Color(0xFF0E0E10))
                        ) {
                            val notchPath = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width * 0.88f, 0f)
                                lineTo(size.width * 0.82f, size.height)
                                lineTo(size.width * 0.18f, size.height)
                                lineTo(size.width * 0.12f, 0f)
                                close()
                            }
                            drawPath(notchPath, color = Color(0xFF211C18))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "You will pay  ",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                            Text(
                                text = "₹$payableRupees",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = StatusSuccess,
                                modifier = Modifier.testTag("recharge_payable_value")
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Quick add pills: + ₹100 | + ₹200 | + ₹500
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(100L, 200L, 500L).forEach { add ->
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF131316),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .bounceClickable(scaleDown = 0.94f) {
                                    val next = ((amountText.toLongOrNull() ?: 0L) + add).coerceAtMost(5000L)
                                    amountText = next.toString()
                                    error = null
                                }
                                .testTag("recharge_add_$add")
                        ) {
                            Text(
                                text = "+ ₹$add",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }

                Spacer(Modifier.height(26.dp))

                // Game Bundle Promo Banner with original Flame Warrior key art
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF181512),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PureWhite,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.CardGiftcard, null, tint = EmberOrange, modifier = Modifier.size(20.dp))
                                }
                            }
                            Text(
                                text = "Unlock the Flame Warrior pack and switch up your style!",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 19.sp
                                ),
                                color = Color(0xFFE7EC89)
                            )
                            Text(
                                text = "Simulated test voucher • Not a real Play code",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = SilverSecondary
                            )
                        }

                        Image(
                            painter = painterResource(id = R.drawable.img_recharge_game_banner_1797768420044),
                            contentDescription = "Flame warrior bundle art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                        )
                    }
                }

                Spacer(Modifier.height(120.dp))
            }
        }

        // Bottom Sticky Savings Strip + Amber CTA Button matching screenshot
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(ObsidianBg)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0A3214), Color(0xFF14532D), Color(0xFF0A3214))
                        )
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = PureWhite, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Your savings ₹$discountRupees",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Icon(Icons.Rounded.AutoAwesome, null, tint = PureWhite, modifier = Modifier.size(14.dp))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        when {
                            rawRupees < 10L || rawRupees > 5000L -> {
                                error = "Enter an amount between ₹10 and ₹5,000."
                            }
                            payablePaise > availableBalancePaise -> {
                                error = "Insufficient balance (${Formatters.formatInr(availableBalancePaise)} available)."
                            }
                            else -> {
                                onProceedToPin(
                                    PendingPayment(
                                        receiverName = "Play Recharge Code (Test)",
                                        receiverHandle = "playcodes.test@fam",
                                        amountPaise = payablePaise,
                                        txType = TxType.QR_PAY,
                                        note = "Simulated ₹$rawRupees code • 4% test discount",
                                        sourceFormat = "PLAY_CODE_SIM"
                                    )
                                )
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGlow),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recharge_buy_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Buy at",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg
                        )
                        if (rawRupees >= 10L) {
                            Text(
                                text = "₹$rawRupees",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = ObsidianBg.copy(alpha = 0.6f)
                            )
                        }
                        Text(
                            text = "₹$payableRupees",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = ObsidianBg
                        )
                    }
                }
            }
        }
    }

    if (showMyCodesSheet) {
        MyTestCodesSheet(
            codes = pastCodeTransactions,
            onDismiss = { showMyCodesSheet = false },
            onCopyCode = onCodeCopied
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyTestCodesSheet(
    codes: List<TransactionEntity>,
    onDismiss: () -> Unit,
    onCopyCode: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Test Codes", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SilverSecondary)
                }
            }

            Text(
                text = "Simulated local voucher history only. These are not valid Google Play redemption codes.",
                style = MaterialTheme.typography.bodySmall,
                color = AmberGlow
            )

            if (codes.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No test recharge codes purchased yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                codes.take(8).forEach { tx ->
                    val syntheticCode = Formatters.extractRedeemCode(tx.note)
                        ?: "TEST-${tx.referenceId.takeLast(4).padStart(4, '0')}-FAM1-TEST"
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GraphiteCard,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = syntheticCode,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AmberGlow
                                )
                                Text(
                                    text = "${Formatters.formatInr(tx.amountPaise, showDecimals = false)} • ${Formatters.formatRelativeDate(tx.timestampMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverSecondary
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(syntheticCode))
                                    onCopyCode(syntheticCode)
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy test code", tint = EmberOrange)
                            }
                        }
                    }
                }
            }
        }
    }
}
