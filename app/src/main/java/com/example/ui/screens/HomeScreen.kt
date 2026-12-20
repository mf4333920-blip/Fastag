package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.SimulatedBanner
import com.example.ui.components.SponsorsCarouselSection
import com.example.ui.components.TapToScanStampCard
import com.example.ui.components.bounceClickable
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusError
import com.example.util.Formatters
import com.example.viewmodel.WalletUiState

@Composable
fun HomeScreen(
    uiState: WalletUiState,
    onProfileClick: () -> Unit,
    onPaySearchClick: () -> Unit,
    onSendIconClick: () -> Unit = onPaySearchClick,
    onScanQrClick: () -> Unit,
    onYourQrClick: () -> Unit,
    onCheckBalanceClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onBillsClick: () -> Unit,
    onStudioClick: () -> Unit,
    onGiftCardClick: () -> Unit,
    onOpenKeeperClick: () -> Unit = {},
    onCopyHandleClick: () -> Unit = {},
    onEditNameClick: () -> Unit = {},
    onOpenRewardsClick: () -> Unit = onGiftCardClick,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val shortName = profile.fullName.substringBefore(" ").ifBlank { "Faizan" }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Cohesive obsidian dot-grid + subtle radial ember-orange glow backdrop
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(392.dp)
                .align(Alignment.TopCenter)
        ) {
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to EmberOrange.copy(alpha = 0.22f),
                        0.46f to Color(0xFF211106),
                        0.82f to Color(0xFF0C0A09),
                        1.0f to ObsidianBg
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.52f),
                    radius = size.width * 0.78f
                )
            )
            val step = 22.dp.toPx()
            val dotRadius = 1.15.dp.toPx()
            var y = 16.dp.toPx()
            while (y < size.height - 20.dp.toPx()) {
                val verticalFade = (1f - (y / size.height)).coerceIn(0f, 1f)
                var x = 14.dp.toPx()
                while (x < size.width - 10.dp.toPx()) {
                    drawCircle(
                        color = Color(0xFFFFFFFF).copy(alpha = 0.055f * verticalFade),
                        radius = dotRadius,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(396.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x66080808),
                            0.25f to Color.Transparent,
                            0.74f to Color(0x33080808),
                            1.0f to ObsidianBg
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Avatar | "Pay any number" Search Pill | Send Square Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.famapp_avatar_1797749224552),
                    contentDescription = stringResource(R.string.cd_profile_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, EmberOrange, CircleShape)
                        .clickable(onClick = onProfileClick)
                        .testTag("home_avatar_button")
                )

                Surface(
                    shape = CircleShape,
                    color = Color(0xEE18181A),
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(listOf(Color(0xFF3A3A3E), Color(0xFF202024)))
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .bounceClickable(onClick = onPaySearchClick)
                        .testTag("home_pay_search_bar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search contacts",
                            tint = SilverSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Pay any number",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SilverSecondary
                        )
                    }
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xEE18181A),
                        border = BorderStroke(
                            1.dp,
                            Brush.verticalGradient(listOf(Color(0xFF3A3A3E), Color(0xFF202024)))
                        ),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .bounceClickable(scaleDown = 0.92f, onClick = onSendIconClick)
                            .testTag("home_send_icon_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send money",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    // Unread/activity count badge matching reference
                    if (uiState.contacts.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .clip(CircleShape)
                                .background(EmberOrange)
                                .border(1.dp, ObsidianBg, CircleShape)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${uiState.transactions.size.coerceAtLeast(uiState.contacts.size)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = ObsidianBg
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Themed Obsidian & Ember-Orange "SCAN & PAY" Interactive Hero + Editable Name Badge
            val scanTransition = rememberInfiniteTransition(label = "home_qr_laser")
            val laserFraction by scanTransition.animateFloat(
                initialValue = 0.14f,
                targetValue = 0.86f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2200, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "laser_y"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(238.dp)
            ) {
                // Dark-glass Scan & Pay centerpiece card with ember viewfinder brackets & animated laser
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFF141210),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.verticalGradient(
                            listOf(
                                EmberOrange.copy(alpha = 0.65f),
                                Color(0xFF2E221A),
                                EmberOrange.copy(alpha = 0.35f)
                            )
                        )
                    ),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = 248.dp, height = 204.dp)
                        .bounceClickable(scaleDown = 0.96f, onClick = onScanQrClick)
                        .testTag("home_corkboard_scan_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to EmberOrange.copy(alpha = 0.18f),
                                        0.68f to Color(0xFF161311),
                                        1.0f to Color(0xFF0E0D0C)
                                    )
                                )
                            )
                    ) {
                        // Corner viewfinder brackets + soft scanning laser line
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pad = 16.dp.toPx()
                            val arm = 24.dp.toPx()
                            val stroke = 3.2.dp.toPx()
                            val bracketColor = EmberOrange

                            // Top-left
                            drawLine(bracketColor, Offset(pad, pad), Offset(pad + arm, pad), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + arm), strokeWidth = stroke, cap = StrokeCap.Round)
                            // Top-right
                            drawLine(bracketColor, Offset(size.width - pad - arm, pad), Offset(size.width - pad, pad), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + arm), strokeWidth = stroke, cap = StrokeCap.Round)
                            // Bottom-left
                            drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + arm, size.height - pad), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(bracketColor, Offset(pad, size.height - pad - arm), Offset(pad, size.height - pad), strokeWidth = stroke, cap = StrokeCap.Round)
                            // Bottom-right
                            drawLine(bracketColor, Offset(size.width - pad - arm, size.height - pad), Offset(size.width - pad, size.height - pad), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(bracketColor, Offset(size.width - pad, size.height - pad - arm), Offset(size.width - pad, size.height - pad), strokeWidth = stroke, cap = StrokeCap.Round)

                            // Animated ember laser line across scanner frame
                            val lineY = size.height * laserFraction
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        EmberOrange.copy(alpha = 0.55f),
                                        Color(0xFFFFB26B),
                                        EmberOrange.copy(alpha = 0.55f),
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(pad + 6.dp.toPx(), lineY),
                                end = Offset(size.width - pad - 6.dp.toPx(), lineY),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(EmberOrange.copy(alpha = 0.16f))
                                    .border(1.dp, EmberOrange.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCodeScanner,
                                    contentDescription = "Scan any QR code",
                                    tint = EmberOrange,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "SCAN &",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 23.sp,
                                        letterSpacing = 0.9.sp
                                    ),
                                    color = PureWhite
                                )
                                Text(
                                    text = "PAY",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 23.sp,
                                        letterSpacing = 1.1.sp
                                    ),
                                    color = EmberOrange
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1F1B18),
                                border = BorderStroke(0.8.dp, EmberOrange.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "Tap to open camera",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.3.sp
                                    ),
                                    color = SilverSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Cohesive Charcoal + Ember editable ID badge ("HELLO my ID is" -> tap to edit name!)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1C1815),
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.2.dp, EmberOrange),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 6.dp)
                        .rotate(4f)
                        .clip(RoundedCornerShape(12.dp))
                        .bounceClickable(scaleDown = 0.93f, onClick = onEditNameClick)
                        .testTag("home_name_tag_sticker")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .background(EmberOrange)
                                .padding(horizontal = 10.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = "HELLO my ID is",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = ObsidianBg
                            )
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = shortName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit your name",
                                tint = EmberOrange,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = profile.walletHandle.take(14),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = SilverSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                // Cohesive ember instant badge on bottom-left
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1A1410),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.65f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, bottom = 10.dp)
                        .rotate(-4f)
                        .bounceClickable(scaleDown = 0.94f, onClick = onScanQrClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = EmberOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "INSTANT QR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.4.sp
                            ),
                            color = PureWhite
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Action row: Your QR | Check Balance | History
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquircleTagButton(
                    icon = Icons.Rounded.QrCode2,
                    tagLabel = "Your QR",
                    onClick = onYourQrClick,
                    testTag = "home_your_qr_button"
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xEE151517),
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(listOf(Color(0xFF3A3A3E), Color(0xFF1F1F22)))
                    ),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .bounceClickable(onClick = onCheckBalanceClick)
                        .testTag("home_check_balance_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Check Balance",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }

                SquircleTagButton(
                    icon = Icons.Rounded.History,
                    tagLabel = "History",
                    onClick = onHistoryClick,
                    testTag = "home_history_button"
                )
            }

            Spacer(Modifier.height(28.dp))

            // Quick Services row: Recharge | Fam Studio | Gift Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ServicePillWithBadge(
                    badge = "Get 1x coins",
                    label = "Recharge",
                    icon = Icons.Rounded.Bolt,
                    onClick = onBillsClick,
                    testTag = "home_recharge_pill",
                    modifier = Modifier.weight(1.1f)
                )

                Box(
                    modifier = Modifier
                        .height(80.dp)
                        .clickable(onClick = onStudioClick)
                        .testTag("home_studio_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1A1A1C),
                        border = BorderStroke(1.dp, Color(0xFF2B2B2E)),
                        modifier = Modifier.size(58.dp).align(Alignment.TopCenter)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Fam Studio",
                                tint = EmberOrange,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF242426),
                        border = BorderStroke(0.6.dp, CardBorder),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Text(
                            text = "Fam Studio",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                ServicePillWithBadge(
                    badge = "Get 2x Coins",
                    label = "Play Code",
                    icon = Icons.Rounded.CardGiftcard,
                    onClick = onGiftCardClick,
                    testTag = "home_giftcard_pill",
                    modifier = Modifier.weight(1.1f)
                )
            }

            Spacer(Modifier.height(26.dp))

            // Recommended horizontal quick strip matching video home feed
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Recommended",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RecommendedIconTile("Invite", Icons.Rounded.PersonAdd, Color(0xFFFF8A00), onGiftCardClick)
                    RecommendedIconTile("Games", Icons.Rounded.SportsEsports, Color(0xFF22C55E), onGiftCardClick)
                    RecommendedIconTile("Savings", Icons.Rounded.Savings, Color(0xFFE5B84B), onOpenKeeperClick)
                    RecommendedIconTile("Perks", Icons.Rounded.Star, EmberOrange, onGiftCardClick)
                }
            }

            Spacer(Modifier.height(18.dp))

            // Photorealistic Briefcase Cashback Banner + Tilted Amber Ticker Ribbon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .bounceClickable(scaleDown = 0.97f, onClick = onOpenRewardsClick)
                    .testTag("home_cashback_banner")
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, Color(0xFF473718)),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cashback_briefcase_1797768419148),
                            contentDescription = "Cashback briefcase banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color(0xF00B0B0D),
                                            0.52f to Color(0xB80E0D0B),
                                            1.0f to Color(0x18000000)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(0.60f)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Earn with",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = PureWhite
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(EmberOrange)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "FamCoins",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = ObsidianBg
                                    )
                                }
                            }
                            Text(
                                text = "5% test coins",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color(0xFFE5FF4D)
                            )
                            Text(
                                text = "on simulated shopping spends",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.86f)
                            )
                        }
                    }
                }

                // Tilted ribbon banner matching Screenshot_20261220-173350_851c8af8.png
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .rotate(-1.8f)
                        .background(Color(0xFFD6E62E))
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Top 1% club  •  FamApp Test Wallet  •  Win 5% coins  •  Top 1% club",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp
                        ),
                        color = ObsidianBg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // 2x2 Discovery Grid matching scrollable feed in video
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscoveryGridTile(
                        title = "Game Shop",
                        subtitle = "Top-up vouchers",
                        icon = Icons.Rounded.SportsEsports,
                        accent = EmberOrange,
                        onClick = onGiftCardClick,
                        modifier = Modifier.weight(1f)
                    )
                    DiscoveryGridTile(
                        title = "Savings Store",
                        subtitle = "Coins & offers",
                        icon = Icons.Rounded.Savings,
                        accent = Color(0xFF22C55E),
                        onClick = onOpenKeeperClick,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscoveryGridTile(
                        title = "Vouchers",
                        subtitle = "Instant test perks",
                        icon = Icons.Rounded.LocalOffer,
                        accent = Color(0xFFF5B942),
                        onClick = onGiftCardClick,
                        modifier = Modifier.weight(1f)
                    )
                    DiscoveryGridTile(
                        title = "Bills & Pack",
                        subtitle = "Quick test recharge",
                        icon = Icons.Rounded.Bolt,
                        accent = Color(0xFFFF8A00),
                        onClick = onBillsClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // FamApp Upgrades section: Keeper & Gold Test Saver cards
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "FamApp upgrades",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF141416),
                        border = BorderStroke(1.dp, Color(0xFF2C2C30)),
                        modifier = Modifier
                            .weight(1f)
                            .height(148.dp)
                            .bounceClickable(scaleDown = 0.96f, onClick = onOpenKeeperClick)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Earn rewards on\nKeeper",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Image(
                                painter = painterResource(id = R.drawable.img_keeper_jar_1797750582745),
                                contentDescription = "Keeper jar",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(68.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF141416),
                        border = BorderStroke(1.dp, Color(0xFF2C2C30)),
                        modifier = Modifier
                            .weight(1f)
                            .height(148.dp)
                            .bounceClickable(scaleDown = 0.96f, onClick = onGiftCardClick)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Explore test\nFamCoins",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFFFE590), Color(0xFFD99517), Color(0xFF8C5305))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            SponsorsCarouselSection(
                onSponsorClick = { onOpenRewardsClick() },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            // YOUR HANDLE copy card matching video bottom of Home feed
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF131315),
                border = BorderStroke(1.dp, Color(0xFF29292D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClickable(scaleDown = 0.97f, onClick = onCopyHandleClick)
                    .testTag("home_your_handle_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "YOUR TEST HANDLE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = SilverSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1C1C1F),
                        border = BorderStroke(1.dp, Color(0xFF333338))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = profile.walletHandle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PureWhite
                            )
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy handle", tint = EmberOrange, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        text = if (uiState.preferences.hideBalance) "Balance masked • Tap Check Balance"
                        else "Test Balance: ${Formatters.formatInr(profile.balancePaise)} • ${if (uiState.preferences.biometricEnabled) "Fingerprint Lock Active" else "Fingerprint Off"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverSecondary
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun RecommendedIconTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.width(74.dp).bounceClickable(scaleDown = 0.92f, onClick = onClick)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF17171A),
            border = BorderStroke(1.dp, Color(0xFF2D2D32)),
            shadowElevation = 6.dp,
            modifier = Modifier.size(58.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(26.dp))
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = PureWhite,
            maxLines = 1
        )
    }
}

