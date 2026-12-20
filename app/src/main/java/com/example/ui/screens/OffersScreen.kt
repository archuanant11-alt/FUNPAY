package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DemoOfferEntity
import com.example.ui.components.AmbientPurpleCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.SimulationChip
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.PureWhite
import com.example.util.AppStrings
import com.example.util.CurrencyFormat

@Composable
fun OffersScreen(
    offers: List<DemoOfferEntity>,
    strings: AppStrings,
    onClaimOffer: (DemoOfferEntity) -> Unit
) {
    val featuredArcade = offers.firstOrNull { it.bannerKey == "arcade" }
    val featuredCinema = offers.firstOrNull { it.bannerKey == "cinema" }
    val remaining = offers.filter { it.bannerKey != "arcade" && it.bannerKey != "cinema" }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientPurpleCanvas()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("offers_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.offersTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SimulationChip(label = "FICTIONAL ONLY", tint = CrownGold, bgColor = DemoAmberBg)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Entertainment demo coupons only — zero real financial value or subscriptions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            featuredArcade?.let { offer ->
                item(key = "hero_${offer.id}") {
                    HeroOfferCard(
                        offer = offer,
                        imageRes = R.drawable.img_offer_arcade_1797737671187,
                        onClaim = { onClaimOffer(offer) }
                    )
                }
            }

            featuredCinema?.let { offer ->
                item(key = "hero_${offer.id}") {
                    HeroOfferCard(
                        offer = offer,
                        imageRes = R.drawable.img_offer_cinema_1797737669986,
                        onClaim = { onClaimOffer(offer) }
                    )
                }
            }

            item {
                Text(
                    text = "More FunPay Demo Coupons",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(remaining, key = { it.id }) { offer ->
                OfferCouponCard(
                    offer = offer,
                    onClaim = { onClaimOffer(offer) }
                )
            }
        }
    }
}

@Composable
private fun HeroOfferCard(
    offer: DemoOfferEntity,
    imageRes: Int,
    onClaim: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offer_card_${offer.code}"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, if (offer.isClaimed) CreditMint.copy(alpha = 0.6f) else NeonViolet.copy(alpha = 0.65f)),
        shadowElevation = 10.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = offer.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xFF0A0614).copy(alpha = 0.9f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SimulationChip(label = offer.category.uppercase(), tint = CrownGold, bgColor = DemoAmberBg)
                    Text(
                        text = "+${CurrencyFormat.formatCredits(offer.bonusCreditsCents)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CreditMint
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(offer.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                Text(offer.subtitle, style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.8f), maxLines = 2)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CrownGold.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = offer.code,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = CrownGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Button(
                        onClick = onClaim,
                        enabled = !offer.isClaimed,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("claim_offer_${offer.code}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricPurple,
                            disabledContainerColor = CreditMint.copy(alpha = 0.25f)
                        )
                    ) {
                        if (offer.isClaimed) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CreditMint, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Claimed", color = CreditMint)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Claim Demo")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferCouponCard(
    offer: DemoOfferEntity,
    onClaim: () -> Unit
) {
    val icon = when (offer.bannerKey) {
        "music" -> Icons.Rounded.MusicNote
        "cafe" -> Icons.Rounded.LocalCafe
        "crown" -> Icons.Rounded.CardGiftcard
        "squad" -> Icons.Rounded.ConfirmationNumber
        else -> Icons.Rounded.SportsEsports
    }

    GlassCard(
        borderColor = if (offer.isClaimed) CreditMint.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offer_card_${offer.code}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(ElectricPurple, DeepPurple))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = offer.category, tint = CrownGold, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(offer.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(offer.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = offer.code,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = CrownGold
                    )
                    Text(
                        text = "+${CurrencyFormat.formatCredits(offer.bonusCreditsCents)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                        color = CreditMint
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onClaim,
                enabled = !offer.isClaimed,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricPurple,
                    disabledContainerColor = CreditMint.copy(alpha = 0.2f)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("claim_offer_${offer.code}")
            ) {
                Text(if (offer.isClaimed) "Done" else "Claim", maxLines = 1)
            }
        }
    }
}
