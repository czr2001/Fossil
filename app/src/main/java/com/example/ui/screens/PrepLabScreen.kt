package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.Str
import com.example.i18n.label
import com.example.i18n.name
import com.example.model.AppLanguage
import com.example.model.CollectedFossil
import com.example.model.FossilCatalog
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.ToolCategory
import com.example.ui.components.FossilIllustration
import com.example.ui.theme.AmberGold
import com.example.ui.theme.JadeEmerald
import kotlin.math.roundToInt

@Composable
fun PrepLabScreen(
    profile: PlayerProfile,
    fossils: List<CollectedFossil>,
    selectedFossilId: String?,
    lang: AppLanguage,
    isBusy: Boolean,
    onSelectFossil: (String?) -> Unit,
    onBrushSound: () -> Unit,
    onCompletePrep: (CollectedFossil) -> Unit,
    onUnlockPrepLab: () -> Unit,
    onGoToShop: () -> Unit
) {
    val hasPrepTool = profile.ownedToolIds.any { FossilCatalog.gearById[it]?.category == ToolCategory.PREP }
    val levelOk = profile.level >= 3L
    val prepTool = FossilCatalog.gearById[profile.equippedPrepToolId]
        ?: profile.ownedToolIds.mapNotNull { FossilCatalog.gearById[it] }.firstOrNull { it.category == ToolCategory.PREP }

    if (!profile.prepLabUnlocked) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PrepLabBanner(lang = lang)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = AmberGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Str.pick(lang, "化石清修室尚未开启", "Fossil Preparation Lab Locked"),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Text(
                        text = Str.pick(
                            lang,
                            "达到 Lv.3 并在商店购入任意专业清修工具后即可解锁清修室。经过精修去围岩的化石，售价将大幅提升 25%~55%！",
                            "Reach Lv.3 and purchase a Preparation Tool in the Shop to unlock the Prep Lab. Prepared specimens sell for +25% to +55% more Gold!"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    RequirementRow(
                        done = levelOk,
                        label = Str.pick(lang, "勘探等级达到 Lv.3 (当前 Lv.${profile.level})", "Reach Explorer Lv.3 (Current Lv.${profile.level})")
                    )
                    RequirementRow(
                        done = hasPrepTool,
                        label = Str.pick(lang, "商店购入「博物清修针刷组」或更高阶清修工具", "Own Museum Needle Kit or better Prep Tool")
                    )

                    if (levelOk && hasPrepTool) {
                        Button(
                            onClick = onUnlockPrepLab,
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unlock_prep_lab_button")
                        ) {
                            Text(Str.pick(lang, "立即启用化石清修室", "Commission Prep Lab Now"))
                        }
                    } else if (!hasPrepTool) {
                        OutlinedButton(
                            onClick = onGoToShop,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(Str.pick(lang, "前往商店购买清修工具", "Go to Shop for Prep Tools"))
                        }
                    }
                }
            }
        }
        return
    }

    val rawFossils = remember(fossils) { fossils.filter { !it.prepared } }
    val activeFossil = fossils.firstOrNull { it.id == selectedFossilId && !it.prepared }
        ?: rawFossils.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PrepLabBanner(lang = lang)

        if (activeFossil == null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = Str.pick(lang, "当前没有待清修的化石", "No Raw Specimens in Queue"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = Str.pick(lang, "前往世界地图发掘新化石并点击「收藏」或「送去清修」吧。", "Excavate a fossil on the World Map and Collect or Send to Prep Lab."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Interactive Cleaning Bench
            val species = FossilCatalog.speciesById[activeFossil.speciesId]
            val rarity = Rarity.safeValueOf(activeFossil.rarity)
            val bonusPct = prepTool?.prepValueBonusPct ?: 25
            val projectedValue = (activeFossil.sellValue * (1.0 + bonusPct / 100.0)).roundToInt()

            var matrixCrusts by remember(activeFossil.id) { mutableStateOf(List(6) { true }) }
            val cleanedCount = matrixCrusts.count { !it }
            val cleanProgress = cleanedCount / 6f

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(species?.name(lang) ?: activeFossil.speciesId, style = MaterialTheme.typography.titleMedium)
                            Text(
                                species?.latinName ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${activeFossil.sellValue}G → ${projectedValue}G (+$bonusPct%)",
                            style = MaterialTheme.typography.labelLarge,
                            color = JadeEmerald
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FossilIllustration(
                            artType = species?.artType ?: com.example.model.FossilArtType.AMMONITE_RIBBED,
                            rarity = rarity,
                            prepared = cleanProgress >= 1f,
                            modifier = Modifier.size(100.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = Str.pick(lang, "点击剥离围岩结壳 ($cleanedCount/6)", "Tap to Strip Matrix Crust ($cleanedCount/6)"),
                                style = MaterialTheme.typography.labelLarge
                            )
                            LinearProgressIndicator(
                                progress = { cleanProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = JadeEmerald
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                matrixCrusts.forEachIndexed { idx, hasCrust ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (hasCrust) Color(0xFF5A5243) else JadeEmerald.copy(alpha = 0.25f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clickable(enabled = hasCrust) {
                                                onBrushSound()
                                                matrixCrusts = matrixCrusts.toMutableList().also { it[idx] = false }
                                            }
                                            .testTag("prep_crust_$idx")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (hasCrust) "🪨" else "✓",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onCompletePrep(activeFossil) },
                        enabled = cleanProgress >= 1f && !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complete_prep_button")
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (cleanProgress >= 1f) Str.pick(lang, "完成精修并封存 (+$bonusPct% 估值)", "Finish Prep (+$bonusPct% Value)")
                            else Str.pick(lang, "请先剥离全部 6 处围岩", "Strip all 6 matrix spots first")
                        )
                    }
                }
            }

            if (rawFossils.size > 1) {
                Text(
                    text = Str.pick(lang, "待清修队列 (${rawFossils.size})", "Pending Queue (${rawFossils.size})"),
                    style = MaterialTheme.typography.titleMedium
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(rawFossils, key = { it.id }) { item ->
                        val sp = FossilCatalog.speciesById[item.speciesId]
                        val r = Rarity.safeValueOf(item.rarity)
                        Card(
                            onClick = { onSelectFossil(item.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.id == activeFossil.id) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${sp?.name(lang) ?: item.speciesId} (${r.label(lang)})", style = MaterialTheme.typography.bodyLarge)
                                Text("${item.completeness}% · ${item.sellValue}G", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrepLabBanner(lang: AppLanguage) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_prep_lab),
            contentDescription = Str.pick(lang, "化石清修实验室", "Fossil Prep Lab"),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC101613))))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Text(
                text = Str.pick(lang, "化石清修实验室", "Fossil Preparation Lab"),
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFF6C667)
            )
            Text(
                text = Str.pick(lang, "细致剔除钙质与页岩围岩，还原博物馆级品相", "Remove surrounding matrix to elevate museum value"),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF2EDE3)
            )
        }
    }
}

@Composable
private fun RequirementRow(done: Boolean, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) JadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal,
            color = if (done) JadeEmerald else MaterialTheme.colorScheme.onSurface
        )
    }
}