@Composable
private fun DiscoveryGridTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF141416),
        border = BorderStroke(1.dp, Color(0xFF2B2B30)),
        shadowElevation = 6.dp,
        modifier = modifier
            .height(92.dp)
            .bounceClickable(scaleDown = 0.95f, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverSecondary,
                    maxLines = 1
                )
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = SilverSecondary, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SquircleTagButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tagLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .width(68.dp)
            .height(74.dp)
            .bounceClickable(scaleDown = 0.92f, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xEE151517),
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(listOf(Color(0xFF3A3A3E), Color(0xFF1F1F22)))
            ),
            shadowElevation = 8.dp,
            modifier = Modifier.size(62.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = tagLabel, tint = PureWhite, modifier = Modifier.size(24.dp))
            }
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xFF262629),
            border = BorderStroke(0.6.dp, Color(0xFF3D3D42)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-2).dp)
        ) {
            Text(
                text = tagLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = PureWhite,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun ServicePillWithBadge(
    badge: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(72.dp)
            .bounceClickable(scaleDown = 0.94f, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xEE151517),
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(listOf(Color(0xFF38383C), Color(0xFF1F1F22)))
            ),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(icon, contentDescription = null, tint = EmberOrange, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = PureWhite,
                    maxLines = 1
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = Color(0xFF232326),
            border = BorderStroke(0.6.dp, Color(0xFF3D3D42)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 9.dp)
        ) {
            Text(
                text = "✦ $badge",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.SemiBold),
                color = Color(0xFFFFCF86),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Exact Check Balance bottom sheet from Screenshot_20261219-212947_055bf99e.png
 * with inline Amount field, orange ADD button, and dark EDIT button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckBalanceSheet(
    balancePaise: Long,
    onDismiss: () -> Unit,
    onAddAmount: (Long) -> Unit,
    onEditBalance: (Long) -> Unit,
    onLinkSourceClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF141414),
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Check Balance",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite
            )

            // Wallet balance row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = EmberOrange,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wallet balance",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite
                    )
                    Text(
                        text = "+ Add Money",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = EmberOrange
                    )
                }

                Text(
                    text = Formatters.formatInr(balancePaise),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite,
                    modifier = Modifier.testTag("sheet_wallet_balance_value")
                )
            }

            // Inline Amount + ADD + EDIT bar matching reference screenshot
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1F1F21),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it.filter { c -> c.isDigit() || c == '.' }
                            error = null
                        },
                        placeholder = { Text("Amount", color = SilverSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = famTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("check_balance_amount_input")
                    )

                    Button(
                        onClick = {
                            val paise = Formatters.parseRupeesToPaise(amountText)
                            if (paise == null) {
                                error = "Enter a valid amount."
                            } else {
                                onAddAmount(paise)
                                amountText = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                        modifier = Modifier.height(48.dp).testTag("check_balance_add_button")
                    ) {
                        Text("ADD", fontWeight = FontWeight.Bold, color = PureWhite)
                    }

                    Button(
                        onClick = {
                            val paise = Formatters.parseRupeesToPaise(amountText)
                            if (paise == null) {
                                error = "Enter a valid amount."
                            } else {
                                onEditBalance(paise)
                                amountText = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedCard),
                        modifier = Modifier.height(48.dp).testTag("check_balance_edit_button")
                    ) {
                        Text("EDIT", fontWeight = FontWeight.Bold, color = PureWhite)
                    }
                }
            }

            if (error != null) {
                Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
            }

            SimulatedBanner("Simulated wallet balance only. No real bank account or UPI service is connected.")

            // Bank accounts section (clearly simulated placeholder prompt)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Funding sources",
                    style = MaterialTheme.typography.titleMedium,
                    color = SilverSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onLinkSourceClick)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PureWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = EmberOrange,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Test funding profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "External banking is disabled in prototype",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverSecondary
                        )
                    }
                    Text(
                        text = "Info",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmberOrange
                    )
                }
            }
        }
    }
}
