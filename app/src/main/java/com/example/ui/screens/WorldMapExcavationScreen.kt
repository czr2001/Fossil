package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.i18n.Str
import com.example.i18n.description
import com.example.i18n.era
import com.example.i18n.formation
import com.example.i18n.label
import com.example.i18n.location
import com.example.i18n.name
import com.example.i18n.notes
import com.example.i18n.rockType
import com.example.model.AppLanguage
import com.example.model.DigSite
import com.example.model.ExcavationOutcome
import com.example.model.FossilCatalog
import com.example.model.MAX_STAMINA
import com.example.model.PlayerProfile
import com.example.model.StratumLayer
import com.example.model.StratumSpot
import com.example.model.TOOL_SCRAP_WEAR_THRESHOLD
import com.example.ui.components.FossilIllustration
import com.example.ui.components.GeologicalTransitionOverlay
import com.example.ui.components.HammerSwipeStage
import com.example.ui.components.InteractiveGlobeCanvas
import com.example.ui.components.Strata3DViewer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FossilTeal
import com.example.ui.theme.JadeEmerald
import com.example.viewmodel.MapStage

@Composable
fun WorldMapExcavationScreen(
    profile: PlayerProfile,
    lang: AppLanguage,
    selectedSiteId: String,
    mapStage: MapStage,
    effectiveStamina: Int,
    pendingOutcome: ExcavationOutcome?,
    isBusy: Boolean,
    onFocusSiteOnGlobe: (String) -> Unit,
    onEnterSiteExpedition: (DigSite) -> Unit,
    onSkipTransition: () -> Unit,
    onBackToGlobe: () -> Unit,
    onSelectStratumLayer: (Int) -> Unit,
    onStartSpotDigging: (DigSite, Int, StratumLayer, StratumSpot) -> Unit,
    onHammerStrike: () -> Unit,
    onCancelHammerDig: () -> Unit,
    onGoToShop: () -> Unit,
    onOpenStaminaPack: () -> Unit,
    onCollectCandidate: () -> Unit,
    onSellCandidate: () -> Unit,
    onPrepCandidate: () -> Unit,
    onAcknowledgeEmptyMatrix: () -> Unit
) {
    when (mapStage) {
        is MapStage.Globe -> {
            GlobeWorldView(
                profile = profile,
                lang = lang,
                selectedSiteId = selectedSiteId,
                effectiveStamina = effectiveStamina,
                onFocusSite = onFocusSiteOnGlobe,
                onEnterSite = onEnterSiteExpedition,
                onGoToShop = onGoToShop
            )
        }
        is MapStage.Transition -> {
            BackHandler { onSkipTransition() }
            GeologicalTransitionOverlay(
                site = mapStage.site,
                lang = lang,
                onSkip = onSkipTransition
            )
        }
        is MapStage.StrataSite -> {
            BackHandler { onBackToGlobe() }
            StrataExplorationView(
                profile = profile,
                site = mapStage.site,
                selectedLayerIndex = mapStage.selectedLayerIndex,
                effectiveStamina = effectiveStamina,
                lang = lang,
                isBusy = isBusy,
                onBackToGlobe = onBackToGlobe,
                onSelectLayer = onSelectStratumLayer,
                onStartSpot = { idx, layer, spot -> onStartSpotDigging(mapStage.site, idx, layer, spot) },
                onGoToShop = onGoToShop,
                onOpenStaminaPack = onOpenStaminaPack
            )
        }
        is MapStage.HammerDig -> {
            BackHandler { onCancelHammerDig() }
            HammerSwipeStage(
                site = mapStage.site,
                layer = mapStage.layer,
                spot = mapStage.spot,
                strikesDone = mapStage.strikesDone,
                strikesRequired = mapStage.strikesRequired,
                lang = lang,
                onStrike = onHammerStrike,
                onCancel = onCancelHammerDig
            )
        }
    }

    if (pendingOutcome != null) {
        when (pendingOutcome) {
            is ExcavationOutcome.FossilFound -> {
                ExcavationResultDialog(
                    outcome = pendingOutcome,
                    prepLabUnlocked = profile.prepLabUnlocked,
                    lang = lang,
                    isBusy = isBusy,
                    onCollect = onCollectCandidate,
                    onSell = onSellCandidate,
                    onPrep = onPrepCandidate
                )
            }
            is ExcavationOutcome.EmptyMatrix -> {
                EmptyMatrixDialog(
                    outcome = pendingOutcome,
                    lang = lang,
                    isBusy = isBusy,
                    onConfirm = onAcknowledgeEmptyMatrix
                )
            }
        }
    }
}

