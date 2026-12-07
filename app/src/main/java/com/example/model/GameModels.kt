package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val MAX_STAMINA = 30
const val STAMINA_REGEN_MS = 30L * 60L * 1000L // 30 minutes per stamina point
const val TOOL_SCRAP_WEAR_THRESHOLD = 75 // > 75% wear breaks and consumes the tool
const val AUCTION_UNLOCK_LEVEL = 4L

enum class AppLanguage(val code: String) {
    ZH("zh"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ZH
    }
}

enum class MusicTheme(val id: String, val zh: String, val en: String) {
    OFF("off", "静音关闭", "Muted"),
    PALEOZOIC_STRATA("paleozoic", "古生代岩层", "Paleozoic Strata"),
    AMBER_EXPEDITION("amber", "琥珀探险家", "Amber Expedition"),
    ABYSSAL_RELIC("abyssal", "深海遗迹", "Abyssal Relic");

    companion object {
        fun fromId(id: String?): MusicTheme = entries.firstOrNull { it.id == id } ?: PALEOZOIC_STRATA
    }
}

enum class SfxStyle(val id: String, val zh: String, val en: String) {
    MUTED("muted", "关闭音效", "Muted"),
    ROCK_CHISEL("chisel", "写实凿石", "Rock & Chisel"),
    ARCADE_CHIME("arcade", "清脆音律", "Arcade Chime"),
    MUSEUM_TACTILE("museum", "沉稳博物", "Museum Tactile");

    companion object {
        fun fromId(id: String?): SfxStyle = entries.firstOrNull { it.id == id } ?: ROCK_CHISEL
    }
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.ZH,
    val musicTheme: MusicTheme = MusicTheme.PALEOZOIC_STRATA,
    val musicVolume: Float = 0.65f,
    val sfxStyle: SfxStyle = SfxStyle.ROCK_CHISEL,
    val darkTheme: Boolean = true
)

enum class Rarity(
    val zh: String,
    val en: String,
    val color: Color,
    val xpMult: Double,
    val valueMult: Double
) {
    COMMON("普通", "Common", RarityCommon, 1.0, 1.0),
    UNCOMMON("精良", "Uncommon", RarityUncommon, 1.6, 1.8),
    RARE("稀有", "Rare", RarityRare, 2.8, 3.4),
    EPIC("史诗", "Epic", RarityEpic, 5.0, 6.8),
    MYTHIC("传说", "Mythic", RarityMythic, 10.0, 15.0);

    companion object {
        fun safeValueOf(raw: String?): Rarity =
            entries.firstOrNull { it.name == raw } ?: COMMON
    }
}

enum class TaxonClade(val zh: String, val en: String, val order: Int) {
    EDIACARAN("埃迪卡拉基干生物", "Ediacaran Stem Metazoans", 0),
    CAMBRIAN_ARTHROPODA("寒武纪节肢与叶足动物", "Cambrian Arthropods & Lobopodians", 1),
    PALEOZOIC_BENTHOS("古生代底栖群落", "Paleozoic Benthic Fauna", 2),
    CEPHALOPODA("头足纲 · 菊石亚纲", "Cephalopoda · Ammonoidea", 3),
    CHONDRICHTHYES("软骨鱼纲 · 古鲨类", "Chondrichthyes · Ancient Sharks", 4),
    MESOZOIC_VERTEBRATES("中生代脊椎动物与古鸟", "Mesozoic Vertebrates & Early Birds", 5)
}

enum class FossilArtType {
    BRACHIOPOD,
    CRINOID,
    BRYOZOAN,
    FUSULINID,
    CORAL,
    AMMONITE_ORNATE,
    AMMONITE_RIBBED,
    AMMONITE_SPINY,
    PETALODUS_TOOTH,
    HELICOPRION_WHORL,
    DICKINSONIA,
    CHARNIA,
    SPRIGGINA,
    TRIBRACHIDIUM,
    KIMBERELLA,
    ANOMALOCARIS,
    HALLUCIGENIA,
    TRILOBITE_SOFT,
    EARLY_FISH,
    OPABINIA,
    WIWAXIA,
    PIKAIA,
    HORSESHOE_CRAB,
    DRAGONFLY,
    PTEROSAUR,
    ARCHAEOPTERYX,
    DINOSAUR_FEATHERED,
    CONFUCIUSORNIS
}

enum class StratumHardness(
    val zh: String,
    val en: String,
    val swipesRequired: Int,
    val baseWearPct: Int
) {
    SOFT("疏松页岩 (易)", "Soft Shale (Easy)", 5, 12),
    MEDIUM("中硬泥灰岩 (适中)", "Marlstone (Moderate)", 7, 17),
    HARD("致密灰岩 (较难)", "Dense Limestone (Hard)", 9, 23),
    VERY_HARD("坚硬硅磷结核 (极难)", "Phosphatic Chert (Extreme)", 12, 29)
}

data class StratumSpot(
    val spotId: String,
    val labelZh: String,
    val labelEn: String,
    val relX: Float,
    val relY: Float,
    val fossilChance: Double,
    val completenessBonus: Int
)

data class StratumLayer(
    val id: String,
    val siteId: String,
    val nameZh: String,
    val nameEn: String,
    val rockTypeZh: String,
    val rockTypeEn: String,
    val hardness: StratumHardness,
    val colorTopHex: Long,
    val colorBottomHex: Long,
    val featuredSpeciesIds: List<String>,
    val rareBoost: Double,
    val spots: List<StratumSpot>
)

