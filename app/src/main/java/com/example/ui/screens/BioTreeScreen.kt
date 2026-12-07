package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.example.i18n.era
import com.example.i18n.label
import com.example.i18n.name
import com.example.i18n.notes
import com.example.model.AppLanguage
import com.example.model.DiscoveredSpecies
import com.example.model.FossilCatalog
import com.example.model.FossilSpecies
import com.example.model.TaxonClade
import com.example.ui.components.FossilIllustration
import com.example.ui.theme.AmberGold
import com.example.ui.theme.JadeEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BioTreeScreen(
    bioEntries: List<DiscoveredSpecies>,
    lang: AppLanguage
) {
    val discoveredMap = remember(bioEntries) { bioEntries.associateBy { it.speciesId } }
    val clades = remember { TaxonClade.entries.sortedBy { it.order } }
    var selectedNode by remember { mutableStateOf<Pair<FossilSpecies, DiscoveredSpecies>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_bio_tree_banner),
                    contentDescription = Str.pick(lang, "生物进化树图鉴", "Bio-Tree Cladogram"),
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
                        text = Str.pick(lang, "图鉴 · 生命进化树", "Bio-Tree Encyclopedia"),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF6C667)
                    )
                    Text(
                        text = Str.pick(
                            lang,
                            "已点亮物种 ${discoveredMap.size} / ${FossilCatalog.speciesList.size}（同一物种仅记录一次与最大尺寸）",
                            "Cataloged ${discoveredMap.size} / ${FossilCatalog.speciesList.size} Species (Tracks Max Excavated Size)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF2EDE3)
                    )
                }
            }
        }

        items(clades, key = { it.name }) { clade ->
            val cladeSpecies = remember(clade) {
                FossilCatalog.speciesList.filter { it.clade == clade }
            }
            val foundInClade = cladeSpecies.count { discoveredMap.containsKey(it.id) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Evolutionary tree trunk + branch connector
                Canvas(
                    modifier = Modifier
                        .width(24.dp)
                        .height(130.dp)
                ) {
                    val trunkX = size.width * 0.45f
                    drawLine(
                        color = AmberGold.copy(alpha = 0.65f),
                        start = Offset(trunkX, 0f),
                        end = Offset(trunkX, size.height),
                        strokeWidth = 4f
                    )
                    drawLine(
                        color = AmberGold,
                        start = Offset(trunkX, 26f),
                        end = Offset(size.width, 26f),
                        strokeWidth = 4f
                    )
                    drawCircle(
                        color = if (foundInClade > 0) AmberGold else Color(0xFF4F5E56),
                        radius = 8f,
                        center = Offset(trunkX, 26f)
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = clade.label(lang),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$foundInClade / ${cladeSpecies.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (foundInClade > 0) JadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            cladeSpecies.forEach { sp ->
                                val entry = discoveredMap[sp.id]
                                val discovered = entry != null
                                val site = FossilCatalog.sitesById[sp.siteId]

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (discovered) sp.rarity.color.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .width(100.dp)
                                        .clickable(enabled = discovered) {
                                            if (entry != null) selectedNode = sp to entry
                                        }
                                        .testTag("bio_node_${sp.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        FossilIllustration(
                                            artType = sp.artType,
                                            rarity = sp.rarity,
                                            prepared = true,
                                            silhouetteOnly = !discovered,
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Text(
                                            text = if (discovered) sp.name(lang) else "???",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (entry != null) "${entry.maxSizeCm} cm"
                                            else site?.name(lang) ?: "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (discovered) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val detail = selectedNode
    if (detail != null) {
        val (sp, entry) = detail
        val site = FossilCatalog.sitesById[entry.firstSiteId] ?: FossilCatalog.sitesById[sp.siteId]
        Dialog(onDismissRequest = { selectedNode = null }) {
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
                            color = sp.rarity.color.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = sp.rarity.label(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = sp.rarity.color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        TextButton(onClick = { selectedNode = null }) {
                            Text(Str.pick(lang, "关闭", "Close"))
                        }
                    }

                    FossilIllustration(
                        artType = sp.artType,
                        rarity = sp.rarity,
                        prepared = true,
                        modifier = Modifier.size(160.dp)
                    )

                    Text(sp.name(lang), style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = sp.latinName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        BioLine(Str.pick(lang, "演化分支", "Taxon Clade"), sp.clade.label(lang))
                        BioLine(Str.pick(lang, "地质时代", "Geological Era"), sp.era(lang))
                        BioLine(Str.pick(lang, "出土地点", "Excavation Site"), site?.name(lang) ?: "-")
                        BioLine(Str.pick(lang, "挖掘最大尺寸", "Max Size Excavated"), "${entry.maxSizeCm} cm")
                        BioLine(Str.pick(lang, "最佳完整度", "Best Completeness"), "${entry.bestCompleteness}%")
                        BioLine(Str.pick(lang, "累计发掘数量", "Total Discovered"), "${entry.discoveredCount}")
                    }

                    Text(
                        text = sp.notes(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BioLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