@Composable
private fun GlobeWorldView(
    profile: PlayerProfile,
    lang: AppLanguage,
    selectedSiteId: String,
    effectiveStamina: Int,
    onFocusSite: (String) -> Unit,
    onEnterSite: (DigSite) -> Unit,
    onGoToShop: () -> Unit
) {
    val activeSite = FossilCatalog.sitesById[selectedSiteId] ?: FossilCatalog.sites.first()
    val unlocked = profile.level >= activeSite.requiredLevel
    val hasDigTool = profile.equippedDigToolId != "none" && profile.ownedToolIds.contains(profile.equippedDigToolId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = Str.pick(lang, "3D 全球特异埋藏遗址地球", "3D Global Lagerstätten Globe"),
                style = MaterialTheme.typography.titleLarge
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${effectiveStamOrZero(effectiveStamina)}/$MAX_STAMINA",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (!hasDigTool) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Str.pick(lang, "当前挖掘工具已损坏报废，请前往商店补充。", "Your digging tool shattered! Visit Shop to buy one."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    TextButton(onClick = onGoToShop) {
                        Text(Str.pick(lang, "去商店", "Shop"))
                    }
                }
            }
        }

        // Interactive 3D Globe
        InteractiveGlobeCanvas(
            sites = FossilCatalog.sites,
            selectedSiteId = activeSite.id,
            playerLevel = profile.level,
            lang = lang,
            onSelectSite = { onFocusSite(it.id) },
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        )

        // Site selector chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(FossilCatalog.sites, key = { it.id }) { site ->
                val siteUnlocked = profile.level >= site.requiredLevel
                val selected = site.id == activeSite.id
                val accent = Color(site.accentColorHex)

                Card(
                    onClick = { onFocusSite(site.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) accent.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, accent) else null,
                    modifier = Modifier
                        .width(185.dp)
                        .alpha(if (siteUnlocked) 1f else 0.72f)
                        .testTag("site_card_${site.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = site.name(lang),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (!siteUnlocked) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = site.formation(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (siteUnlocked) Str.pick(lang, "已解锁 · 约${site.ageMa}Ma", "Open · ~${site.ageMa} Ma")
                            else Str.pick(lang, "需 Lv.${site.requiredLevel} 解锁", "Unlocks Lv.${site.requiredLevel}"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (siteUnlocked) JadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Selected Site Briefing Card
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_strata_quarry),
                        contentDescription = activeSite.name(lang),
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
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${activeSite.name(lang)} • ${activeSite.formation(lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberGold
                        )
                        Text(
                            text = "${activeSite.era(lang)} · ${activeSite.location(lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF2EDE3)
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = activeSite.description(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onEnterSite(activeSite) },
                        enabled = unlocked,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("enter_site_button")
                    ) {
                        Icon(if (unlocked) Icons.Filled.Explore else Icons.Filled.Lock, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (unlocked) Str.pick(lang, "深入地层剖面开始勘探", "Descend into Geological Strata")
                            else Str.pick(lang, "达到 Lv.${activeSite.requiredLevel} 解锁此遗址", "Requires Lv.${activeSite.requiredLevel}")
                        )
                    }
                }
            }
        }
    }
}

private fun effectiveStamOrZero(v: Int): Int = v.coerceAtLeast(0)