data class FossilSpecies(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val latinName: String,
    val siteId: String,
    val clade: TaxonClade,
    val eraZh: String,
    val eraEn: String,
    val rarity: Rarity,
    val weight: Double,
    val minSizeCm: Double,
    val maxSizeCm: Double,
    val baseValue: Int,
    val baseXp: Int,
    val artType: FossilArtType,
    val notesZh: String,
    val notesEn: String,
    val ammonite: Boolean = false
)

data class DigSite(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val formationZh: String,
    val formationEn: String,
    val eraZh: String,
    val eraEn: String,
    val locationZh: String,
    val locationEn: String,
    val latitude: Double,
    val longitude: Double,
    val ageMa: Int,
    val requiredLevel: Int,
    val accentColorHex: Long,
    val descriptionZh: String,
    val descriptionEn: String
)

enum class ToolCategory { DIG, PREP }

data class GearItem(
    val id: String,
    val category: ToolCategory,
    val nameZh: String,
    val nameEn: String,
    val descZh: String,
    val descEn: String,
    val priceGold: Int,
    val priceDiamonds: Int,
    val completenessFloorBoost: Int,
    val rareLuckMultiplier: Double,
    val wearResistance: Double,
    val prepValueBonusPct: Int,
    val prepCompletenessBoost: Int
)

data class ExcavatedCandidate(
    val species: FossilSpecies,
    val site: DigSite,
    val layer: StratumLayer,
    val completeness: Int,
    val sizeCm: Double,
    val xpReward: Int,
    val sellValue: Int
)

sealed interface ExcavationOutcome {
    data class FossilFound(
        val candidate: ExcavatedCandidate,
        val wearAdded: Int,
        val currentWear: Int,
        val brokenToolId: String?
    ) : ExcavationOutcome

    data class EmptyMatrix(
        val site: DigSite,
        val layer: StratumLayer,
        val xpReward: Int,
        val pebbleGold: Int,
        val wearAdded: Int,
        val currentWear: Int,
        val brokenToolId: String?
    ) : ExcavationOutcome
}

data class StaminaPack(
    val id: String,
    val titleZh: String,
    val titleEn: String,
    val descZh: String,
    val descEn: String,
    val staminaAmount: Int,
    val fullRestore: Boolean,
    val priceDiamonds: Int
)

data class MuseumAuctionLot(
    val lotId: String,
    val species: FossilSpecies,
    val site: DigSite,
    val completeness: Int,
    val sizeCm: Double,
    val prepared: Boolean,
    val startingBid: Int,
    val buyoutPrice: Int
)

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    val userId: String = "",
    val displayName: String = "Paleontologist",
    val registered: Boolean = false,
    val level: Long = 1L,
    val xp: Long = 0L,
    val gold: Long = 200L,
    val diamonds: Long = 25L,
    val stamina: Long = 30L,
    val lastStaminaSyncMs: Long = 0L,
    val equippedDigToolId: String = "rusty_pick",
    val equippedPrepToolId: String = "none",
    val ownedToolIds: List<String> = listOf("rusty_pick"),
    val toolWearMap: Map<String, Long> = mapOf("rusty_pick" to 0L),
    val prepLabUnlocked: Boolean = false,
    val passXp: Long = 0L,
    val passPremium: Boolean = false,
    val claimedPassTiers: List<String> = emptyList(),
    val claimedMissionIds: List<String> = emptyList(),
    val totalExcavations: Long = 0L,
    val totalPrepared: Long = 0L,
    val totalSold: Long = 0L,
    val totalAuctionsSold: Long = 0L,
    val ammoniteFoundCount: Long = 0L,
    val rareOrAboveFoundCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CollectedFossil(
    @DocumentId val id: String = "",
    val userId: String = "",
    val speciesId: String = "",
    val siteId: String = "",
    val rarity: String = Rarity.COMMON.name,
    val completeness: Long = 50L,
    val sizeCm: Double = 5.0,
    val prepared: Boolean = false,
    val prepBonusPct: Long = 0L,
    val sellValue: Long = 20L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DiscoveredSpecies(
    @DocumentId val id: String = "",
    val userId: String = "",
    val speciesId: String = "",
    val firstSiteId: String = "",
    val maxSizeCm: Double = 5.0,
    val bestCompleteness: Long = 50L,
    val discoveredCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MissionDef(
    val id: String,
    val titleZh: String,
    val titleEn: String,
    val descZh: String,
    val descEn: String,
    val target: Int,
    val rewardXp: Int,
    val rewardGold: Int,
    val rewardDiamonds: Int,
    val rewardPassXp: Int,
    val progressProvider: (PlayerProfile, Int) -> Int
)

data class PassTierDef(
    val tier: Int,
    val requiredPassXp: Int,
    val freeLabelZh: String,
    val freeLabelEn: String,
    val freeGold: Int,
    val freeDiamonds: Int,
    val premLabelZh: String,
    val premLabelEn: String,
    val premGold: Int,
    val premDiamonds: Int
)

data class RechargePack(
    val id: String,
    val titleZh: String,
    val titleEn: String,
    val subtitleZh: String,
    val subtitleEn: String,
    val diamonds: Int,
    val tagZh: String,
    val tagEn: String,
    val displayCost: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
