package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CollectedFossil
import com.example.model.DiscoveredSpecies
import com.example.model.ExcavationOutcome
import com.example.model.FossilCatalog
import com.example.model.MAX_STAMINA
import com.example.model.MuseumAuctionLot
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.StaminaPack
import com.example.model.ToolCategory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

class FossilRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun fossilsCol(uid: String) = userDoc(uid).collection("fossils")
    private fun bioTreeCol(uid: String) = userDoc(uid).collection("bio_tree")

    private fun sanitizeWearMap(raw: Map<String, Long>): MutableMap<String, Long> {
        val result = mutableMapOf<String, Long>()
        raw.forEach { (k, v) ->
            if (FossilCatalog.gearById.containsKey(k)) {
                result[k] = v.coerceIn(0L, 100L)
            }
        }
        return result
    }

    fun observePlayerProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val docRef = userDoc(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        PlayerProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeCollectedFossils(userId: String): Flow<List<CollectedFossil>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val col = fossilsCol(uid)
        emitAll(
            col.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CollectedFossil::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, col.path)
                    }
                    throw error
                }
        )
    }

    fun observeBioTree(userId: String): Flow<List<DiscoveredSpecies>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val col = bioTreeCol(uid)
        emitAll(
            col.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DiscoveredSpecies::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, col.path)
                    }
                    throw error
                }
        )
    }

    suspend fun createOrRegisterProfile(displayName: String): Result<Unit> {
        val safeName = displayName.trim().ifBlank { "Paleontologist" }.take(36)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            val snap = ref.get().await()
            val nowMs = System.currentTimeMillis()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "registered" to true,
                    "level" to 1L,
                    "xp" to 0L,
                    "gold" to 200L,
                    "diamonds" to 25L,
                    "stamina" to MAX_STAMINA.toLong(),
                    "lastStaminaSyncMs" to nowMs,
                    "equippedDigToolId" to "rusty_pick",
                    "equippedPrepToolId" to "none",
                    "ownedToolIds" to listOf("rusty_pick"),
                    "toolWearMap" to mapOf("rusty_pick" to 0L),
                    "prepLabUnlocked" to false,
                    "passXp" to 0L,
                    "passPremium" to false,
                    "claimedPassTiers" to emptyList<String>(),
                    "claimedMissionIds" to emptyList<String>(),
                    "totalExcavations" to 0L,
                    "totalPrepared" to 0L,
                    "totalSold" to 0L,
                    "totalAuctionsSold" to 0L,
                    "ammoniteFoundCount" to 0L,
                    "rareOrAboveFoundCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                ref.update(
                    mapOf(
                        "displayName" to safeName,
                        "registered" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncStamina(newStamina: Int, newSyncMs: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "stamina" to newStamina.coerceIn(0, MAX_STAMINA).toLong(),
                    "lastStaminaSyncMs" to newSyncMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun consumeStaminaOnSpotStart(
        currentEffectiveStamina: Int,
        currentSyncMs: Long
    ): Result<Pair<Long, Long>> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(currentEffectiveStamina >= 1) { "Insufficient stamina" }
            val newStamina = (currentEffectiveStamina - 1).coerceIn(0, MAX_STAMINA).toLong()
            val newSyncMs = if (currentEffectiveStamina >= MAX_STAMINA || currentSyncMs <= 0L) {
                System.currentTimeMillis()
            } else {
                currentSyncMs
            }
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "stamina" to newStamina,
                    "lastStaminaSyncMs" to newSyncMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(newStamina to newSyncMs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun buyStaminaPack(
        profile: PlayerProfile,
        pack: StaminaPack,
        currentEffectiveStamina: Int,
        currentSyncMs: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(profile.diamonds >= pack.priceDiamonds) { "Insufficient diamonds" }
            val newStamina = if (pack.fullRestore) {
                MAX_STAMINA.toLong()
            } else {
                (currentEffectiveStamina + pack.staminaAmount).coerceAtMost(MAX_STAMINA).toLong()
            }
            val newSyncMs = if (newStamina >= MAX_STAMINA) System.currentTimeMillis() else currentSyncMs
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "diamonds" to (profile.diamonds - pack.priceDiamonds.toLong()),
                    "stamina" to newStamina,
                    "lastStaminaSyncMs" to newSyncMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resolveExcavationOutcome(
        profile: PlayerProfile,
        outcome: ExcavationOutcome,
        keepInCollection: Boolean,
        existingBioEntry: DiscoveredSpecies?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val uRef = userDoc(uid)
            docPath = uRef.path

            val wearMap = sanitizeWearMap(profile.toolWearMap)
            val ownedList = profile.ownedToolIds.toMutableList()
            var nextDigToolId = profile.equippedDigToolId

            val brokenId = when (outcome) {
                is ExcavationOutcome.FossilFound -> outcome.brokenToolId
                is ExcavationOutcome.EmptyMatrix -> outcome.brokenToolId
            }
            val currentWear = when (outcome) {
                is ExcavationOutcome.FossilFound -> outcome.currentWear
                is ExcavationOutcome.EmptyMatrix -> outcome.currentWear
            }

            if (brokenId != null) {
                ownedList.removeAll { it == brokenId }
                wearMap.remove(brokenId)
                nextDigToolId = ownedList.firstOrNull {
                    FossilCatalog.gearById[it]?.category == ToolCategory.DIG
                } ?: "none"
            } else if (FossilCatalog.gearById.containsKey(profile.equippedDigToolId)) {
                wearMap[profile.equippedDigToolId] = currentWear.toLong().coerceIn(0L, 100L)
            }

            val hasPrepTool = ownedList.any { FossilCatalog.gearById[it]?.category == ToolCategory.PREP }

            when (outcome) {
                is ExcavationOutcome.FossilFound -> {
                    val candidate = outcome.candidate
                    val newXp = profile.xp + candidate.xpReward.toLong()
                    val newLevel = FossilCatalog.calculateLevelFromXp(newXp)
                    val newGold = if (keepInCollection) profile.gold else profile.gold + candidate.sellValue.toLong()
                    val newSold = if (keepInCollection) profile.totalSold else profile.totalSold + 1L
                    val newAmmonite = profile.ammoniteFoundCount + if (candidate.species.ammonite) 1L else 0L
                    val newRarePlus = profile.rareOrAboveFoundCount +
                        if (candidate.species.rarity.ordinal >= Rarity.RARE.ordinal) 1L else 0L
                    val unlockedPrep = profile.prepLabUnlocked || (newLevel >= 3L && hasPrepTool)

                    batch.update(
                        uRef,
                        mapOf(
                            "xp" to newXp,
                            "level" to newLevel,
                            "gold" to newGold,
                            "ownedToolIds" to ownedList,
                            "equippedDigToolId" to nextDigToolId,
                            "toolWearMap" to wearMap,
                            "totalExcavations" to (profile.totalExcavations + 1L),
                            "totalSold" to newSold,
                            "ammoniteFoundCount" to newAmmonite,
                            "rareOrAboveFoundCount" to newRarePlus,
                            "passXp" to (profile.passXp + 25L),
                            "prepLabUnlocked" to unlockedPrep,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )

                    if (keepInCollection) {
                        val fRef = fossilsCol(uid).document()
                        batch.set(
                            fRef,
                            mapOf(
                                "userId" to uid,
                                "speciesId" to candidate.species.id,
                                "siteId" to candidate.site.id,
                                "rarity" to candidate.species.rarity.name,
                                "completeness" to candidate.completeness.toLong(),
                                "sizeCm" to candidate.sizeCm,
                                "prepared" to false,
                                "prepBonusPct" to 0L,
                                "sellValue" to candidate.sellValue.toLong(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    val bRef = bioTreeCol(uid).document(candidate.species.id)
                    if (existingBioEntry == null) {
                        batch.set(
                            bRef,
                            mapOf(
                                "userId" to uid,
                                "speciesId" to candidate.species.id,
                                "firstSiteId" to candidate.site.id,
                                "maxSizeCm" to candidate.sizeCm,
                                "bestCompleteness" to candidate.completeness.toLong(),
                                "discoveredCount" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.update(
                            bRef,
                            mapOf(
                                "maxSizeCm" to maxOf(existingBioEntry.maxSizeCm, candidate.sizeCm),
                                "bestCompleteness" to maxOf(existingBioEntry.bestCompleteness, candidate.completeness.toLong()),
                                "discoveredCount" to (existingBioEntry.discoveredCount + 1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                is ExcavationOutcome.EmptyMatrix -> {
                    val newXp = profile.xp + outcome.xpReward.toLong()
                    val newLevel = FossilCatalog.calculateLevelFromXp(newXp)
                    val unlockedPrep = profile.prepLabUnlocked || (newLevel >= 3L && hasPrepTool)
                    batch.update(
                        uRef,
                        mapOf(
                            "xp" to newXp,
                            "level" to newLevel,
                            "gold" to (profile.gold + outcome.pebbleGold.toLong()),
                            "ownedToolIds" to ownedList,
                            "equippedDigToolId" to nextDigToolId,
                            "toolWearMap" to wearMap,
                            "totalExcavations" to (profile.totalExcavations + 1L),
                            "passXp" to (profile.passXp + 10L),
                            "prepLabUnlocked" to unlockedPrep,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sellCollectedFossil(profile: PlayerProfile, fossil: CollectedFossil): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fossils/${fossil.id}"
        return try {
            val uid = requireUserId()
            require(fossil.id.isNotBlank()) { "Fossil ID cannot be blank" }
            val batch = db.batch()
            val fRef = fossilsCol(uid).document(fossil.id)
            docPath = fRef.path
            batch.delete(fRef)
            batch.update(
                userDoc(uid),
                mapOf(
                    "gold" to (profile.gold + fossil.sellValue),
                    "totalSold" to (profile.totalSold + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sellFossilViaAuction(
        profile: PlayerProfile,
        fossil: CollectedFossil,
        winningBidGold: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fossils/${fossil.id}"
        return try {
            val uid = requireUserId()
            require(fossil.id.isNotBlank() && winningBidGold > 0L) { "Invalid auction sale" }
            val newXp = profile.xp + 35L
            val newLevel = FossilCatalog.calculateLevelFromXp(newXp)
            val hasPrep = profile.ownedToolIds.any { FossilCatalog.gearById[it]?.category == ToolCategory.PREP }
            val prepUnlocked = profile.prepLabUnlocked || (newLevel >= 3L && hasPrep)

            val batch = db.batch()
            val fRef = fossilsCol(uid).document(fossil.id)
            docPath = fRef.path
            batch.delete(fRef)
            batch.update(
                userDoc(uid),
                mapOf(
                    "gold" to (profile.gold + winningBidGold),
                    "xp" to newXp,
                    "level" to newLevel,
                    "passXp" to (profile.passXp + 25L),
                    "totalSold" to (profile.totalSold + 1L),
                    "totalAuctionsSold" to (profile.totalAuctionsSold + 1L),
                    "prepLabUnlocked" to prepUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun buyMuseumAuctionLot(
        profile: PlayerProfile,
        lot: MuseumAuctionLot,
        bidPriceGold: Long,
        existingBioEntry: DiscoveredSpecies?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(profile.gold >= bidPriceGold && bidPriceGold > 0L) { "Insufficient gold for auction lot" }
            val newXp = profile.xp + 40L
            val newLevel = FossilCatalog.calculateLevelFromXp(newXp)
            val hasPrep = profile.ownedToolIds.any { FossilCatalog.gearById[it]?.category == ToolCategory.PREP }
            val prepUnlocked = profile.prepLabUnlocked || (newLevel >= 3L && hasPrep)
            val resaleVal = (bidPriceGold * 0.9).roundToInt().toLong().coerceAtLeast(20L)

            val batch = db.batch()
            val uRef = userDoc(uid)
            docPath = uRef.path
            batch.update(
                uRef,
                mapOf(
                    "gold" to (profile.gold - bidPriceGold),
                    "xp" to newXp,
                    "level" to newLevel,
                    "passXp" to (profile.passXp + 25L),
                    "prepLabUnlocked" to prepUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val fRef = fossilsCol(uid).document()
            batch.set(
                fRef,
                mapOf(
                    "userId" to uid,
                    "speciesId" to lot.species.id,
                    "siteId" to lot.site.id,
                    "rarity" to lot.species.rarity.name,
                    "completeness" to lot.completeness.toLong(),
                    "sizeCm" to lot.sizeCm,
                    "prepared" to lot.prepared,
                    "prepBonusPct" to if (lot.prepared) 25L else 0L,
                    "sellValue" to resaleVal,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val bRef = bioTreeCol(uid).document(lot.species.id)
            if (existingBioEntry == null) {
                batch.set(
                    bRef,
                    mapOf(
                        "userId" to uid,
                        "speciesId" to lot.species.id,
                        "firstSiteId" to lot.site.id,
                        "maxSizeCm" to lot.sizeCm,
                        "bestCompleteness" to lot.completeness.toLong(),
                        "discoveredCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    bRef,
                    mapOf(
                        "maxSizeCm" to maxOf(existingBioEntry.maxSizeCm, lot.sizeCm),
                        "bestCompleteness" to maxOf(existingBioEntry.bestCompleteness, lot.completeness.toLong()),
                        "discoveredCount" to (existingBioEntry.discoveredCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun prepareFossil(
        profile: PlayerProfile,
        fossil: CollectedFossil
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fossils/${fossil.id}"
        return try {
            val uid = requireUserId()
            require(fossil.id.isNotBlank() && !fossil.prepared) { "Fossil already prepared or invalid." }
            val prepTool = FossilCatalog.gearById[profile.equippedPrepToolId]
                ?: FossilCatalog.gearById["fine_brush"]!!
            val bonusPct = prepTool.prepValueBonusPct.coerceIn(20, 60)
            val newCompleteness = (fossil.completeness + prepTool.prepCompletenessBoost).coerceAtMost(100L)
            val newSellValue = (fossil.sellValue * (1.0 + bonusPct / 100.0)).roundToInt().toLong()

            val batch = db.batch()
            val fRef = fossilsCol(uid).document(fossil.id)
            docPath = fRef.path
            batch.update(
                fRef,
                mapOf(
                    "completeness" to newCompleteness,
                    "prepared" to true,
                    "prepBonusPct" to bonusPct.toLong(),
                    "sellValue" to newSellValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val newXp = profile.xp + 45L
            batch.update(
                userDoc(uid),
                mapOf(
                    "xp" to newXp,
                    "level" to FossilCatalog.calculateLevelFromXp(newXp),
                    "totalPrepared" to (profile.totalPrepared + 1L),
                    "passXp" to (profile.passXp + 30L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun buyOrEquipGear(profile: PlayerProfile, gearId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val gear = FossilCatalog.gearById[gearId] ?: error("Unknown gear $gearId")
            val owned = profile.ownedToolIds.contains(gear.id)
            val newGold = if (owned) profile.gold else profile.gold - gear.priceGold.toLong()
            val newDiamonds = if (owned) profile.diamonds else profile.diamonds - gear.priceDiamonds.toLong()
            require(newGold >= 0L && newDiamonds >= 0L) { "Insufficient currency" }

            val newOwned = if (owned) profile.ownedToolIds else (profile.ownedToolIds + gear.id).distinct()
            val wearMap = sanitizeWearMap(profile.toolWearMap)
            if (!owned) {
                wearMap[gear.id] = 0L
            } else if (!wearMap.containsKey(gear.id)) {
                wearMap[gear.id] = 0L
            }

            val digId = if (gear.category == ToolCategory.DIG) gear.id else profile.equippedDigToolId
            val prepId = if (gear.category == ToolCategory.PREP) gear.id else profile.equippedPrepToolId
            val hasPrep = newOwned.any { FossilCatalog.gearById[it]?.category == ToolCategory.PREP }
            val prepUnlocked = profile.prepLabUnlocked || (profile.level >= 3L && hasPrep)

            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "gold" to newGold,
                    "diamonds" to newDiamonds,
                    "ownedToolIds" to newOwned,
                    "toolWearMap" to wearMap,
                    "equippedDigToolId" to digId,
                    "equippedPrepToolId" to prepId,
                    "prepLabUnlocked" to prepUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimMission(profile: PlayerProfile, missionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val mission = FossilCatalog.missions.firstOrNull { it.id == missionId }
                ?: error("Unknown mission $missionId")
            require(!profile.claimedMissionIds.contains(missionId)) { "Already claimed" }

            val newXp = profile.xp + mission.rewardXp.toLong()
            val newLevel = FossilCatalog.calculateLevelFromXp(newXp)
            val hasPrep = profile.ownedToolIds.any { FossilCatalog.gearById[it]?.category == ToolCategory.PREP }
            val prepUnlocked = profile.prepLabUnlocked || (newLevel >= 3L && hasPrep)

            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "xp" to newXp,
                    "level" to newLevel,
                    "gold" to (profile.gold + mission.rewardGold.toLong()),
                    "diamonds" to (profile.diamonds + mission.rewardDiamonds.toLong()),
                    "passXp" to (profile.passXp + mission.rewardPassXp.toLong()),
                    "claimedMissionIds" to (profile.claimedMissionIds + missionId),
                    "prepLabUnlocked" to prepUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimPassReward(profile: PlayerProfile, tier: Int, isPremiumRow: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val def = FossilCatalog.passTiers.firstOrNull { it.tier == tier } ?: error("Invalid tier")
            val key = if (isPremiumRow) "prem_$tier" else "free_$tier"
            require(!profile.claimedPassTiers.contains(key)) { "Already claimed" }
            require(profile.passXp >= def.requiredPassXp.toLong()) { "Not enough Pass XP" }
            if (isPremiumRow) require(profile.passPremium) { "Premium pass required" }

            val addGold = if (isPremiumRow) def.premGold else def.freeGold
            val addDiamonds = if (isPremiumRow) def.premDiamonds else def.freeDiamonds

            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "gold" to (profile.gold + addGold.toLong()),
                    "diamonds" to (profile.diamonds + addDiamonds.toLong()),
                    "claimedPassTiers" to (profile.claimedPassTiers + key),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unlockPremiumPass(profile: PlayerProfile, costDiamonds: Long = 120L): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(!profile.passPremium && profile.diamonds >= costDiamonds) { "Cannot unlock pass" }
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "diamonds" to (profile.diamonds - costDiamonds),
                    "passPremium" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addDiamonds(profile: PlayerProfile, amount: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(amount > 0)
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "diamonds" to (profile.diamonds + amount.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unlockPrepLabIfEligible(profile: PlayerProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val hasPrep = profile.ownedToolIds.any { FossilCatalog.gearById[it]?.category == ToolCategory.PREP }
            require(profile.level >= 3L && hasPrep) { "Requirements not met" }
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "prepLabUnlocked" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
