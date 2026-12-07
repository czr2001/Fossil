package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.Str
import com.example.i18n.label
import com.example.i18n.name
import com.example.model.AUCTION_UNLOCK_LEVEL
import com.example.model.AppLanguage
import com.example.model.CollectedFossil
import com.example.model.FossilCatalog
import com.example.model.MuseumAuctionLot
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.ui.components.FossilIllustration
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FossilTeal
import com.example.ui.theme.JadeEmerald
import com.example.viewmodel.ConsignmentAuction

@Composable
fun AuctionScreen(
    profile: PlayerProfile,
    fossils: List<CollectedFossil>,
    museumLots: List<MuseumAuctionLot>,
    activeConsignment: ConsignmentAuction?,
    lang: AppLanguage,
    isBusy: Boolean,
    onStartConsignment: (CollectedFossil) -> Unit,
    onSettleConsignment: () -> Unit,
    onCancelConsignment: () -> Unit,
    onRefreshLots: () -> Unit,
    onBidLot: (MuseumAuctionLot) -> Unit,
    onBuyoutLot: (MuseumAuctionLot) -> Unit
) {
    if (profile.level < AUCTION_UNLOCK_LEVEL) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = AmberGold, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(14.dp))
            Text(
                text = Str.pick(lang, "古生物博物拍卖行未解锁", "Paleo Auction House Locked"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = Str.pick(
                    lang,
                    "达到 Lv.$AUCTION_UNLOCK_LEVEL 后开放拍卖行，可将收藏化石挂牌竞拍获取高额溢价，或竞买世界各地稀有标本。",
                    "Reach Lv.$AUCTION_UNLOCK_LEVEL to unlock the Auction House. Consign your fossils for bidding wars or bid on rare museum lots."
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { (profile.level.toFloat() / AUCTION_UNLOCK_LEVEL.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = AmberGold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Lv.${profile.level} / Lv.$AUCTION_UNLOCK_LEVEL",
                style = MaterialTheme.typography.labelLarge,
                color = AmberGold
            )
        }
        return
    }

    var subTab by remember { mutableIntStateOf(0) } // 0 = Consign/Sell, 1 = Museum Lots

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = Str.pick(lang, "国际博物化石拍卖行", "International Fossil Auction"),
                style = MaterialTheme.typography.titleLarge
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = AmberGold.copy(alpha = 0.18f)
            ) {
                Text(
                    text = Str.pick(lang, "已拍出 ${profile.totalAuctionsSold} 件", "${profile.totalAuctionsSold} Sold"),
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                icon = { Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("auction_tab_consign")
            ) {
                Text(Str.pick(lang, "藏品竞拍变现", "Consign & Sell"))
            }
            SegmentedButton(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                icon = { Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("auction_tab_lots")
            ) {
                Text(Str.pick(lang, "珍品拍场竞买", "Museum Lots"))
            }
        }

        if (subTab == 0) {
            if (activeConsignment != null) {
                ActiveConsignmentCard(
                    auction = activeConsignment,
                    lang = lang,
                    isBusy = isBusy,
                    onSettle = onSettleConsignment,
                    onCancel = onCancelConsignment
                )
            }

            if (fossils.isEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(Str.pick(lang, "暂无可委托拍卖的藏品", "No Specimens in Vault"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            Str.pick(lang, "先去地图发掘化石并点击「收藏」，即可带来此处吸引各大博物馆竞价！", "Collect fossils from the field first, then consign them here for competitive museum bidding!"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(fossils, key = { it.id }) { fossil ->
                        val sp = FossilCatalog.speciesById[fossil.speciesId] ?: return@items
                        val rarity = Rarity.safeValueOf(fossil.rarity)
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FossilIllustration(
                                    artType = sp.artType,
                                    rarity = rarity,
                                    prepared = fossil.prepared,
                                    modifier = Modifier.size(64.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sp.name(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(sp.latinName, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                                    Text(
                                        text = Str.pick(
                                            lang,
                                            "完整度 ${fossil.completeness}% · 底价 ${fossil.sellValue}G (拍价约1.2–2.0x)",
                                            "${fossil.completeness}% · Base ${fossil.sellValue}G (Est. 1.2–2.0x)"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberGold
                                    )
                                }
                                Button(
                                    onClick = { onStartConsignment(fossil) },
                                    enabled = !isBusy && activeConsignment == null,
                                    modifier = Modifier.testTag("consign_fossil_${fossil.id}")
                                ) {
                                    Text(Str.pick(lang, "上拍", "Auction"))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Str.pick(lang, "当期全球特异埋藏拍品", "Current Museum Auction Lots"),
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(onClick = onRefreshLots, enabled = !isBusy) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(Str.pick(lang, "换一批", "Refresh"))
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(museumLots, key = { it.lotId }) { lot ->
                    val midBid = (lot.startingBid + lot.buyoutPrice) / 2
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FossilIllustration(
                                    artType = lot.species.artType,
                                    rarity = lot.species.rarity,
                                    prepared = lot.prepared,
                                    modifier = Modifier.size(72.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lot.species.name(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(lot.species.latinName, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                                    Text(
                                        text = "${lot.site.name(lang)} · ${lot.completeness}% · ${lot.sizeCm}cm",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FossilTeal
                                    )
                                }
                            }
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onBidLot(lot) },
                                    enabled = !isBusy && profile.gold >= midBid,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bid_lot_${lot.lotId}")
                                ) {
                                    Text(Str.pick(lang, "竞价 ${midBid}G", "Bid ${midBid}G"))
                                }
                                Button(
                                    onClick = { onBuyoutLot(lot) },
                                    enabled = !isBusy && profile.gold >= lot.buyoutPrice,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("buyout_lot_${lot.lotId}")
                                ) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(Str.pick(lang, "一口价 ${lot.buyoutPrice}G", "Buy ${lot.buyoutPrice}G"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveConsignmentCard(
    auction: ConsignmentAuction,
    lang: AppLanguage,
    isBusy: Boolean,
    onSettle: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
        border = androidx.compose.foundation.BorderStroke(2.dp, AmberGold)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Str.pick(lang, "正在进行现场竞拍 · ${auction.species.name(lang)}", "Live Bidding · ${auction.species.name(lang)}"),
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberGold
                )
                Text(
                    text = if (auction.finished) Str.pick(lang, "已截拍!", "Closed!") else "${auction.secondsLeft}s",
                    style = MaterialTheme.typography.titleMedium,
                    color = JadeEmerald
                )
            }
            LinearProgressIndicator(
                progress = { (10 - auction.secondsLeft) / 10f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = AmberGold
            )
            Text(
                text = Str.pick(
                    lang,
                    "当前最高出价：${auction.currentBidGold} 金币（出价方：${auction.bidderZh} · 第 ${auction.bidCount} 轮）",
                    "Top Bid: ${auction.currentBidGold} G by ${auction.bidderEn} (Round ${auction.bidCount})"
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSettle,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = JadeEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settle_auction_button")
                ) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(Str.pick(lang, "落槌成交 +${auction.currentBidGold}G", "Hammer Down +${auction.currentBidGold}G"))
                }
                if (!auction.finished) {
                    OutlinedButton(onClick = onCancel, enabled = !isBusy) {
                        Text(Str.pick(lang, "撤拍", "Cancel"))
                    }
                }
            }
        }
    }
}
