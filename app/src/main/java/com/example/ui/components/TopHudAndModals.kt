package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.i18n.Str
import com.example.i18n.desc
import com.example.i18n.subtitle
import com.example.i18n.tag
import com.example.i18n.title
import com.example.model.AppLanguage
import com.example.model.FossilCatalog
import com.example.model.MAX_STAMINA
import com.example.model.PlayerProfile
import com.example.model.StaminaPack
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FossilTeal
import com.example.ui.theme.JadeEmerald
import java.util.Locale

@Composable
fun GameTopHud(
    profile: PlayerProfile,
    effectiveStamina: Int,
    staminaCountdownSeconds: Int,
    bioCount: Int,
    lang: AppLanguage,
    onOpenMissions: () -> Unit,
    onOpenPass: () -> Unit,
    onOpenRecharge: () -> Unit,
    onOpenStamina: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val curLevelFloor = FossilCatalog.xpRequiredForLevel(profile.level)
    val nextLevelXp = FossilCatalog.xpRequiredForLevel(profile.level + 1L)
    val xpSpan = (nextLevelXp - curLevelFloor).coerceAtLeast(1L)
    val xpProgress = ((profile.xp - curLevelFloor).toFloat() / xpSpan.toFloat()).coerceIn(0f, 1f)

    val claimableMissions = FossilCatalog.missions.count { m ->
        !profile.claimedMissionIds.contains(m.id) && m.progressProvider(profile, bioCount) >= m.target
    }
    val claimablePass = FossilCatalog.passTiers.count { t ->
        profile.passXp >= t.requiredPassXp && (
            !profile.claimedPassTiers.contains("free_${t.tier}") ||
                (profile.passPremium && !profile.claimedPassTiers.contains("prem_${t.tier}"))
            )
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Explorer level & XP
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lv.${profile.level}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { xpProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            text = "XP ${profile.xp}/$nextLevelXp",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(6.dp))

                // Currencies: Gold, Diamonds, Stamina, Settings
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CurrencyChip(
                        icon = Icons.Filled.MonetizationOn,
                        value = "${profile.gold}",
                        tint = AmberGold
                    )
                    CurrencyChip(
                        icon = Icons.Filled.Diamond,
                        value = "${profile.diamonds}",
                        tint = FossilTeal,
                        onClick = onOpenRecharge,
                        modifier = Modifier.testTag("hud_diamonds_chip")
                    )
                    CurrencyChip(
                        icon = Icons.Filled.Bolt,
                        value = "$effectiveStamina/$MAX_STAMINA",
                        subValue = if (effectiveStamina < MAX_STAMINA && staminaCountdownSeconds > 0) {
                            String.format(
                                Locale.US,
                                "%02d:%02d",
                                staminaCountdownSeconds / 60,
                                staminaCountdownSeconds % 60
                            )
                        } else null,
                        tint = if (effectiveStamina <= 3) MaterialTheme.colorScheme.error else JadeEmerald,
                        onClick = onOpenStamina,
                        modifier = Modifier.testTag("hud_stamina_chip")
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("hud_settings_button")
                    ) {
                        Icon(
                            Icons.Filled.Settings,
                            contentDescription = Str.pick(lang, "设置", "Settings"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Quick bar: Missions, Explorer Pass, Recharge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HudActionPill(
                    label = Str.pick(lang, "任务", "Missions"),
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    badgeCount = claimableMissions,
                    onClick = onOpenMissions,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hud_missions_button")
                )
                HudActionPill(
                    label = Str.pick(lang, "通行证", "Pass"),
                    icon = Icons.Filled.CardMembership,
                    badgeCount = claimablePass,
                    onClick = onOpenPass,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hud_pass_button")
                )
                HudActionPill(
                    label = Str.pick(lang, "充值/体力", "Top-Up"),
                    icon = Icons.Filled.AddCard,
                    badgeCount = 0,
                    onClick = onOpenRecharge,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hud_recharge_button")
                )
            }
        }
    }
}

@Composable
private fun CurrencyChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
    subValue: String? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (subValue != null) {
                    Text(
                        text = subValue,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun HudActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(36.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge { Text("$badgeCount") }
                }
            }
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun MissionsDialog(
    profile: PlayerProfile,
    bioCount: Int,
    lang: AppLanguage,
    isBusy: Boolean,
    onClaim: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Str.pick(lang, "勘探任务栏", "Expedition Missions"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = onDismiss) {
                        Text(Str.pick(lang, "关闭", "Close"))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(420.dp)
                ) {
                    items(FossilCatalog.missions, key = { it.id }) { m ->
                        val claimed = profile.claimedMissionIds.contains(m.id)
                        val progress = m.progressProvider(profile, bioCount).coerceAtMost(m.target)
                        val ready = !claimed && progress >= m.target
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                                    Text(m.title(lang), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "$progress / ${m.target}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (progress >= m.target) JadeEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    m.desc(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { progress.toFloat() / m.target.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "+${m.rewardXp} XP  •  +${m.rewardGold}G  •  +${m.rewardDiamonds}💎",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Button(
                                        onClick = { onClaim(m.id) },
                                        enabled = ready && !isBusy,
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            when {
                                                claimed -> Str.pick(lang, "已领取", "Claimed")
                                                ready -> Str.pick(lang, "领取奖励", "Claim")
                                                else -> Str.pick(lang, "进行中", "In Progress")
                                            }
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
}

@Composable
fun ExplorerPassDialog(
    profile: PlayerProfile,
    lang: AppLanguage,
    isBusy: Boolean,
    onUnlockPremium: () -> Unit,
    onClaimTier: (tier: Int, isPremiumRow: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val currentTier = (profile.passXp / 100L).toInt().coerceIn(0, 10)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Str.pick(lang, "古生物学家通行证", "Explorer Pass"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = onDismiss) {
                        Text(Str.pick(lang, "关闭", "Close"))
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Str.pick(lang, "通行证等级 $currentTier / 10", "Pass Tier $currentTier / 10"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Pass XP: ${profile.passXp}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (profile.passXp % 100L) / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        if (!profile.passPremium) {
                            Button(
                                onClick = onUnlockPremium,
                                enabled = !isBusy && profile.diamonds >= 120L,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    Str.pick(
                                        lang,
                                        "120 钻石解锁典藏通行证",
                                        "Unlock Premium Pass (120 💎)"
                                    )
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = JadeEmerald, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    Str.pick(lang, "典藏通行证已激活", "Premium Pass Active"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = JadeEmerald
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(FossilCatalog.passTiers, key = { it.tier }) { tier ->
                        val unlocked = profile.passXp >= tier.requiredPassXp
                        val freeClaimed = profile.claimedPassTiers.contains("free_${tier.tier}")
                        val premClaimed = profile.claimedPassTiers.contains("prem_${tier.tier}")

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Tier ${tier.tier} (${tier.requiredPassXp} Pass XP)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onClaimTier(tier.tier, false) },
                                        enabled = unlocked && !freeClaimed && !isBusy,
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary
                                        )
                                    ) {
                                        Text(
                                            text = if (freeClaimed) Str.pick(lang, "免费已领", "Claimed")
                                            else "${Str.pick(lang, "免费", "Free")}: ${if (lang == AppLanguage.ZH) tier.freeLabelZh else tier.freeLabelEn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Button(
                                        onClick = { onClaimTier(tier.tier, true) },
                                        enabled = unlocked && profile.passPremium && !premClaimed && !isBusy,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (!profile.passPremium) {
                                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = if (premClaimed) Str.pick(lang, "典藏已领", "Claimed")
                                            else if (lang == AppLanguage.ZH) tier.premLabelZh else tier.premLabelEn,
                                            style = MaterialTheme.typography.labelSmall,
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
}

@Composable
fun RechargeDialog(
    profile: PlayerProfile,
    effectiveStamina: Int,
    staminaCountdownSeconds: Int,
    initialShowStaminaTab: Boolean,
    lang: AppLanguage,
    isBusy: Boolean,
    onRecharge: (Int) -> Unit,
    onBuyStaminaPack: (StaminaPack) -> Unit,
    onDismiss: () -> Unit
) {
    var showStaminaTab by remember(initialShowStaminaTab) { mutableStateOf(initialShowStaminaTab) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Str.pick(lang, "科研基金与体力补给", "Diamonds & Stamina"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = onDismiss) {
                        Text(Str.pick(lang, "关闭", "Close"))
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !showStaminaTab,
                        onClick = { showStaminaTab = false },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) {
                        Text(Str.pick(lang, "钻石充值", "Diamonds"))
                    }
                    SegmentedButton(
                        selected = showStaminaTab,
                        onClick = { showStaminaTab = true },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("dialog_stamina_tab")
                    ) {
                        Text(Str.pick(lang, "体力补给包", "Stamina Packs"))
                    }
                }

                if (!showStaminaTab) {
                    Text(
                        text = Str.pick(
                            lang,
                            "当前拥有 ${profile.diamonds} 💎（游戏内虚拟补给演示，点击即可模拟入账）",
                            "Balance: ${profile.diamonds} 💎 (Virtual grant simulation for gear, pass & stamina)"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(Str.pick(lang, "每日学术资助补给", "Daily Research Stipend"), style = MaterialTheme.typography.titleMedium)
                                Text("+15 💎", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            }
                            Button(onClick = { onRecharge(15) }, enabled = !isBusy) {
                                Text(Str.pick(lang, "免费领取", "Claim"))
                            }
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(280.dp)
                    ) {
                        items(FossilCatalog.rechargePacks, key = { it.id }) { pack ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(pack.title(lang), style = MaterialTheme.typography.titleMedium)
                                            Spacer(Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    pack.tag(lang),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(pack.subtitle(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("+${pack.diamonds} 💎", style = MaterialTheme.typography.titleMedium, color = FossilTeal)
                                    }
                                    Button(onClick = { onRecharge(pack.diamonds) }, enabled = !isBusy) {
                                        Text(pack.displayCost, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(Str.pick(lang, "当前勘探体力", "Current Stamina"), style = MaterialTheme.typography.titleMedium)
                                Text("$effectiveStamina / $MAX_STAMINA ⚡", style = MaterialTheme.typography.titleMedium, color = JadeEmerald)
                            }
                            Text(
                                text = if (effectiveStamina >= MAX_STAMINA) {
                                    Str.pick(lang, "体力已满（上限 30，每30分钟自动恢复1点）", "Full stamina (Max 30, +1 every 30 minutes)")
                                } else {
                                    val min = staminaCountdownSeconds / 60
                                    val sec = staminaCountdownSeconds % 60
                                    Str.pick(
                                        lang,
                                        "距下次恢复 +1 点还有 ${min}分${sec}秒（每30分钟+1）",
                                        "Next +1 stamina in ${min}m ${sec}s (1 per 30 min)"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FossilCatalog.staminaPacks.forEach { pack ->
                        val canBuy = profile.diamonds >= pack.priceDiamonds && effectiveStamina < MAX_STAMINA
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pack.title(lang), style = MaterialTheme.typography.titleMedium)
                                    Text(pack.desc(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = { onBuyStaminaPack(pack) },
                                    enabled = canBuy && !isBusy,
                                    modifier = Modifier.testTag("buy_${pack.id}")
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
}
