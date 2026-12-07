package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.i18n.Str
import com.example.i18n.desc
import com.example.i18n.name
import com.example.model.AppLanguage
import com.example.model.FossilCatalog
import com.example.model.PlayerProfile
import com.example.model.TOOL_SCRAP_WEAR_THRESHOLD
import com.example.model.ToolCategory
import com.example.ui.theme.AmberGold
import com.example.ui.theme.JadeEmerald

@Composable
fun ToolBackpackDialog(
    profile: PlayerProfile,
    lang: AppLanguage,
    isBusy: Boolean,
    onEquipTool: (String) -> Unit,
    onGoToShop: () -> Unit,
    onDismiss: () -> Unit
) {
    val ownedGear = profile.ownedToolIds.mapNotNull { FossilCatalog.gearById[it] }
    val digTools = ownedGear.filter { it.category == ToolCategory.DIG }
    val prepTools = ownedGear.filter { it.category == ToolCategory.PREP }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Backpack, contentDescription = null, tint = AmberGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Str.pick(lang, "工具背包与磨损监测", "Tool Backpack & Wear"),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text(Str.pick(lang, "关闭", "Close"))
                    }
                }

                Text(
                    text = Str.pick(
                        lang,
                        "挖掘工具每次开凿都会依据岩层硬度增加磨损；磨损度超过 ${TOOL_SCRAP_WEAR_THRESHOLD}% 将自动报废销毁！",
                        "Excavation tools wear down per dig based on stratum hardness. Tools shatter permanently above ${TOOL_SCRAP_WEAR_THRESHOLD}% wear!"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(360.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Build, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                Str.pick(lang, "挖掘装备 (${digTools.size})", "Dig Tools (${digTools.size})"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    if (digTools.isEmpty()) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        Str.pick(lang, "背包中没有可用的挖掘工具！请前往商店购买。", "No Dig Tools owned! Visit the Shop to buy a replacement."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Button(onClick = {
                                        onDismiss()
                                        onGoToShop()
                                    }) {
                                        Text(Str.pick(lang, "前往商店", "Open Shop"))
                                    }
                                }
                            }
                        }
                    } else {
                        items(digTools, key = { it.id }) { tool ->
                            val wear = (profile.toolWearMap[tool.id] ?: 0L).toInt().coerceIn(0, 100)
                            val equipped = profile.equippedDigToolId == tool.id
                            val wearColor = when {
                                wear >= 60 -> MaterialTheme.colorScheme.error
                                wear >= 35 -> AmberGold
                                else -> JadeEmerald
                            }
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (equipped) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(tool.name(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        if (equipped) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = JadeEmerald, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(Str.pick(lang, "已装备", "Equipped"), style = MaterialTheme.typography.labelSmall, color = JadeEmerald)
                                            }
                                        } else {
                                            FilledTonalButton(
                                                onClick = { onEquipTool(tool.id) },
                                                enabled = !isBusy
                                            ) {
                                                Text(Str.pick(lang, "装备", "Equip"))
                                            }
                                        }
                                    }
                                    Text(tool.desc(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(Str.pick(lang, "当前磨损度", "Current Wear"), style = MaterialTheme.typography.labelLarge)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (wear >= 60) {
                                                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(3.dp))
                                            }
                                            Text(
                                                text = "$wear% / ${TOOL_SCRAP_WEAR_THRESHOLD}%",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = wearColor
                                            )
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { (wear / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = wearColor
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Science, contentDescription = null, tint = JadeEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                Str.pick(lang, "清修工具 (${prepTools.size})", "Prep Lab Tools (${prepTools.size})"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    if (prepTools.isEmpty()) {
                        item {
                            Text(
                                Str.pick(lang, "暂未购入化石清修器材，可在商店购买。", "No Prep Tools owned yet. Available in the Shop."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(prepTools, key = { it.id }) { tool ->
                            val equipped = profile.equippedPrepToolId == tool.id
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tool.name(lang), style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            Str.pick(lang, "清修溢价 +${tool.prepValueBonusPct}% (无磨损损耗)", "Prep Bonus +${tool.prepValueBonusPct}% (No wear)"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = JadeEmerald
                                        )
                                    }
                                    if (equipped) {
                                        Text(Str.pick(lang, "使用中", "Active"), style = MaterialTheme.typography.labelLarge, color = JadeEmerald)
                                    } else {
                                        FilledTonalButton(onClick = { onEquipTool(tool.id) }, enabled = !isBusy) {
                                            Text(Str.pick(lang, "装备", "Equip"))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onDismiss()
                        onGoToShop()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backpack_go_shop_button")
                ) {
                    Text(Str.pick(lang, "前往商店补充 / 升级装备", "Visit Shop for Gear"))
                }
            }
        }
    }
}
