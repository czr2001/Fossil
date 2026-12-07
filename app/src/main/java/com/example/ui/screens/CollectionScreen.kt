package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.i18n.Str
import com.example.i18n.era
import com.example.i18n.label
import com.example.i18n.name
import com.example.i18n.notes
import com.example.model.AppLanguage
import com.example.model.CollectedFossil
import com.example.model.FossilCatalog
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.ui.components.FossilIllustration
import com.example.ui.theme.AmberGold
import com.example.ui.theme.JadeEmerald

private enum class CollectionFilter { ALL, UNPREPARED, PREPARED, RARE_PLUS }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectionScreen(
    profile: PlayerProfile,
    fossils: List<CollectedFossil>,
    lang: AppLanguage,
    isBusy: Boolean,
    onSellFossil: (CollectedFossil) -> Unit,
    onSendToPrepLab: (CollectedFossil) -> Unit
) {
    var filter by remember { mutableStateOf(CollectionFilter.ALL) }
    var inspected by remember { mutableStateOf<CollectedFossil?>(null) }

    val filtered = remember(fossils, filter) {
        when (filter) {
            CollectionFilter.ALL -> fossils
            CollectionFilter.UNPREPARED -> fossils.filter { !it.prepared }
            CollectionFilter.PREPARED -> fossils.filter { it.prepared }
            CollectionFilter.RARE_PLUS -> fossils.filter {
                Rarity.safeValueOf(it.rarity).ordinal >= Rarity.RARE.ordinal
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = Str.pick(lang, "我的化石展藏馆", "My Fossil Vault"),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = Str.pick(lang, "共 ${fossils.size} 件", "${fossils.size} Specimens"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = filter == CollectionFilter.ALL,
                onClick = { filter = CollectionFilter.ALL },
                label = { Text(Str.pick(lang, "全部", "All")) }
            )
            FilterChip(
                selected = filter == CollectionFilter.UNPREPARED,
                onClick = { filter = CollectionFilter.UNPREPARED },
                label = { Text(Str.pick(lang, "待清修", "Raw Matrix")) }
            )
            FilterChip(
                selected = filter == CollectionFilter.PREPARED,
                onClick = { filter = CollectionFilter.PREPARED },
                label = { Text(Str.pick(lang, "已清修", "Prepared")) }
            )
            FilterChip(
                selected = filter == CollectionFilter.RARE_PLUS,
                onClick = { filter = CollectionFilter.RARE_PLUS },
                label = { Text(Str.pick(lang, "稀有以上", "Rare+")) }
            )
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Filled.CollectionsBookmark,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = Str.pick(
                            lang,
                            "展馆暂无符合条件的标本，快去世界地图发掘化石并收藏吧！",
                            "No specimens match this filter yet. Excavate fossils on the World Map and collect them!"
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filtered, key = { it.id }) { fossil ->
                    val species = FossilCatalog.speciesById[fossil.speciesId]
                    val rarity = Rarity.safeValueOf(fossil.rarity)
                    val site = FossilCatalog.sitesById[fossil.siteId]

                    Card(
                        onClick = { inspected = fossil },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("collection_item_${fossil.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FossilIllustration(
                                artType = species?.artType ?: com.example.model.FossilArtType.AMMONITE_RIBBED,
                                rarity = rarity,
                                prepared = fossil.prepared,
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = species?.name(lang) ?: fossil.speciesId,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (fossil.prepared) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = JadeEmerald.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = Str.pick(lang, "已清修", "Prepped"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = JadeEmerald,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = species?.latinName ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${rarity.label(lang)} · ${fossil.completeness}% · ${fossil.sizeCm} cm · ${site?.name(lang) ?: ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rarity.color
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${fossil.sellValue} G",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AmberGold
                                )
                                Text(
                                    text = Str.pick(lang, "点击观赏", "Inspect"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val target = inspected
    if (target != null) {
        val sp = FossilCatalog.speciesById[target.speciesId]
        val site = FossilCatalog.sitesById[target.siteId]
        val rarity = Rarity.safeValueOf(target.rarity)
        Dialog(onDismissRequest = { inspected = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = rarity.color.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = rarity.label(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = rarity.color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        TextButton(onClick = { inspected = null }) {
                            Text(Str.pick(lang, "关闭", "Close"))
                        }
                    }

                    FossilIllustration(
                        artType = sp?.artType ?: com.example.model.FossilArtType.AMMONITE_RIBBED,
                        rarity = rarity,
                        prepared = target.prepared,
                        modifier = Modifier.size(165.dp)
                    )

                    Text(sp?.name(lang) ?: target.speciesId, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = sp?.latinName ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DetailLine(Str.pick(lang, "地质时代", "Era"), sp?.era(lang) ?: "-")
                        DetailLine(Str.pick(lang, "出土地点", "Site"), site?.name(lang) ?: "-")
                        DetailLine(Str.pick(lang, "完整度", "Completeness"), "${target.completeness}%")
                        DetailLine(Str.pick(lang, "实测尺寸", "Size"), "${target.sizeCm} cm")
                        DetailLine(
                            Str.pick(lang, "清修状态", "Prep Status"),
                            if (target.prepared) Str.pick(lang, "精修完成 (+${target.prepBonusPct}% 价值)", "Prepared (+${target.prepBonusPct}%)")
                            else Str.pick(lang, "带有围岩 (待清修)", "Unprepared Matrix")
                        )
                        DetailLine(Str.pick(lang, "当前估值", "Valuation"), "${target.sellValue} Gold")
                    }

                    if (sp != null) {
                        Text(
                            text = sp.notes(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!target.prepared && profile.prepLabUnlocked) {
                            OutlinedButton(
                                onClick = {
                                    inspected = null
                                    onSendToPrepLab(target)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(Str.pick(lang, "去清修", "Prep Lab"))
                            }
                        }
                        Button(
                            onClick = {
                                inspected = null
                                onSellFossil(target)
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inspect_sell_button")
                        ) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${Str.pick(lang, "出售", "Sell")} ${target.sellValue}G")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
