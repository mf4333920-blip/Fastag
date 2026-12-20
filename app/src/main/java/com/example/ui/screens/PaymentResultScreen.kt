package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.ui.components.CompactSponsorsStrip
import com.example.ui.components.bounceClickable
import com.example.ui.components.isCredit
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
import com.example.util.Formatters
import com.example.util.SoundHelper

private val EmeraldHeroDeep = Color(0xFF042211)
private val EmeraldBubbleFill = Color(0xDD082213)
private val EmeraldActionFill = Color(0x550C381D)
private val EmeraldActionBorder = Color(0x664ADE80)
private val EmeraldCheckTint = Color(0xFF4ADE80)

private enum class ReceiptPreviewStatus(val label: String, val pillText: String, val description: String, val accent: Color, val heroDeep: Color, val bubbleFill: Color) {
    PROCESSING(
        label = "Processing",
        pillText = "PROCESSING • TEST",
        description = "Pending confirmation state",
        accent = Color(0xFFFFA940),
        heroDeep = Color(0xFF281703),
        bubbleFill = Color(0xDD261604)
    ),
    FAILED(
        label = "Failed",
        pillText = "FAILED • TEST",
        description = "Declined / error state",
        accent = Color(0xFFEF4444),
        heroDeep = Color(0xFF2B0808),
        bubbleFill = Color(0xDD280A0A)
    ),
    SUCCESS(
        label = "Success",
        pillText = "TEST TRANSACTION",
        description = "Completed payment state",
        accent = EmeraldCheckTint,
        heroDeep = EmeraldHeroDeep,
        bubbleFill = EmeraldBubbleFill
    ),
    CREDITED(
        label = "Credited",
        pillText = "CREDITED • TEST",
        description = "Incoming wallet credit state",
        accent = Color(0xFF34D399),
        heroDeep = Color(0xFF03291B),
        bubbleFill = Color(0xDD062419)
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PaymentResultScreen(
    transaction: TransactionEntity,
    availableBalancePaise: Long,
    onDismiss: () -> Unit,
    onPayAgain: () -> Unit,
    onExploreRewards: () -> Unit,
    onExploreTips: () -> Unit,
    onViewReceiptDetails: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val credit = transaction.isCredit()
    var previewStatus by remember(transaction.id) {
        mutableStateOf(if (credit) ReceiptPreviewStatus.CREDITED else ReceiptPreviewStatus.SUCCESS)
    }
    var showStatusPicker by remember { mutableStateOf(false) }
    val activeAccent = previewStatus.accent
    val activeHeroDeep = previewStatus.heroDeep
    val activeBubbleFill = previewStatus.bubbleFill
    val showAsCredit = previewStatus == ReceiptPreviewStatus.CREDITED
    val testUtr = remember(transaction.referenceId, transaction.timestampMs) {
        Formatters.deriveSimulatedTestUtr(transaction.referenceId, transaction.timestampMs)
    }
    var utrCopied by remember(transaction.id) { mutableStateOf(false) }
    val redeemCode = remember(transaction.id, transaction.note, transaction.sourceFormat) {
        Formatters.extractRedeemCode(transaction.note)
            ?: if (transaction.sourceFormat == "PLAY_CODE_SIM") {
                "TEST-${transaction.referenceId.takeLast(4).padStart(4, '0')}-FAM1-TEST"
            } else null
    }
    var codeCopied by remember(transaction.id) { mutableStateOf(false) }

    var revealBalance by remember { mutableStateOf(false) }
    var animateIn by remember(transaction.id) { mutableStateOf(false) }

    LaunchedEffect(transaction.id) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        animateIn = true
    }

    val badgeScale by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0.45f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "result_badge_scale"
    )
    val bubbleScale by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0.86f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "result_bubble_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0f,
        animationSpec = tween(durationMillis = 420, delayMillis = 120, easing = FastOutSlowInEasing),
        label = "result_content_alpha"
    )
    val contentSlideY by animateFloatAsState(
        targetValue = if (animateIn) 0f else 36f,
        animationSpec = tween(durationMillis = 460, delayMillis = 100, easing = FastOutSlowInEasing),
        label = "result_content_slide"
    )
    val animatedPaise by animateFloatAsState(
        targetValue = if (animateIn) transaction.amountPaise.toFloat() else 0f,
        animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing),
        label = "result_amount_countup"
    )

    val haloTransition = rememberInfiniteTransition(label = "result_halo")
    val pulseRadius by haloTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_radius"
    )
    val pulseAlpha by haloTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val shareSummary: () -> Unit = {
        val kind = if (credit) "Simulated test funds added" else "Simulated test transfer"
        val shareText = buildString {
            appendLine("FamApp Test Wallet Summary")
            appendLine("$kind: ${Formatters.formatInr(transaction.amountPaise)}")
            appendLine("Counterparty: ${transaction.counterpartyName} (${transaction.counterpartyHandle})")
            appendLine("Reference: ${transaction.referenceId}")
            appendLine("Test UTR (Simulated): $testUtr")
            appendLine("Time: ${Formatters.formatFullDateTime(transaction.timestampMs)}")
            append("Note: Local test record only. No real bank or UPI transfer occurred.")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Test Summary"))
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(scrollState)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // 1. Dynamic Status Hero Header (Success / Credited / Processing / Failed)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(activeHeroDeep)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_postpay_bg_1797767464869),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (previewStatus == ReceiptPreviewStatus.SUCCESS || previewStatus == ReceiptPreviewStatus.CREDITED) 1f else 0.25f,
                modifier = Modifier.matchParentSize()
            )
            // Soft top vignette + state-tinted fade into obsidian bottom edge
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to activeHeroDeep.copy(alpha = 0.65f),
                                0.45f to activeHeroDeep.copy(alpha = 0.32f),
                                0.88f to activeHeroDeep.copy(alpha = 0.82f),
                                1.0f to ObsidianBg
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top action bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("result_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to wallet",
                            tint = PureWhite
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0x66000000),
                        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(activeAccent)
                            )
                            Text(
                                text = previewStatus.pillText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp
                                ),
                                color = PureWhite
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { SoundHelper.playFaahPaySound(context) },
                            modifier = Modifier.testTag("result_replay_sound_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "Replay payment sound",
                                tint = PureWhite
                            )
                        }
                        IconButton(
                            onClick = onViewReceiptDetails,
                            modifier = Modifier.testTag("result_details_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = "View full receipt details",
                                tint = PureWhite
                            )
                        }
                        IconButton(
                            onClick = shareSummary,
                            modifier = Modifier.testTag("result_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share test summary",
                                tint = PureWhite
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Animated status halo with expanding ripple ring
                Box(
                    modifier = Modifier.size(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer {
                                scaleX = pulseRadius
                                scaleY = pulseRadius
                                alpha = pulseAlpha
                            }
                            .clip(CircleShape)
                            .border(2.dp, activeAccent, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = badgeScale
                                scaleY = badgeScale
                            }
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(activeAccent.copy(alpha = 0.16f))
                            .border(1.5.dp, activeAccent.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        when (previewStatus) {
                            ReceiptPreviewStatus.PROCESSING -> CircularProgressIndicator(
                                color = activeAccent,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(30.dp)
                            )
                            ReceiptPreviewStatus.FAILED -> Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Failed status preview",
                                tint = activeAccent,
                                modifier = Modifier.size(36.dp)
                            )
                            ReceiptPreviewStatus.CREDITED -> Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "Credited status preview",
                                tint = activeAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            ReceiptPreviewStatus.SUCCESS -> Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Test transfer recorded",
                                tint = activeAccent,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Recipient / source title
                Text(
                    text = when (previewStatus) {
                        ReceiptPreviewStatus.PROCESSING -> "Processing ${transaction.counterpartyName}..."
                        ReceiptPreviewStatus.FAILED -> "Failed to pay ${transaction.counterpartyName}"
                        ReceiptPreviewStatus.CREDITED -> "Credited to FamApp Wallet"
                        ReceiptPreviewStatus.SUCCESS -> if (credit) "Added to FamApp Wallet" else "Recorded to ${transaction.counterpartyName}"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = transaction.counterpartyHandle,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = PureWhite.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(22.dp))

                // Centered translucent amount speech bubble matching reference screenshot
                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = bubbleScale
                        scaleY = bubbleScale
                    }
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .background(activeBubbleFill)
                                .border(1.dp, activeAccent.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                                .padding(horizontal = 32.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${if (showAsCredit) "+ " else ""}₹ ${Formatters.formatRupeesPlain(animatedPaise.toLong())}",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 40.sp,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = if (previewStatus == ReceiptPreviewStatus.FAILED) Color(0xFFFCA5A5) else PureWhite
                            )
                        }
                        // Crisp speech-bubble pointer notch on bottom right
                        Canvas(
                            modifier = Modifier
                                .padding(end = 26.dp)
                                .size(width = 18.dp, height = 9.dp)
                        ) {
                            val notch = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width * 0.78f, size.height)
                                close()
                            }
                            drawPath(path = notch, color = activeBubbleFill)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "${transaction.referenceId} • ${Formatters.formatRelativeDate(transaction.timestampMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = PureWhite.copy(alpha = 0.68f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))

                // Copyable Simulated Test UTR tracking pill
                Surface(
                    shape = CircleShape,
                    color = Color(0xBB071B0E),
                    border = BorderStroke(1.dp, EmeraldActionBorder.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .bounceClickable(scaleDown = 0.95f) {
                            clipboard.setText(AnnotatedString(testUtr))
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            utrCopied = true
                        }
                        .testTag("result_utr_copy_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "UTR (Test)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ),
                            color = EmeraldCheckTint
                        )
                        Text(
                            text = testUtr,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = PureWhite
                        )
                        Icon(
                            imageVector = if (utrCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Test UTR",
                            tint = if (utrCopied) EmeraldCheckTint else PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Random simulated redeem code card when purchasing a game/play recharge code
                if (redeemCode != null) {
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xEE14110B),
                        border = BorderStroke(1.2.dp, AmberGlow.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("result_redeem_code_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = AmberGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "SIMULATED TEST REDEEM CODE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = AmberGlow
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0A0907),
                                border = BorderStroke(1.dp, Color(0xFF3A2D1A)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = redeemCode,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp
                                        ),
                                        color = PureWhite,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = if (codeCopied) EmeraldCheckTint.copy(alpha = 0.2f) else EmberOrange,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .bounceClickable(scaleDown = 0.92f) {
                                                clipboard.setText(AnnotatedString(redeemCode))
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                codeCopied = true
                                            }
                                            .testTag("result_copy_redeem_code_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (codeCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                                contentDescription = "Copy redeem code",
                                                tint = if (codeCopied) EmeraldCheckTint else PureWhite,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (codeCopied) "Copied" else "Copy",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (codeCopied) EmeraldCheckTint else PureWhite
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "For UI testing only • Not redeemable on Google Play",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Two side-by-side translucent action buttons ("Pay again" | "Check Balance")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeroActionPill(
                        icon = if (credit) Icons.Rounded.Check else Icons.Rounded.Refresh,
                        label = if (credit) "Done" else "Pay again",
                        onClick = if (credit) onDismiss else onPayAgain,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(if (credit) "result_done_button" else "result_pay_again_button")
                    )
                    HeroActionPill(
                        icon = if (revealBalance) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        label = if (revealBalance) {
                            Formatters.formatInr(availableBalancePaise, showDecimals = false)
                        } else {
                            "Check Balance"
                        },
                        animateLabel = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            revealBalance = !revealBalance
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("result_check_balance_button")
                    )
                }

                Spacer(Modifier.height(22.dp))

                // Subtle bottom drag-handle bar matching the reference screen
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.28f))
                )
            }
        }

        // 2. Scrollable Dark Feed Below Hero (strictly Black + Ember/Amber theme)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = contentAlpha
                    translationY = contentSlideY
                }
                .background(ObsidianBg)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cashback / FamCoins Keychain Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.35f)),
                color = Color(0xFF140D07),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .bounceClickable(onClick = onExploreRewards)
                    .testTag("result_rewards_banner")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_coins_charm_1797767464439),
                        contentDescription = "FamCoins cashback charm",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Scrim on right side for razor-sharp text legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0x11080808),
                                        0.38f to Color(0x990D0906),
                                        0.68f to Color(0xDD120B06),
                                        1.0f to Color(0xEE120B06)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxWidth(0.62f)
                            .padding(end = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AmberGlow)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "FamCoins bonus",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = ObsidianBg
                                )
                            }
                            Text(
                                text = "up to 5%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PureWhite
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "on eligible merchant spends",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = PureWhite.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = AmberGlow,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Orange Editorial Money Tips Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .bounceClickable(onClick = onExploreTips)
                    .testTag("result_tips_banner")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF7D2E00),
                                    Color(0xFFD95800),
                                    Color(0xFF4A1B00)
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    // Decorative layered insight tiles on the right
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1F130B),
                            border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .size(width = 76.dp, height = 86.dp)
                                .graphicsLayer {
                                    rotationZ = -9f
                                    translationX = (-34).dp.toPx()
                                    translationY = 12.dp.toPx()
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = AmberGlow,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "+5%",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = PureWhite
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            modifier = Modifier
                                .size(width = 78.dp, height = 90.dp)
                                .graphicsLayer {
                                    rotationZ = 8f
                                    translationX = 4.dp.toPx()
                                    translationY = (-6).dp.toPx()
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoGraph,
                                    contentDescription = null,
                                    tint = EmberOrange,
                                    modifier = Modifier.size(24.dp)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Track",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = ObsidianBg
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = EmberOrange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Left editorial copy + crisp white CTA pill
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.64f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Money with",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PureWhite
                            )
                            Box(
                                modifier = Modifier
                                    .rotate(-2f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AmberGlow)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "smarts",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = ObsidianBg
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Track budgets & build better habits",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.88f),
                            maxLines = 2
                        )
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = CircleShape,
                            color = PureWhite
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Check it out",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = ObsidianBg
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2-Column Lifestyle Deal Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LifestyleDealCard(
                    imageRes = R.drawable.img_deal_earbuds_1797767464320,
                    badgeText = "AUDIO",
                    title = "Explore earbuds",
                    subtitle = "Test perk • 2x coins",
                    onClick = onExploreRewards,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_deal_earbuds_card")
                )
                LifestyleDealCard(
                    imageRes = R.drawable.img_deal_streetwear_1797767465782,
                    badgeText = "STYLE",
                    title = "Flat 20% test perk",
                    subtitle = "On orders of ₹999+",
                    onClick = onExploreRewards,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_deal_style_card")
                )
            }

            CompactSponsorsStrip()

            Spacer(Modifier.height(4.dp))

            // Primary exit button — tap to exit, HOLD to switch receipt preview status
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmberOrange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .combinedClickable(
                            onClick = onDismiss,
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showStatusPicker = true
                            }
                        )
                        .testTag("result_back_to_wallet_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Back to Wallet",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }
                Text(
                    text = "Hold button to preview Processing, Failed, Success, or Credited",
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverSecondary.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showStatusPicker) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showStatusPicker = false },
            sheetState = sheetState,
            containerColor = CharcoalSurface,
            contentColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Preview Status State",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )
                Text(
                    text = "Choose how this test receipt screen should appear.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverSecondary
                )
                Spacer(Modifier.height(4.dp))
                ReceiptPreviewStatus.entries.forEach { statusOption ->
                    val selected = statusOption == previewStatus
                    val icon = when (statusOption) {
                        ReceiptPreviewStatus.PROCESSING -> Icons.Rounded.HourglassTop
                        ReceiptPreviewStatus.FAILED -> Icons.Rounded.ErrorOutline
                        ReceiptPreviewStatus.SUCCESS -> Icons.Rounded.CheckCircle
                        ReceiptPreviewStatus.CREDITED -> Icons.Rounded.ArrowDownward
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) statusOption.accent.copy(alpha = 0.16f) else GraphiteCard,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) statusOption.accent else CardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .bounceClickable(scaleDown = 0.96f) {
                                previewStatus = statusOption
                                showStatusPicker = false
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            .testTag("status_option_${statusOption.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(statusOption.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = statusOption.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = statusOption.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Text(
                                    text = statusOption.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = statusOption.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    animateLabel: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = EmeraldActionFill,
        border = BorderStroke(1.dp, EmeraldActionBorder.copy(alpha = 0.55f)),
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .bounceClickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = PureWhite,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            if (animateLabel) {
                AnimatedContent(
                    targetState = label,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "hero_action_label"
                ) { target ->
                    Text(
                        text = target,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (target.startsWith("₹")) SpaceGroteskFamily else MaterialTheme.typography.labelLarge.fontFamily
                        ),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LifestyleDealCard(
    imageRes: Int,
    badgeText: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CardBorder),
        color = Color(0xFF181818),
        modifier = modifier
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(22.dp))
            .bounceClickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = "$badgeText $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Top badge pill
            Surface(
                shape = CircleShape,
                color = PureWhite,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = ObsidianBg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Bottom frosted caption strip
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xD81C1C1E), Color(0xEE111112))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