@Composable
private fun StrataExplorationView(
    profile: PlayerProfile,
    site: DigSite,
    selectedLayerIndex: Int,
    effectiveStamina: Int,
    lang: AppLanguage,
    isBusy: Boolean,
    onBackToGlobe: () -> Unit,
    onSelectLayer: (Int) -> Unit,
    onStartSpot: (Int, StratumLayer, StratumSpot) -> Unit,
    onGoToShop: () -> Unit,
    onOpenStaminaPack: () -> Unit
) {
    val layers = remember(site.id) { FossilCatalog.strataBySite[site.id].orEmpty() }
    val activeLayer = layers.getOrNull(selectedLayerIndex) ?: layers.first()
    val equippedGear = FossilCatalog.gearById[profile.equippedDigToolId]
    val toolWear = equippedGear?.let { (profile.toolWearMap[it.id] ?: 0L).toInt() } ?: 100
    val siteSpecies = remember(site.id) { FossilCatalog.speciesList.filter { it.siteId == site.id } }
    var showSpeciesPreview by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBackToGlobe,
                modifier = Modifier.testTag("back_to_globe_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(Str.pick(lang, "返回地球", "3D Globe"))
            }
            TextButton(onClick = { showSpeciesPreview = true }) {
                Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(Str.pick(lang, "地层图谱", "Fauna"))
            }
        }

        // Active Tool & Wear Status
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Build,
                        contentDescription = null,
                        tint = if (equippedGear == null) MaterialTheme.colorScheme.error else AmberGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = equippedGear?.name(lang) ?: Str.pick(lang, "无可用挖掘工具（已报废）", "No Dig Tool Equipped"),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (equippedGear == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                        if (equippedGear != null) {
                            Text(
                                text = Str.pick(
                                    lang,
                                    "当前磨损度 $toolWear%（超 ${TOOL_SCRAP_WEAR_THRESHOLD}% 报废）",
                                    "Wear $toolWear% (Scraps >$TOOL_SCRAP_WEAR_THRESHOLD%)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (toolWear >= 60) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (equippedGear == null) {
                    Button(onClick = onGoToShop) {
                        Text(Str.pick(lang, "去商店购买", "Shop"))
                    }
                }
            }
        }

        // 3D Multi-Strata Geological Cross-Section
        Text(
            text = "${site.name(lang)} · ${Str.pick(lang, "三维立体地层剖面", "3D Multi-Strata Section")}",
            style = MaterialTheme.typography.titleMedium
        )
        Strata3DViewer(
            layers = layers,
            selectedLayerIndex = selectedLayerIndex,
            lang = lang,
            onSelectLayer = onSelectLayer,
            onSelectSpot = { idx, layer, spot ->
                if (!isBusy) onStartSpot(idx, layer, spot)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
        )

        // Stratum layer switcher chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            layers.forEachIndexed { idx, layer ->
                val selected = idx == selectedLayerIndex
                Button(
                    onClick = { onSelectLayer(idx) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) Color(layer.colorTopHex) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stratum_chip_$idx"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when (idx) {
                            0 -> Str.pick(lang, "上层", "Upper")
                            1 -> Str.pick(lang, "中层", "Middle")
                            else -> Str.pick(lang, "底层", "Basal")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }

        // Active Layer info + 3 Dig Spots
        val estWear = equippedGear?.let { FossilCatalog.computeToolWearDelta(activeLayer, it) } ?: 0
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(activeLayer.name(lang), style = MaterialTheme.typography.titleMedium, color = AmberGold)
                Text(activeLayer.rockType(lang), style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${Str.pick(lang, "硬度/所需挥锤", "Hardness")}: ${activeLayer.hardness.label(lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = FossilTeal
                    )
                    Text(
                        text = Str.pick(lang, "预计损耗 +$estWear%", "Est. Wear +$estWear%"),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (toolWear + estWear > TOOL_SCRAP_WEAR_THRESHOLD) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (effectiveStamina < 1) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                Str.pick(lang, "体力耗尽！每30分钟恢复1点，或用钻石购买体力包。", "No Stamina! Wait 30m or get a Stamina Pack."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onOpenStaminaPack) {
                                Text(Str.pick(lang, "补充体力", "Refill"))
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text(
                    text = Str.pick(lang, "选择岩层点位进行挥锤发掘（每次消耗 1 ⚡体力）", "Select an outcrop spot to dig (Costs 1 ⚡ Stamina)"),
                    style = MaterialTheme.typography.labelLarge
                )

                activeLayer.spots.forEachIndexed { spotIdx, spot ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLanguage.ZH) spot.labelZh else spot.labelEn,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = Str.pick(
                                        lang,
                                        "出货率 ${(spot.fossilChance * 100).toInt()}% · 完整度加成 +${spot.completenessBonus}%",
                                        "Yield ${(spot.fossilChance * 100).toInt()}% · Completeness +${spot.completenessBonus}%"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onStartSpot(selectedLayerIndex, activeLayer, spot) },
                                enabled = !isBusy && equippedGear != null,
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("dig_spot_button_$spotIdx")
                            ) {
                                Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(Str.pick(lang, "开凿 (-1⚡)", "Dig (-1⚡)"))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpeciesPreview) {
        Dialog(onDismissRequest = { showSpeciesPreview = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(site.name(lang), style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { showSpeciesPreview = false }) {
                            Text(Str.pick(lang, "关闭", "Close"))
                        }
                    }
                    HorizontalDivider()
                    siteSpecies.forEach { sp ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sp.name(lang), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    sp.latinName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = sp.rarity.color.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = sp.rarity.label(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sp.rarity.color,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
private fun ExcavationResultDialog(
    outcome: ExcavationOutcome.FossilFound,
    prepLabUnlocked: Boolean,
    lang: AppLanguage,
    isBusy: Boolean,
    onCollect: () -> Unit,
    onSell: () -> Unit,
    onPrep: () -> Unit
) {
    val candidate = outcome.candidate
    val sp = candidate.species
    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = sp.rarity.color.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${Str.pick(lang, "发现化石", "SPECIMEN FOUND")} · ${sp.rarity.label(lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = sp.rarity.color,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                FossilIllustration(
                    artType = sp.artType,
                    rarity = sp.rarity,
                    prepared = false,
                    modifier = Modifier.size(135.dp)
                )

                Text(text = sp.name(lang), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = sp.latinName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Str.pick(lang, "化石完整度", "Completeness"), style = MaterialTheme.typography.bodyMedium)
                            Text("${candidate.completeness}%", style = MaterialTheme.typography.titleMedium, color = JadeEmerald)
                        }
                        LinearProgressIndicator(
                            progress = { candidate.completeness / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = JadeEmerald
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Str.pick(lang, "尺寸 / 估价", "Size / Value"), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${candidate.sizeCm} cm  |  ${candidate.sellValue} G (+${candidate.xpReward} XP)",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberGold
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(Str.pick(lang, "工具磨损变动", "Tool Wear"), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (outcome.brokenToolId != null) {
                                    Str.pick(lang, "${outcome.currentWear}% (>75% 已报废!)", "${outcome.currentWear}% (>75% SHATTERED!)")
                                } else {
                                    "+${outcome.wearAdded}% → ${outcome.currentWear}%"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (outcome.brokenToolId != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = sp.notes(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCollect,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("collect_fossil_button")
                    ) {
                        Icon(Icons.Filled.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(Str.pick(lang, "收藏", "Collect"))
                    }
                    OutlinedButton(
                        onClick = onSell,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sell_fossil_button")
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(17.dp), tint = AmberGold)
                        Spacer(Modifier.width(4.dp))
                        Text("${Str.pick(lang, "出售", "Sell")} ${candidate.sellValue}G")
                    }
                }

                Button(
                    onClick = onPrep,
                    enabled = prepLabUnlocked && !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_to_prep_button")
                ) {
                    Icon(
                        if (prepLabUnlocked) Icons.Filled.Science else Icons.Filled.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (prepLabUnlocked) {
                            Str.pick(lang, "收入并送往清修室", "Send to Prep Lab")
                        } else {
                            Str.pick(lang, "清修未解锁 (需Lv.3并购买清修工具)", "Prep Locked (Need Lv.3 & Prep Tool)")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyMatrixDialog(
    outcome: ExcavationOutcome.EmptyMatrix,
    lang: AppLanguage,
    isBusy: Boolean,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Text(
                    text = Str.pick(lang, "仅发现风化围岩碎屑", "Weathered Barren Matrix"),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = Str.pick(
                        lang,
                        "该处岩心未保存完整化石标本，可尝试切换到更深地层或更换其他点位。",
                        "No complete specimen survived in this pocket. Try another spot or deeper stratum!"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "+${outcome.xpReward} XP  |  +${outcome.pebbleGold} G (${Str.pick(lang, "矿石碎屑", "Mineral scrap")})",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberGold
                        )
                        Text(
                            text = if (outcome.brokenToolId != null) {
                                Str.pick(lang, "工具磨损 ${outcome.currentWear}% (>75% 已报废!)", "Tool wear ${outcome.currentWear}% (>75% SHATTERED!)")
                            } else {
                                Str.pick(lang, "工具磨损 +${outcome.wearAdded}% (当前 ${outcome.currentWear}%)", "Tool wear +${outcome.wearAdded}% (${outcome.currentWear}%)")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (outcome.brokenToolId != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Button(
                    onClick = onConfirm,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_matrix_confirm_button")
                ) {
                    Text(Str.pick(lang, "继续勘探", "Continue"))
                }
            }
        }
    }
}
