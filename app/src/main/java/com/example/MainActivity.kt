package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SoundCue
import com.example.audio.SoundEngine
import com.example.auth.signOutUser
import com.example.data.FossilRepository
import com.example.data.SettingsManager
import com.example.i18n.Str
import com.example.model.AppSettings
import com.example.model.FossilCatalog
import com.example.model.SfxStyle
import com.example.model.UiState
import com.example.ui.components.ExplorerPassDialog
import com.example.ui.components.GameTopHud
import com.example.ui.components.MissionsDialog
import com.example.ui.components.RechargeDialog
import com.example.ui.components.ToolBackpackDialog
import com.example.ui.screens.AuctionScreen
import com.example.ui.screens.AuthHomeScreen
import com.example.ui.screens.BioTreeScreen
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.PrepLabScreen
import com.example.ui.screens.ProfileRegistrationScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WorldMapExcavationScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FossilQuestTheme
import com.example.ui.theme.JadeEmerald
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.MainTab
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsManager = remember(context) { SettingsManager(context.applicationContext) }
            val soundEngine = remember { SoundEngine() }
            val appSettings by settingsManager.settingsFlow.collectAsState(initial = AppSettings())

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> soundEngine.setLifecyclePaused(false)
                        Lifecycle.Event.ON_PAUSE -> soundEngine.setLifecyclePaused(true)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    soundEngine.release()
                }
            }

            LaunchedEffect(appSettings) {
                soundEngine.updateSettings(
                    appSettings.musicTheme,
                    appSettings.musicVolume,
                    appSettings.sfxStyle
                )
            }

            FossilQuestTheme(darkTheme = appSettings.darkTheme) {
                AppNavigation(
                    settingsManager = settingsManager,
                    soundEngine = soundEngine,
                    appSettings = appSettings
                )
            }
        }
    }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
private fun AppNavigation(
    settingsManager: SettingsManager,
    soundEngine: SoundEngine,
    appSettings: AppSettings,
    auth: FirebaseAuth = Firebase.auth
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val scope = rememberCoroutineScope()
    var pendingCallsign by remember { mutableStateOf("") }
    var showPreLoginSettings by remember { mutableStateOf(false) }

    val user = currentUser
    if (user == null) {
        AuthHomeScreen(
            settings = appSettings,
            onOpenSettings = { showPreLoginSettings = true },
            onAuthSuccess = { name ->
                if (name.isNotBlank()) pendingCallsign = name
            }
        )
        if (showPreLoginSettings) {
            SettingsDialog(
                settings = appSettings,
                isSignedIn = false,
                onDismiss = { showPreLoginSettings = false },
                onLanguageChange = { lang -> scope.launch { settingsManager.setLanguage(lang) } },
                onMusicThemeChange = { theme -> scope.launch { settingsManager.setMusicTheme(theme) } },
                onMusicVolumeChange = { vol -> scope.launch { settingsManager.setMusicVolume(vol) } },
                onSfxStyleChange = { style ->
                    scope.launch {
                        settingsManager.setSfxStyle(style)
                        if (style != SfxStyle.MUTED) {
                            soundEngine.updateSettings(appSettings.musicTheme, appSettings.musicVolume, style)
                            soundEngine.playSfx(SoundCue.DISCOVER_COMMON)
                        }
                    }
                },
                onDarkThemeChange = { dark -> scope.launch { settingsManager.setDarkTheme(dark) } },
                onSignOut = {}
            )
        }
    } else {
        val uid = user.uid
        val defaultName = pendingCallsign.ifBlank { user.displayName ?: "" }
        key(uid) {
            AuthenticatedGameHost(
                currentUserId = uid,
                defaultDisplayName = defaultName,
                settingsManager = settingsManager,
                soundEngine = soundEngine
            )
        }
    }
}

