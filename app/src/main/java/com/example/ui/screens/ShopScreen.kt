package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.Str
import com.example.i18n.desc
import com.example.i18n.name
import com.example.i18n.title
import com.example.model.AppLanguage
import com.example.model.FossilCatalog
import com.example.model.MAX_STAMINA
import com.example.model.PlayerProfile
import com.example.model.StaminaPack
import com.example.model.TOOL_SCRAP_WEAR_THRESHOLD
import com.example.model.ToolCategory
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FossilTeal
import com.example.ui.theme.JadeEmerald

@Composable
fun ShopScreen(
    profile: PlayerProfile,
    effectiveStamina: Int,
    lang: AppLanguage,
    isBusy: Boolean,
    onBuyOrEquip: (String) -> Unit,
    onBuyStaminaPack: (StaminaPack) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = DIG, 1 = PREP, 2 = STAMINA
    val items = remember(tabIndex) {
        when (tabIndex) {
            0 -> FossilCatalog.gearList.filter { it.category == ToolCategory.DIG }
            1 -> FossilCatalog.gearList.filter { it.category == ToolCategory.PREP }
            else -> emptyList()
        }
    }
    val missingDigTool = profile.equippedDigToolId == "none" ||
        !profile.ownedToolIds.contains(profile.equippedDigToolId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = Str.pick(lang, "地质装备与清修补给商店", "Expedition Gear & Supply Shop"),
            style = MaterialTheme.typography.titleLarge
        )

        if (missingDigTool) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = Str.pick(
                            lang,
                            "当前没有可用的挖掘工具（已超75%磨损报废），请在此重新选购！",
                            "No working Dig Tool (scrapped above 75% wear). Purchase a replacement below!"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 3),
                icon = { Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(15.dp)) },
                modifier = Modifier.testTag("shop_tab_dig")
            ) {
                Text(Str.pick(lang, "挖掘装备", "Dig Gear"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 3),
                icon = { Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(15.dp)) },
                modifier = Modifier.testTag("shop_tab_prep")
            ) {
                Text(Str.pick(lang, "清修工具", "Prep Tools"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = tabIndex == 2,
                onClick = { tabIndex = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 3),
                icon = { Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(15.dp)) },
                modifier = Modifier.testTag("shop_tab_stamina")
            ) {
                Text(Str.pick(lang, "体力包", "Stamina"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            if (tabIndex < 2) {
                items(items, key = { it.id }) { gear ->
                    val owned = profile.ownedToolIds.contains(gear.id)
                    val equipped = profile.equippedDigToolId == gear.id || profile.equippedPrepToolId == gear.id
                    val canAfford = profile.gold >= gear.priceGold && profile.diamonds >= gear.priceDiamonds
                    val wear = (profile.toolWearMap[gear.id] ?: 0L).toInt()

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (equipped) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = if (equipped) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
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
                                    text = gear.name(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (equipped) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = JadeEmerald.copy(alpha = 0.2f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = JadeEmerald, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(Str.pick(lang, "已装备", "Equipped"), style = MaterialTheme.typography.labelSmall, color = JadeEmerald)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = gear.desc(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (owned && gear.category == ToolCategory.DIG) {
                                Text(
                                    text = Str.pick(
                                        lang,
                                        "已持有 · 当前磨损度 $wear% / ${TOOL_SCRAP_WEAR_THRESHOLD}%",
                                        "Owned · Current Wear $wear% / ${TOOL_SCRAP_WEAR_THRESHOLD}%"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (wear >= 60) MaterialTheme.colorScheme.error else JadeEmerald
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val priceText = when {
                                    gear.priceDiamonds > 0 -> "${gear.priceDiamonds} 💎"
                                    else -> "${gear.priceGold} G"
                                }
                                Text(
                                    text = priceText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (gear.priceDiamonds > 0) FossilTeal else AmberGold
                                )

                                when {
                                    equipped -> {
                                        FilledTonalButton(onClick = {}, enabled = false) {
                                            Text(Str.pick(lang, "使用中", "Active"))
                                        }
                                    }
                                    owned -> {
                                        FilledTonalButton(
                                            onClick = { onBuyOrEquip(gear.id) },
                                            enabled = !isBusy,
                                            modifier = Modifier.testTag("equip_${gear.id}")
                                        ) {
                                            Text(Str.pick(lang, "装备", "Equip"))
                                        }
                                    }
                                    else -> {
                                        Button(
                                            onClick = { onBuyOrEquip(gear.id) },
                                            enabled = canAfford && !isBusy,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (gear.priceDiamonds > 0) FossilTeal else MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier.testTag("buy_${gear.id}")
                                        ) {
                                            Text(Str.pick(lang, "购买", "Purchase"))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(Str.pick(lang, "当前勘探体力", "Current Stamina"), style = MaterialTheme.typography.titleMedium)
                            Text("$effectiveStamina / $MAX_STAMINA ⚡", style = MaterialTheme.typography.titleMedium, color = JadeEmerald)
                        }
                    }
                }
                items(FossilCatalog.staminaPacks, key = { it.id }) { pack ->
                    val canBuy = profile.diamonds >= pack.priceDiamonds && effectiveStamina < MAX_STAMINA
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pack.title(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(pack.desc(lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(
                                onClick = { onBuyStaminaPack(pack) },
                                enabled = canBuy && !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = FossilTeal)
                            ) {
                                Text("${pack.priceDiamonds} 💎")
                            }
                        }
                    }
                }
            }
        }
    }
}
