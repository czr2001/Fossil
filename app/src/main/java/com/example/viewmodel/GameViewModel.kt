package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundCue
import com.example.audio.SoundEngine
import com.example.data.FossilRepository
import com.example.data.SettingsManager
import com.example.i18n.Str
import com.example.i18n.name
import com.example.model.AUCTION_UNLOCK_LEVEL
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.CollectedFossil
import com.example.model.DigSite
import com.example.model.DiscoveredSpecies
import com.example.model.ExcavationOutcome
import com.example.model.FossilCatalog
import com.example.model.FossilSpecies
import com.example.model.MAX_STAMINA
import com.example.model.MuseumAuctionLot
import com.example.model.MusicTheme
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.STAMINA_REGEN_MS
import com.example.model.SfxStyle
import com.example.model.StaminaPack
import com.example.model.StratumLayer
import com.example.model.StratumSpot
import com.example.model.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToLong
import kotlin.random.Random

enum class MainTab {
    MAP, COLLECTION, SHOP, PREP_LAB, AUCTION, BIO_TREE
}

sealed interface MapStage {
    data object Globe : MapStage
    data class Transition(val site: DigSite) : MapStage
    data class StrataSite(val site: DigSite, val selectedLayerIndex: Int = 0) : MapStage
    data class HammerDig(
        val site: DigSite,
        val layerIndex: Int,
        val layer: StratumLayer,
        val spot: StratumSpot,
        val strikesDone: Int,
        val strikesRequired: Int
    ) : MapStage
}

data class ConsignmentAuction(
    val fossil: CollectedFossil,
    val species: FossilSpecies,
    val currentBidGold: Long,
    val bidderZh: String,
    val bidderEn: String,
    val secondsLeft: Int,
    val bidCount: Int,
    val finished: Boolean
)