@Composable
private fun AuthenticatedGameHost(
    currentUserId: String,
    defaultDisplayName: String,
    settingsManager: SettingsManager,
    soundEngine: SoundEngine
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GameViewModel(
                    repository = FossilRepository(db),
                    settingsManager = settingsManager,
                    soundEngine = soundEngine,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val fossilsState by viewModel.fossilsState.collectAsStateWithLifecycle()
    val bioTreeState by viewModel.bioTreeState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedSiteId by viewModel.selectedSiteId.collectAsStateWithLifecycle()
    val mapStage by viewModel.mapStage.collectAsStateWithLifecycle()
    val effectiveStamina by viewModel.effectiveStamina.collectAsStateWithLifecycle()
    val staminaCountdownSeconds by viewModel.staminaCountdownSeconds.collectAsStateWithLifecycle()
    val pendingOutcome by viewModel.pendingOutcome.collectAsStateWithLifecycle()
    val museumLots by viewModel.museumLots.collectAsStateWithLifecycle()
    val consignmentAuction by viewModel.consignmentAuction.collectAsStateWithLifecycle()
    val prepTargetFossilId by viewModel.prepTargetFossilId.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val lang = settings.language
    var showSettings by remember { mutableStateOf(false) }
    var showMissions by remember { mutableStateOf(false) }
    var showPass by remember { mutableStateOf(false) }
    var showRecharge by remember { mutableStateOf(false) }
    var openRechargeInStaminaTab by remember { mutableStateOf(false) }
    var showBackpack by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null || !profile.registered) {
                ProfileRegistrationScreen(
                    lang = lang,
                    defaultName = defaultDisplayName,
                    isBusy = isBusy,
                    errorText = statusBanner,
                    onConfirmRegister = { name -> viewModel.registerProfile(name) }
                )
            } else {
                val fossils = (fossilsState as? UiState.Success)?.data ?: emptyList()
                val bioEntries = (bioTreeState as? UiState.Success)?.data ?: emptyList()

                LaunchedEffect(fossils) {
                    viewModel.autoSelectLatestUnpreparedIfNeeded(fossils)
                }

                if (selectedTab != MainTab.MAP) {
                    BackHandler { viewModel.selectTab(MainTab.MAP) }
                }

                val navItems = listOf(
                    Triple(MainTab.MAP, Str.pick(lang, "地球", "Map"), Pair(Icons.Filled.Map, Icons.Outlined.Map)),
                    Triple(MainTab.COLLECTION, Str.pick(lang, "收藏", "Vault"), Pair(Icons.Filled.CollectionsBookmark, Icons.Outlined.CollectionsBookmark)),
                    Triple(MainTab.SHOP, Str.pick(lang, "商店", "Shop"), Pair(Icons.Filled.Store, Icons.Outlined.Store)),
                    Triple(MainTab.PREP_LAB, Str.pick(lang, "清修", "Prep"), Pair(Icons.Filled.Science, Icons.Outlined.Science)),
                    Triple(MainTab.AUCTION, Str.pick(lang, "拍卖", "Auction"), Pair(Icons.Filled.Gavel, Icons.Outlined.Gavel)),
                    Triple(MainTab.BIO_TREE, Str.pick(lang, "图鉴", "Tree"), Pair(Icons.Filled.AccountTree, Icons.Outlined.AccountTree))
                )

                val activeToolWear = FossilCatalog.gearById[profile.equippedDigToolId]?.let {
                    (profile.toolWearMap[it.id] ?: 0L).toInt()
                }
                val hasWorkingDigTool = activeToolWear != null && profile.ownedToolIds.contains(profile.equippedDigToolId)

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                navItems.forEach { (tab, title, icons) ->
                                    val selected = selectedTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) icons.first else icons.second,
                                                contentDescription = title
                                            )
                                        },
                                        label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            topBar = {
                                GameTopHud(
                                    profile = profile,
                                    effectiveStamina = effectiveStamina,
                                    staminaCountdownSeconds = staminaCountdownSeconds,
                                    bioCount = bioEntries.size,
                                    lang = lang,
                                    onOpenMissions = { showMissions = true },
                                    onOpenPass = { showPass = true },
                                    onOpenRecharge = {
                                        openRechargeInStaminaTab = false
                                        showRecharge = true
                                    },
                                    onOpenStamina = {
                                        openRechargeInStaminaTab = true
                                        showRecharge = true
                                    },
                                    onOpenSettings = { showSettings = true }
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                                        navItems.forEach { (tab, title, icons) ->
                                            val selected = selectedTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) icons.first else icons.second,
                                                        contentDescription = title
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = title,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (selectedTab) {
                                    MainTab.MAP -> WorldMapExcavationScreen(
                                        profile = profile,
                                        lang = lang,
                                        selectedSiteId = selectedSiteId,
                                        mapStage = mapStage,
                                        effectiveStamina = effectiveStamina,
                                        pendingOutcome = pendingOutcome,
                                        isBusy = isBusy,
                                        onFocusSiteOnGlobe = { viewModel.focusSiteOnGlobe(it) },
                                        onEnterSiteExpedition = { site -> viewModel.enterSiteExpedition(site, profile) },
                                        onSkipTransition = { viewModel.skipTransition() },
                                        onBackToGlobe = { viewModel.backToGlobe() },
                                        onSelectStratumLayer = { viewModel.selectStratumLayer(it) },
                                        onStartSpotDigging = { site, idx, layer, spot ->
                                            viewModel.startSpotDigging(site, idx, layer, spot, profile)
                                        },
                                        onHammerStrike = { viewModel.performHammerStrike(profile) },
                                        onCancelHammerDig = { viewModel.cancelHammerDig() },
                                        onGoToShop = { viewModel.selectTab(MainTab.SHOP) },
                                        onOpenStaminaPack = {
                                            openRechargeInStaminaTab = true
                                            showRecharge = true
                                        },
                                        onCollectCandidate = {
                                            viewModel.resolveOutcome(profile, bioEntries, keepInCollection = true)
                                        },
                                        onSellCandidate = {
                                            viewModel.resolveOutcome(profile, bioEntries, keepInCollection = false)
                                        },
                                        onPrepCandidate = {
                                            viewModel.resolveOutcome(profile, bioEntries, keepInCollection = true, goToPrepLab = true)
                                        },
                                        onAcknowledgeEmptyMatrix = {
                                            viewModel.resolveOutcome(profile, bioEntries, keepInCollection = false)
                                        }
                                    )
                                    MainTab.COLLECTION -> CollectionScreen(
                                        profile = profile,
                                        fossils = fossils,
                                        lang = lang,
                                        isBusy = isBusy,
                                        onSellFossil = { fossil -> viewModel.sellCollectedFossil(profile, fossil) },
                                        onSendToPrepLab = { fossil ->
                                            viewModel.selectPrepFossil(fossil.id)
                                            viewModel.selectTab(MainTab.PREP_LAB)
                                        }
                                    )
                                    MainTab.SHOP -> ShopScreen(
                                        profile = profile,
                                        effectiveStamina = effectiveStamina,
                                        lang = lang,
                                        isBusy = isBusy,
                                        onBuyOrEquip = { gearId -> viewModel.buyOrEquipGear(profile, gearId) },
                                        onBuyStaminaPack = { pack -> viewModel.buyStaminaPack(profile, pack) }
                                    )
                                    MainTab.PREP_LAB -> PrepLabScreen(
                                        profile = profile,
                                        fossils = fossils,
                                        selectedFossilId = prepTargetFossilId,
                                        lang = lang,
                                        isBusy = isBusy,
                                        onSelectFossil = { viewModel.selectPrepFossil(it) },
                                        onBrushSound = { soundEngine.playSfx(SoundCue.BRUSH_CLEAN) },
                                        onCompletePrep = { fossil -> viewModel.completePreparation(profile, fossil) },
                                        onUnlockPrepLab = { viewModel.unlockPrepLab(profile) },
                                        onGoToShop = { viewModel.selectTab(MainTab.SHOP) }
                                    )
                                    MainTab.AUCTION -> AuctionScreen(
                                        profile = profile,
                                        fossils = fossils,
                                        museumLots = museumLots,
                                        activeConsignment = consignmentAuction,
                                        lang = lang,
                                        isBusy = isBusy,
                                        onStartConsignment = { fossil -> viewModel.startConsignmentAuction(fossil) },
                                        onSettleConsignment = { viewModel.settleConsignmentAuction(profile) },
                                        onCancelConsignment = { viewModel.cancelConsignmentAuction() },
                                        onRefreshLots = { viewModel.refreshMuseumLots(profile.level) },
                                        onBidLot = { lot -> viewModel.buyMuseumAuctionLot(profile, lot, bioEntries, buyout = false) },
                                        onBuyoutLot = { lot -> viewModel.buyMuseumAuctionLot(profile, lot, bioEntries, buyout = true) }
                                    )
                                    MainTab.BIO_TREE -> BioTreeScreen(
                                        bioEntries = bioEntries,
                                        lang = lang
                                    )
                                }

                                // Bottom-Left Tool Backpack Button
                                Surface(
                                    onClick = { showBackpack = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (!hasWorkingDigTool || (activeToolWear ?: 0) >= 60) {
                                        MaterialTheme.colorScheme.errorContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shadowElevation = 6.dp,
                                    tonalElevation = 4.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = 12.dp, bottom = 12.dp)
                                        .testTag("tool_backpack_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.Backpack,
                                            contentDescription = Str.pick(lang, "工具背包", "Tool Backpack"),
                                            tint = if (!hasWorkingDigTool || (activeToolWear ?: 0) >= 60) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                AmberGold
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (!hasWorkingDigTool) {
                                                Str.pick(lang, "背包(无工具)", "Pack(0)")
                                            } else {
                                                Str.pick(lang, "背包 ${activeToolWear}%", "Gear ${activeToolWear}%")
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (!hasWorkingDigTool || (activeToolWear ?: 0) >= 60) {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showBackpack) {
                    ToolBackpackDialog(
                        profile = profile,
                        lang = lang,
                        isBusy = isBusy,
                        onEquipTool = { id -> viewModel.buyOrEquipGear(profile, id) },
                        onGoToShop = { viewModel.selectTab(MainTab.SHOP) },
                        onDismiss = { showBackpack = false }
                    )
                }
                if (showMissions) {
                    MissionsDialog(
                        profile = profile,
                        bioCount = bioEntries.size,
                        lang = lang,
                        isBusy = isBusy,
                        onClaim = { id -> viewModel.claimMission(profile, id) },
                        onDismiss = { showMissions = false }
                    )
                }
                if (showPass) {
                    ExplorerPassDialog(
                        profile = profile,
                        lang = lang,
                        isBusy = isBusy,
                        onUnlockPremium = { viewModel.unlockPremiumPass(profile) },
                        onClaimTier = { tier, prem -> viewModel.claimPassReward(profile, tier, prem) },
                        onDismiss = { showPass = false }
                    )
                }
                if (showRecharge) {
                    RechargeDialog(
                        profile = profile,
                        effectiveStamina = effectiveStamina,
                        staminaCountdownSeconds = staminaCountdownSeconds,
                        initialShowStaminaTab = openRechargeInStaminaTab,
                        lang = lang,
                        isBusy = isBusy,
                        onRecharge = { amount -> viewModel.rechargeDiamonds(profile, amount) },
                        onBuyStaminaPack = { pack -> viewModel.buyStaminaPack(profile, pack) },
                        onDismiss = { showRecharge = false }
                    )
                }
                if (showSettings) {
                    SettingsDialog(
                        settings = settings,
                        isSignedIn = true,
                        onDismiss = { showSettings = false },
                        onLanguageChange = { viewModel.setLanguage(it) },
                        onMusicThemeChange = { viewModel.setMusicTheme(it) },
                        onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                        onSfxStyleChange = { viewModel.setSfxStyle(it) },
                        onDarkThemeChange = { viewModel.setDarkTheme(it) },
                        onSignOut = {
                            signOutUser(credentialManager, scope)
                        }
                    )
                }
            }
        }
    }
}
