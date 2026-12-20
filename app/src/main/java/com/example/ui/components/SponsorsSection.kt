package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StatusSuccess

data class PartnerSponsor(
    val id: String,
    val name: String,
    val tag: String,
    val icon: ImageVector,
    val accent: Color
)

private val FamSponsors = listOf(
    PartnerSponsor("nova", "NOVA AUDIO", "2x test coins", Icons.Rounded.Headphones, EmberOrange),
    PartnerSponsor("volt", "VOLT GEAR", "5% perk drop", Icons.Rounded.Bolt, AmberGlow),
    PartnerSponsor("apex", "APEX PLAY", "Game bonus", Icons.Rounded.SportsEsports, StatusSuccess),
    PartnerSponsor("urban", "URBAN FIT", "20% test off", Icons.Rounded.Checkroom, Color(0xFFF59E0B)),
    PartnerSponsor("roast", "ROAST LAB", "Cafe rewards", Icons.Rounded.Coffee, EmberOrange),
    PartnerSponsor("metro", "METRO GO", "Quick pass", Icons.Rounded.Train, AmberGlow)
)

@Composable
fun SponsorsCarouselSection(
    onSponsorClick: (PartnerSponsor) -> Unit = {},
    title: String = "Official Partners",
    subtitle: String = "SPONSORED • TEST",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PureWhite
                )
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Partner badge",
                    tint = AmberGlow,
                    modifier = Modifier.size(16.dp)
                )
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFF1A1714),
                border = BorderStroke(0.8.dp, EmberOrange.copy(alpha = 0.45f))
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = AmberGlow,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) {
            items(FamSponsors, key = { it.id }) { sponsor ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF141416),
                    border = BorderStroke(1.dp, Color(0xFF28282D)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .width(146.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .bounceClickable(scaleDown = 0.95f) { onSponsorClick(sponsor) }
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF1C1916), Color(0xFF121214))
                                )
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(sponsor.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = sponsor.icon,
                                    contentDescription = sponsor.name,
                                    tint = sponsor.accent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = "AD",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = SilverSecondary
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = sponsor.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = sponsor.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = sponsor.accent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompactSponsorsStrip(
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF131315),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sponsored partners (simulated)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SilverSecondary
                )
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmberOrange, modifier = Modifier.size(13.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FamSponsors.take(3).forEach { sponsor ->
                    Surface(
                        shape = CircleShape,
                        color = ObsidianBg,
                        border = BorderStroke(0.8.dp, Color(0xFF2E2A26)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(sponsor.icon, null, tint = sponsor.accent, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = sponsor.name.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = PureWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