class GameViewModel(
    private val repository: FossilRepository,
    private val settingsManager: SettingsManager,
    val soundEngine: SoundEngine,
    private val currentUserId: String
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsManager.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val profileState: StateFlow<UiState<PlayerProfile?>> = repository.observePlayerProfile(currentUserId)
        .map<PlayerProfile?, UiState<PlayerProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val fossilsState: StateFlow<UiState<List<CollectedFossil>>> = repository.observeCollectedFossils(currentUserId)
        .map<List<CollectedFossil>, UiState<List<CollectedFossil>>> { list ->
            UiState.Success(list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) })
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing fossils", root)
            emit(UiState.Error(root.message ?: "Failed to load fossils"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bioTreeState: StateFlow<UiState<List<DiscoveredSpecies>>> = repository.observeBioTree(currentUserId)
        .map<List<DiscoveredSpecies>, UiState<List<DiscoveredSpecies>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing bio_tree", root)
            emit(UiState.Error(root.message ?: "Failed to load bio tree"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedTab = MutableStateFlow(MainTab.MAP)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedSiteId = MutableStateFlow("backyard_quarry")
    val selectedSiteId: StateFlow<String> = _selectedSiteId.asStateFlow()

    private val _mapStage = MutableStateFlow<MapStage>(MapStage.Globe)
    val mapStage: StateFlow<MapStage> = _mapStage.asStateFlow()

    private val _pendingOutcome = MutableStateFlow<ExcavationOutcome?>(null)
    val pendingOutcome: StateFlow<ExcavationOutcome?> = _pendingOutcome.asStateFlow()

    private val _effectiveStamina = MutableStateFlow(MAX_STAMINA)
    val effectiveStamina: StateFlow<Int> = _effectiveStamina.asStateFlow()

    private val _staminaCountdownSeconds = MutableStateFlow(0)
    val staminaCountdownSeconds: StateFlow<Int> = _staminaCountdownSeconds.asStateFlow()

    private val _museumLots = MutableStateFlow<List<MuseumAuctionLot>>(emptyList())
    val museumLots: StateFlow<List<MuseumAuctionLot>> = _museumLots.asStateFlow()

    private val _consignmentAuction = MutableStateFlow<ConsignmentAuction?>(null)
    val consignmentAuction: StateFlow<ConsignmentAuction?> = _consignmentAuction.asStateFlow()

    private val _pendingGoToPrepLab = MutableStateFlow(false)

    private val _prepTargetFossilId = MutableStateFlow<String?>(null)
    val prepTargetFossilId: StateFlow<String?> = _prepTargetFossilId.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private var transitionJob: Job? = null
    private var auctionTimerJob: Job? = null
    private var lastSyncedTimestampMs: Long = 0L

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.updateSettings(s.musicTheme, s.musicVolume, s.sfxStyle)
            }
        }

        // Stamina live regen ticker (1 point per 30 minutes, max 30)
        viewModelScope.launch {
            while (true) {
                val p = (profileState.value as? UiState.Success)?.data
                if (p != null) {
                    if (_museumLots.value.isEmpty()) {
                        _museumLots.value = FossilCatalog.generateMuseumAuctionLots(p.level)
                    }
                    updateStaminaTicker(p)
                }
                delay(1000L)
            }
        }
    }

    private suspend fun updateStaminaTicker(profile: PlayerProfile) {
        val baseStam = profile.stamina.toInt().coerceIn(0, MAX_STAMINA)
        if (baseStam >= MAX_STAMINA) {
            _effectiveStamina.value = MAX_STAMINA
            _staminaCountdownSeconds.value = 0
            return
        }
        val now = System.currentTimeMillis()
        val syncMs = if (profile.lastStaminaSyncMs > 0L) profile.lastStaminaSyncMs else now
        val elapsed = (now - syncMs).coerceAtLeast(0L)
        val recovered = (elapsed / STAMINA_REGEN_MS).toInt()
        val effective = (baseStam + recovered).coerceAtMost(MAX_STAMINA)
        _effectiveStamina.value = effective

        if (effective >= MAX_STAMINA) {
            _staminaCountdownSeconds.value = 0
        } else {
            val remMs = STAMINA_REGEN_MS - (elapsed % STAMINA_REGEN_MS)
            _staminaCountdownSeconds.value = ((remMs / 1000L).toInt()).coerceAtLeast(1)
        }

        if (recovered > 0 && now - lastSyncedTimestampMs > 5000L) {
            lastSyncedTimestampMs = now
            val newSyncMs = if (effective >= MAX_STAMINA) now else syncMs + recovered * STAMINA_REGEN_MS
            repository.syncStamina(effective, newSyncMs)
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun focusSiteOnGlobe(siteId: String) {
        _selectedSiteId.value = siteId
    }

    fun backToGlobe() {
        transitionJob?.cancel()
        _mapStage.value = MapStage.Globe
    }

    fun enterSiteExpedition(site: DigSite, profile: PlayerProfile) {
        val lang = settings.value.language
        if (profile.level < site.requiredLevel) {
            _statusBanner.value = Str.pick(
                lang,
                "需要达到 Lv.${site.requiredLevel} 才能解锁 ${site.nameZh}",
                "Reach Lv.${site.requiredLevel} to unlock ${site.nameEn}"
            )
            return
        }
        _selectedSiteId.value = site.id
        transitionJob?.cancel()
        _mapStage.value = MapStage.Transition(site)
        soundEngine.playSfx(SoundCue.TAP_ROCK)
        transitionJob = viewModelScope.launch {
            delay(1300L)
            if (_mapStage.value is MapStage.Transition) {
                _mapStage.value = MapStage.StrataSite(site, 0)
            }
        }
    }

    fun skipTransition() {
        val current = _mapStage.value
        if (current is MapStage.Transition) {
            transitionJob?.cancel()
            _mapStage.value = MapStage.StrataSite(current.site, 0)
        }
    }

    fun selectStratumLayer(index: Int) {
        val current = _mapStage.value
        if (current is MapStage.StrataSite) {
            _mapStage.value = current.copy(selectedLayerIndex = index)
        }
    }

    fun startSpotDigging(
        site: DigSite,
        layerIndex: Int,
        layer: StratumLayer,
        spot: StratumSpot,
        profile: PlayerProfile
    ) {
        if (_isBusy.value || _pendingOutcome.value != null) return
        val lang = settings.value.language

        val digToolId = profile.equippedDigToolId
        val hasValidDigTool = digToolId != "none" &&
            profile.ownedToolIds.contains(digToolId) &&
            FossilCatalog.gearById.containsKey(digToolId)
        if (!hasValidDigTool) {
            _statusBanner.value = Str.pick(
                lang,
                "挖掘工具已报废或未装备，请前往商店购买挖掘工具！",
                "Your digging tool broke or is unequipped. Visit the Shop to buy a new one!"
            )
            return
        }

        val currentStam = _effectiveStamina.value
        if (currentStam < 1) {
            _statusBanner.value = Str.pick(
                lang,
                "体力不足（每30分钟恢复1点，可在顶部用钻石补充体力包）",
                "Out of stamina (+1 every 30 min, or top up via Diamond Stamina Packs)"
            )
            return
        }

        viewModelScope.launch {
            _isBusy.value = true
            val syncMs = if (profile.lastStaminaSyncMs > 0L) profile.lastStaminaSyncMs else System.currentTimeMillis()
            val res = repository.consumeStaminaOnSpotStart(currentStam, syncMs)
            _isBusy.value = false
            res.onSuccess { (newStam, _) ->
                _effectiveStamina.value = newStam.toInt()
                soundEngine.playSfx(SoundCue.TAP_ROCK)
                _mapStage.value = MapStage.HammerDig(
                    site = site,
                    layerIndex = layerIndex,
                    layer = layer,
                    spot = spot,
                    strikesDone = 0,
                    strikesRequired = layer.hardness.swipesRequired
                )
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun cancelHammerDig() {
        val stage = _mapStage.value
        if (stage is MapStage.HammerDig) {
            _mapStage.value = MapStage.StrataSite(stage.site, stage.layerIndex)
        }
    }

    fun performHammerStrike(profile: PlayerProfile) {
        val stage = _mapStage.value
        if (stage !is MapStage.HammerDig || _pendingOutcome.value != null || _isBusy.value) return

        soundEngine.playSfx(SoundCue.TAP_ROCK)
        val nextDone = stage.strikesDone + 1
        if (nextDone < stage.strikesRequired) {
            _mapStage.value = stage.copy(strikesDone = nextDone)
            return
        }

        val digTool = FossilCatalog.gearById[profile.equippedDigToolId] ?: FossilCatalog.gearList.first()
        val currentWear = (profile.toolWearMap[digTool.id] ?: 0L).toInt().coerceIn(0, 100)
        val outcome = FossilCatalog.rollStratumExcavation(
            site = stage.site,
            layer = stage.layer,
            spot = stage.spot,
            digTool = digTool,
            currentWear = currentWear
        )

        _pendingOutcome.value = outcome
        _mapStage.value = MapStage.StrataSite(stage.site, stage.layerIndex)

        when (outcome) {
            is ExcavationOutcome.FossilFound -> {
                when (outcome.candidate.species.rarity) {
                    Rarity.MYTHIC, Rarity.EPIC -> soundEngine.playSfx(SoundCue.DISCOVER_MYTHIC)
                    Rarity.RARE -> soundEngine.playSfx(SoundCue.DISCOVER_RARE)
                    else -> soundEngine.playSfx(SoundCue.DISCOVER_COMMON)
                }
            }
            is ExcavationOutcome.EmptyMatrix -> {
                soundEngine.playSfx(SoundCue.TAP_ROCK)
            }
        }
    }

    fun resolveOutcome(
        profile: PlayerProfile,
        bioEntries: List<DiscoveredSpecies>,
        keepInCollection: Boolean,
        goToPrepLab: Boolean = false
    ) {
        val outcome = _pendingOutcome.value ?: return
        if (_isBusy.value) return
        val lang = settings.value.language
        val existingBio = if (outcome is ExcavationOutcome.FossilFound) {
            bioEntries.firstOrNull { it.speciesId == outcome.candidate.species.id }
        } else null
        val prevLevel = profile.level

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.resolveExcavationOutcome(profile, outcome, keepInCollection, existingBio)
            _isBusy.value = false
            res.onSuccess {
                _pendingOutcome.value = null
                val brokenId = when (outcome) {
                    is ExcavationOutcome.FossilFound -> outcome.brokenToolId
                    is ExcavationOutcome.EmptyMatrix -> outcome.brokenToolId
                }
                if (brokenId != null) {
                    val toolName = FossilCatalog.gearById[brokenId]?.name(lang) ?: brokenId
                    _statusBanner.value = Str.pick(
                        lang,
                        "「$toolName」磨损已超过 75% 并报废！请前往商店重新购买。",
                        "$toolName exceeded 75% wear and shattered! Buy a replacement in the Shop."
                    )
                }

                when (outcome) {
                    is ExcavationOutcome.FossilFound -> {
                        if (!keepInCollection) {
                            soundEngine.playSfx(SoundCue.COIN_GAIN)
                        }
                        val newLevel = FossilCatalog.calculateLevelFromXp(profile.xp + outcome.candidate.xpReward.toLong())
                        if (newLevel > prevLevel) {
                            soundEngine.playSfx(SoundCue.LEVEL_UP)
                        }
                        if (goToPrepLab && profile.prepLabUnlocked) {
                            _pendingGoToPrepLab.value = true
                            _selectedTab.value = MainTab.PREP_LAB
                        }
                    }
                    is ExcavationOutcome.EmptyMatrix -> {
                        soundEngine.playSfx(SoundCue.COIN_GAIN)
                    }
                }
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    // ---- Auction House ----

    fun refreshMuseumLots(playerLevel: Long) {
        _museumLots.value = FossilCatalog.generateMuseumAuctionLots(playerLevel)
        soundEngine.playSfx(SoundCue.TAP_ROCK)
    }

    fun startConsignmentAuction(fossil: CollectedFossil) {
        val species = FossilCatalog.speciesById[fossil.speciesId] ?: return
        auctionTimerJob?.cancel()
        val openingBid = (fossil.sellValue * 1.15).roundToLong().coerceAtLeast(fossil.sellValue + 5L)
        _consignmentAuction.value = ConsignmentAuction(
            fossil = fossil,
            species = species,
            currentBidGold = openingBid,
            bidderZh = "自然史收藏家学会",
            bidderEn = "Natural History Guild",
            secondsLeft = 10,
            bidCount = 1,
            finished = false
        )
        soundEngine.playSfx(SoundCue.TAP_ROCK)

        val bidders = listOf(
            "慕尼黑古生物研究所" to "Munich Paleo Institute",
            "伦敦自然博物基金会" to "London Geo-Museum Trust",
            "南京地质古生物学会" to "Nanjing Paleo Foundation",
            "史密森尼标本馆藏部" to "Smithsonian Specimen Desk",
            "东京化石特展策展人" to "Tokyo Fossil Curator"
        )

        auctionTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _consignmentAuction.value ?: break
                if (cur.finished) break
                val nextSec = cur.secondsLeft - 1
                val shouldRaise = nextSec > 0 && (nextSec % 2 == 0 || Random.nextDouble() < 0.55)
                val nextBid = if (shouldRaise) {
                    val bump = (cur.fossil.sellValue * Random.nextDouble(0.08, 0.22)).roundToLong().coerceAtLeast(8L)
                    cur.currentBidGold + bump
                } else {
                    cur.currentBidGold
                }
                val bidder = if (shouldRaise) bidders.random() else (cur.bidderZh to cur.bidderEn)
                if (shouldRaise) {
                    soundEngine.playSfx(SoundCue.COIN_GAIN)
                }
                _consignmentAuction.value = cur.copy(
                    currentBidGold = nextBid,
                    bidderZh = bidder.first,
                    bidderEn = bidder.second,
                    secondsLeft = nextSec.coerceAtLeast(0),
                    bidCount = cur.bidCount + if (shouldRaise) 1 else 0,
                    finished = nextSec <= 0
                )
                if (nextSec <= 0) break
            }
        }
    }

    fun settleConsignmentAuction(profile: PlayerProfile) {
        val auction = _consignmentAuction.value ?: return
        if (_isBusy.value) return
        auctionTimerJob?.cancel()
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.sellFossilViaAuction(profile, auction.fossil, auction.currentBidGold)
            _isBusy.value = false
            res.onSuccess {
                soundEngine.playSfx(SoundCue.LEVEL_UP)
                _consignmentAuction.value = null
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun cancelConsignmentAuction() {
        auctionTimerJob?.cancel()
        _consignmentAuction.value = null
    }

    fun buyMuseumAuctionLot(
        profile: PlayerProfile,
        lot: MuseumAuctionLot,
        bioEntries: List<DiscoveredSpecies>,
        buyout: Boolean
    ) {
        if (_isBusy.value) return
        val lang = settings.value.language
        if (profile.level < AUCTION_UNLOCK_LEVEL) return
        val finalPrice = if (buyout) {
            lot.buyoutPrice.toLong()
        } else {
            ((lot.startingBid + lot.buyoutPrice) / 2).toLong()
        }
        if (profile.gold < finalPrice) {
            _statusBanner.value = Str.pick(lang, "金币不足以完成拍买！", "Not enough Gold for this auction lot!")
            return
        }
        val existingBio = bioEntries.firstOrNull { it.speciesId == lot.species.id }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.buyMuseumAuctionLot(profile, lot, finalPrice, existingBio)
            _isBusy.value = false
            res.onSuccess {
                soundEngine.playSfx(SoundCue.DISCOVER_RARE)
                _museumLots.value = _museumLots.value.filterNot { it.lotId == lot.lotId }
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun registerProfile(displayName: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createOrRegisterProfile(displayName)
            _isBusy.value = false
            res.onFailure { _statusBanner.value = it.localizedMessage }
            res.onSuccess { soundEngine.playSfx(SoundCue.LEVEL_UP) }
        }
    }

    fun selectPrepFossil(fossilId: String?) {
        _prepTargetFossilId.value = fossilId
    }

    fun autoSelectLatestUnpreparedIfNeeded(fossils: List<CollectedFossil>) {
        if (_pendingGoToPrepLab.value) {
            val latest = fossils.firstOrNull { !it.prepared }
            if (latest != null) {
                _prepTargetFossilId.value = latest.id
                _pendingGoToPrepLab.value = false
            }
        }
    }

    fun completePreparation(profile: PlayerProfile, fossil: CollectedFossil) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.prepareFossil(profile, fossil)
            _isBusy.value = false
            res.onSuccess {
                soundEngine.playSfx(SoundCue.DISCOVER_RARE)
                _prepTargetFossilId.value = null
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun sellCollectedFossil(profile: PlayerProfile, fossil: CollectedFossil) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.sellCollectedFossil(profile, fossil)
            _isBusy.value = false
            res.onSuccess {
                soundEngine.playSfx(SoundCue.COIN_GAIN)
                if (_prepTargetFossilId.value == fossil.id) {
                    _prepTargetFossilId.value = null
                }
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun buyOrEquipGear(profile: PlayerProfile, gearId: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.buyOrEquipGear(profile, gearId)
            _isBusy.value = false
            res.onSuccess {
                soundEngine.playSfx(SoundCue.COIN_GAIN)
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun buyStaminaPack(profile: PlayerProfile, pack: StaminaPack) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val syncMs = if (profile.lastStaminaSyncMs > 0L) profile.lastStaminaSyncMs else System.currentTimeMillis()
            val res = repository.buyStaminaPack(profile, pack, _effectiveStamina.value, syncMs)
            _isBusy.value = false
            res.onSuccess {
                soundEngine.playSfx(SoundCue.LEVEL_UP)
                val updated = if (pack.fullRestore) MAX_STAMINA
                else (_effectiveStamina.value + pack.staminaAmount).coerceAtMost(MAX_STAMINA)
                _effectiveStamina.value = updated
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun claimMission(profile: PlayerProfile, missionId: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.claimMission(profile, missionId)
            _isBusy.value = false
            res.onSuccess {
                soundEngine.playSfx(SoundCue.LEVEL_UP)
            }.onFailure {
                _statusBanner.value = it.localizedMessage
            }
        }
    }

    fun unlockPrepLab(profile: PlayerProfile) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.unlockPrepLabIfEligible(profile)
            _isBusy.value = false
            res.onSuccess { soundEngine.playSfx(SoundCue.LEVEL_UP) }
            res.onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun claimPassReward(profile: PlayerProfile, tier: Int, isPremiumRow: Boolean) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.claimPassReward(profile, tier, isPremiumRow)
            _isBusy.value = false
            res.onSuccess { soundEngine.playSfx(SoundCue.COIN_GAIN) }
            res.onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun unlockPremiumPass(profile: PlayerProfile) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.unlockPremiumPass(profile)
            _isBusy.value = false
            res.onSuccess { soundEngine.playSfx(SoundCue.LEVEL_UP) }
            res.onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun rechargeDiamonds(profile: PlayerProfile, diamonds: Int) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addDiamonds(profile, diamonds)
            _isBusy.value = false
            res.onSuccess { soundEngine.playSfx(SoundCue.DISCOVER_RARE) }
            res.onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { settingsManager.setLanguage(lang) }
    }

    fun setMusicTheme(theme: MusicTheme) {
        viewModelScope.launch { settingsManager.setMusicTheme(theme) }
    }

    fun setMusicVolume(volume: Float) {
        viewModelScope.launch { settingsManager.setMusicVolume(volume) }
    }

    fun setSfxStyle(style: SfxStyle) {
        viewModelScope.launch {
            settingsManager.setSfxStyle(style)
            if (style != SfxStyle.MUTED) {
                soundEngine.updateSettings(settings.value.musicTheme, settings.value.musicVolume, style)
                soundEngine.playSfx(SoundCue.DISCOVER_COMMON)
            }
        }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { settingsManager.setDarkTheme(dark) }
    }

    private companion object {
        const val TAG = "GameViewModel"
    }
}
