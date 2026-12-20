package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ContactEntity
import com.example.ui.components.bounceClickable
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SoftEmberTint
import com.example.util.Formatters
import com.example.viewmodel.WalletUiState

/**
 * Matches Screenshot_20261219-213230_c899267a.png (Contacts & Conversations)
 * AND Screenshot_20261219-212951_c1201d17.png (Search + Paste top bar)!
 */
@Composable
fun PayContactsScreen(
    uiState: WalletUiState,
    startInSearchMode: Boolean = false,
    onBack: () -> Unit,
    onHistoryClick: () -> Unit,
    onProfileClick: () -> Unit,
    onEditNameClick: () -> Unit = {},
    onSelectContact: (ContactEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    val clipboard = LocalClipboardManager.current
    var searchMode by remember(startInSearchMode) { mutableStateOf(startInSearchMode) }
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0 = All, 1 = People, 2 = Merchants

    val displayName = uiState.profile?.fullName
        ?.substringBefore(" ")
        ?.ifBlank { "Faizan" }
        ?: "Faizan"
    val fullName = uiState.profile?.fullName?.ifBlank { "Faizan" } ?: "Faizan"

    val typedDigits = searchQuery.filter { it.isDigit() }
    val isPhoneLookup = typedDigits.length >= 3 && !searchQuery.contains("@")

    val contacts = uiState.contacts
    val filteredContacts = contacts.filter { c ->
        val matchesType = when (filterMode) {
            1 -> !c.isMerchant
            2 -> c.isMerchant
            else -> true
        }
        val q = searchQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            c.name.lowercase().contains(q) ||
            c.handle.lowercase().contains(q)
        matchesType && matchesQuery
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
        ) {
            AnimatedContent(
                targetState = searchMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "pay_header_mode"
            ) { isSearching ->
                if (isSearching) {
                    // Exact top Search pill matching Screenshot_20261219-212951_c1201d17.png
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1F1E1E),
                        border = BorderStroke(
                            1.dp,
                            Brush.verticalGradient(listOf(Color(0xFF3E3E42), Color(0xFF222226)))
                        ),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = { searchMode = false; searchQuery = "" }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close search", tint = PureWhite)
                            }
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Enter name, number, or @fam", color = SilverSecondary) },
                                singleLine = true,
                                colors = famTextFieldColors().copy(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.weight(1f).testTag("pay_search_input")
                            )
                            Button(
                                onClick = {
                                    val pasted = clipboard.getText()?.text?.trim().orEmpty()
                                    if (pasted.isNotEmpty()) searchQuery = pasted
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBg, contentColor = PureWhite),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(40.dp).testTag("pay_paste_button")
                            ) {
                                Icon(Icons.Rounded.ContentPaste, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Paste", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                } else {
                    // Header matching Screenshot_20261219-213230_c899267a.png
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("pay_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.famapp_avatar_1797749224552),
                                contentDescription = stringResource(R.string.cd_profile_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .border(1.2.dp, EmberOrange, CircleShape)
                                    .clickable(onClick = onProfileClick)
                            )
                            IconButton(onClick = onHistoryClick) {
                                Icon(Icons.Rounded.History, contentDescription = "History", tint = PureWhite)
                            }
                            IconButton(onClick = onProfileClick) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = PureWhite)
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Top horizontal avatar row
                if (!searchMode) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            contacts.take(5).forEach { contact ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(72.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectContact(contact) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(CircleShape)
                                            .background(if (contact.isMerchant) SoftEmberTint else Color(0xFF222225))
                                            .border(1.5.dp, if (contact.isMerchant) EmberOrange else CardBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = contact.initials,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (contact.isMerchant) EmberOrange else PureWhite
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = contact.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Filter pill row matching Screenshot_20261219-213230_c899267a.png
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (filterMode == 0) EmberOrange else Color(0xFF1D1D20),
                                modifier = Modifier
                                    .height(44.dp)
                                    .clip(CircleShape)
                                    .clickable { filterMode = 0 }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(PureWhite)
                                    )
                                    Text(
                                        "All conversations",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (filterMode == 1) EmberOrange else Color(0xFF1D1D20),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { filterMode = 1 }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Groups, contentDescription = "People", tint = PureWhite, modifier = Modifier.size(20.dp))
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (filterMode == 2) EmberOrange else Color(0xFF1D1D20),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { filterMode = 2 }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.ShoppingBag, contentDescription = "Merchants", tint = PureWhite, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                // Instant number lookup card -> resolves any typed phone number to editable name (default: Faizan)
                if (isPhoneLookup) {
                    item(key = "resolved_phone_lookup") {
                        val resolvedContact = ContactEntity(
                            handle = "$typedDigits@fam",
                            name = displayName,
                            subtitle = "+91 $typedDigits • Local test match",
                            initials = Formatters.initialsFor(displayName),
                            isMerchant = false
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF1A140F),
                            border = BorderStroke(1.2.dp, EmberOrange.copy(alpha = 0.65f)),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onSelectContact(resolvedContact) }
                                .testTag("resolved_number_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(listOf(EmberOrange, Color(0xFFFFA53A)))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = Formatters.initialsFor(displayName),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ObsidianBg
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = onEditNameClick)
                                            .padding(vertical = 2.dp, horizontal = 2.dp)
                                            .testTag("resolved_name_edit_trigger")
                                    ) {
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Verified match",
                                            tint = Color(0xFF22C55E),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit name",
                                            tint = EmberOrange,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "+91 $typedDigits • Tap name to edit",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverSecondary
                                    )
                                    Text(
                                        text = "Profile: $fullName • Test handle",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmberOrange.copy(alpha = 0.85f)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = EmberOrange
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Pay",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = "Send to $displayName",
                                            tint = PureWhite,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Conversations / Payee rows
                items(filteredContacts, key = { it.handle }) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectContact(contact) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    if (contact.isMerchant) {
                                        Brush.radialGradient(listOf(Color(0xFF2D1A0B), Color(0xFF1A1512)))
                                    } else {
                                        Brush.radialGradient(listOf(Color(0xFF2E2E33), Color(0xFF1B1B1F)))
                                    }
                                )
                                .border(1.dp, if (contact.isMerchant) EmberOrange.copy(alpha = 0.45f) else Color(0xFF333338), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (contact.isMerchant) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingCart,
                                    contentDescription = contact.name,
                                    tint = EmberOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    text = Formatters.initialsFor(contact.name),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = contact.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send to ${contact.name}",
                            tint = SilverSecondary.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Show matching transaction payees too
                if (searchQuery.trim().contains("@")) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftEmberTint,
                            border = BorderStroke(1.dp, EmberOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    val clean = searchQuery.trim().lowercase()
                                    onSelectContact(
                                        ContactEntity(
                                            handle = clean,
                                            name = clean.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() },
                                            subtitle = "Custom wallet handle",
                                            initials = Formatters.initialsFor(clean.substringBefore("@"))
                                        )
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Pay ${searchQuery.trim()}", color = PureWhite, fontWeight = FontWeight.Bold)
                                Icon(Icons.AutoMirrored.Rounded.Send, null, tint = EmberOrange)
                            }
                        }
                    }
                }
            }
        }

        // Floating frosted-glass centered Search Pill matching Screenshot_20261219-213230_c899267a.png
        if (!searchMode) {
            Surface(
                shape = CircleShape,
                color = Color(0xF0242428),
                shadowElevation = 14.dp,
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(listOf(Color(0xFF4A4A50), Color(0xFF232327)))
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 22.dp)
                    .height(48.dp)
                    .bounceClickable(scaleDown = 0.94f) { searchMode = true }
                    .testTag("pay_floating_search_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                    Text("Search", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                }
            }
        }
    }
}
