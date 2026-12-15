package com.funjim.fishstory.repository

import androidx.room.Transaction
import com.funjim.fishstory.database.dao.BaitDao
import com.funjim.fishstory.database.dao.FishermanDao
import com.funjim.fishstory.database.dao.FishingMethodDao
import com.funjim.fishstory.database.dao.LureDao
import com.funjim.fishstory.database.dao.TackleBoxDao
import com.funjim.fishstory.database.entity.EventBaitEntity
import com.funjim.fishstory.database.entity.EventFishingMethodEntity
import com.funjim.fishstory.database.entity.TackleBoxLureEntity
import com.funjim.fishstory.database.entity.TripBaitEntity
import com.funjim.fishstory.database.entity.TripFishingMethodEntity
import com.funjim.fishstory.database.mapper.toBaitDomainList
import com.funjim.fishstory.database.mapper.toDomain
import com.funjim.fishstory.database.mapper.toEntity
import com.funjim.fishstory.database.mapper.toEventBaitDomainList
import com.funjim.fishstory.database.mapper.toEventFishingMethodDomainList
import com.funjim.fishstory.database.mapper.toFishingMethodDomainList
import com.funjim.fishstory.database.mapper.toLureColorDomainList
import com.funjim.fishstory.database.mapper.toLureDomainList
import com.funjim.fishstory.database.mapper.toLureGlowColorDomainList
import com.funjim.fishstory.database.mapper.toLurePrimaryColorDomainList
import com.funjim.fishstory.database.mapper.toLureSecondaryColorDomainList
import com.funjim.fishstory.database.mapper.toLureWithColorsDomainList
import com.funjim.fishstory.database.mapper.toLureWithColorsSummaryDomainList
import com.funjim.fishstory.database.mapper.toTripBaitDomainList
import com.funjim.fishstory.database.mapper.toTripFishingMethodDomainList
import com.funjim.fishstory.model.Bait
import com.funjim.fishstory.model.EventBait
import com.funjim.fishstory.model.EventFishingMethod
import com.funjim.fishstory.model.Fisherman
import com.funjim.fishstory.model.FishingMethod
import com.funjim.fishstory.model.InsertResult
import com.funjim.fishstory.model.Lure
import com.funjim.fishstory.model.LureColor
import com.funjim.fishstory.model.LureGlowColor
import com.funjim.fishstory.model.LurePrimaryColor
import com.funjim.fishstory.model.LureSecondaryColor
import com.funjim.fishstory.model.LureWithColorsSummary
import com.funjim.fishstory.model.LureWithColors
import com.funjim.fishstory.model.LureWithDetails
import com.funjim.fishstory.model.TackleBox
import com.funjim.fishstory.model.TripBait
import com.funjim.fishstory.model.TripFishingMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.collections.map
import kotlin.collections.sorted

class LureRepository(
    private val baitDao: BaitDao,
    private val fishermanDao: FishermanDao,
    private val fishingMethodDao: FishingMethodDao,
    private val lureDao: LureDao,
    private val tackleBoxDao: TackleBoxDao
) {
    // Data Streams
    val allLureColors: Flow<List<LureColor>> = lureDao.getAllLureColors()
        .map { list -> list.toLureColorDomainList() }
    val allBaits: Flow<List<Bait>> = baitDao.getAllBaits()
        .map { list -> list.toBaitDomainList() }
    val allFishingMethods: Flow<List<FishingMethod>> = fishingMethodDao.getAllFishingMethods()
        .map { list -> list.toFishingMethodDomainList() }

    fun getAllLures(): Flow<List<LureWithColors>> {
        return lureDao.getAllLuresWithColors()
            .map { list -> list.toLureWithColorsDomainList() }
    }
    suspend fun getAllLuresForEvent(eventId: String): List<Lure> {
        return lureDao.getAllLuresForEvent(eventId).toLureDomainList()
    }
    suspend fun getAllLuresForTrip(tripId: String): List<Lure> {
        return lureDao.getAllLuresForTrip(tripId).toLureDomainList()
    }
    suspend fun getAllLureColorsForEvent(eventId: String): List<LureColor> {
        return lureDao.getAllLureColorsForEvent(eventId).toLureColorDomainList()
    }
    suspend fun getAllLureColorsForTrip(tripId: String): List<LureColor> {
        return lureDao.getAllLureColorsForTrip(tripId).toLureColorDomainList()
    }

    suspend fun getLurePrimaryColorsForEvent(eventId: String): List<LurePrimaryColor> {
        return lureDao.getLurePrimaryColorsForEvent(eventId).toLurePrimaryColorDomainList()
    }
    suspend fun getLurePrimaryColorsForTrip(tripId: String): List<LurePrimaryColor> {
        return lureDao.getLurePrimaryColorsForTrip(tripId).toLurePrimaryColorDomainList()
    }
    suspend fun getLureSecondaryColorsForEvent(eventId: String): List<LureSecondaryColor> {
        return lureDao.getLureSecondaryColorsForEvent(eventId).toLureSecondaryColorDomainList()
    }
    suspend fun getLureSecondaryColorsForTrip(tripId: String): List<LureSecondaryColor> {
        return lureDao.getLureSecondaryColorsForTrip(tripId).toLureSecondaryColorDomainList()
    }
    suspend fun getLureGlowColorsForEvent(eventId: String): List<LureGlowColor> {
        return lureDao.getLureGlowColorsForEvent(eventId).toLureGlowColorDomainList()
    }
    suspend fun getLureGlowColorsForTrip(tripId: String): List<LureGlowColor> {
        return lureDao.getLureGlowColorsForTrip(tripId).toLureGlowColorDomainList()
    }

    suspend fun findOrCreateLureColor(item: LureColor): InsertResult<LureColor> {
        // Check for existing ID and equality
        val existingId = lureDao.getLureColorById(item.id)
        return if ((existingId != null) && (existingId.toDomain() == item)) {
            InsertResult(item, false)
        } else {
            // Check for existing data and equality
            val existingData = lureDao.getLureColorByData(
                name = item.name,
                hexCode = item.hexCode
            )
            if ((existingData != null) && (existingData.toDomain() == item)) {
                InsertResult(existingData.toDomain(), false)
            } else {
                // Determine if existing ID be used or if a new one needed
                if (existingId != null) {
                    val newItem = item.copy(id = UUID.randomUUID().toString())
                    lureDao.upsertLureColor(newItem.toEntity())
                    InsertResult(newItem, true)
                } else {
                    lureDao.upsertLureColor(item.toEntity())
                    InsertResult(item, true)
                }
            }
        }
    }
    suspend fun lureExists(
        item: Lure,
        primaryColors: List<LureColor>,
        secondaryColors: List<LureColor>,
        glowColors: List<LureColor>
    ): Boolean {
        val sortedPrimaryColors = primaryColors
            .map { it.id }
            .sorted()
            .joinToString(",")
        val sortedSecondaryColors = secondaryColors
            .map { it.id }
            .sorted()
            .joinToString(",")
        val sortedGlowColors = glowColors
            .map { it.id }
            .sorted()
            .joinToString(",")

        val existingData = lureDao.getLureByData(
            item.name,
            item.hookCount,
            item.glows,
            sortedPrimaryColors,
            sortedSecondaryColors,
            sortedGlowColors
        )

        return existingData != null
    }
    suspend fun findOrCreateLure(
        item: Lure,
        primaryColors: List<String>,
        secondaryColors: List<String>,
        glowColors: List<String>): InsertResult<Lure> {
        val sortedPrimaryColors = primaryColors.sorted().joinToString(",")
        val sortedSecondaryColors = secondaryColors.sorted().joinToString(",")
        val sortedGlowColors = glowColors.sorted().joinToString(",")

        // Check for existing ID and equality
        val existingId = lureDao.getLureWithColorsById(item.id)
        return if ((existingId != null) &&
            (existingId.toDomain().equals(
                item,
                sortedPrimaryColors,
                sortedSecondaryColors,
                sortedGlowColors))
        ) {
            InsertResult(item, false)
        } else {
            // Check for existing data and equality
            val existingData = lureDao.getLureByData(
                item.name,
                item.hookCount,
                item.glows,
                sortedPrimaryColors,
                sortedSecondaryColors,
                sortedGlowColors
            )
            // Unlike other 'findOrCreate' functions, this one is not verifying that the items
            // are equal.  In this case, relying entirely on the DAO to check for equality
            if (existingData != null) {
                InsertResult(existingData.toDomain(), false)
            } else {
                // Determine if existing ID be used or if a new one needed
                if (existingId != null) {
                    val newItem = item.copy(id = UUID.randomUUID().toString())
                    lureDao.upsertLure(newItem.toEntity())
                    primaryColors.forEach { primaryColor ->
                        upsertLurePrimaryColor(
                            LurePrimaryColor(newItem.id, primaryColor)
                        )
                    }
                    secondaryColors.forEach { secondaryColor ->
                        upsertLureSecondaryColor(
                            LureSecondaryColor(newItem.id, secondaryColor)
                        )
                    }
                    glowColors.forEach { glowColor ->
                        upsertLureGlowColor(
                            LureGlowColor(newItem.id, glowColor)
                        )
                    }
                    InsertResult(newItem, true)
                } else {
                    lureDao.upsertLure(item.toEntity())
                    primaryColors.forEach { primaryColor ->
                        upsertLurePrimaryColor(
                            LurePrimaryColor(item.id, primaryColor)
                        )
                    }
                    secondaryColors.forEach { secondaryColor ->
                        upsertLureSecondaryColor(
                            LureSecondaryColor(item.id, secondaryColor)
                        )
                    }
                    glowColors.forEach { glowColor ->
                        upsertLureGlowColor(
                            LureGlowColor(item.id, glowColor)
                        )
                    }
                    InsertResult(item, true)
                }
            }
        }
    }

    fun getLureSummariesWithColors(
        tripId: String? = null,
        eventId: String? = null,
        fishermanId: String
    ): Flow<List<LureWithColorsSummary>> {
        return lureDao.getLureSummariesWithColors(
            tripId = tripId,
            eventId = eventId,
            fishermanId = fishermanId
        ).map { list -> list.toLureWithColorsSummaryDomainList() }
    }

    fun getLureSummariesWithColors(): Flow<List<LureWithColorsSummary>> {
        return lureDao.getLureSummariesWithColors()
            .map { list -> list.toLureWithColorsSummaryDomainList() }
    }

    fun getLureWithColors(id: String): Flow<LureWithColors?> {
        return lureDao.getLureWithColors(id)
            .map { entity -> entity?.toDomain() }
    }
    suspend fun getLureWithDetails(id: String): LureWithDetails? {
        return lureDao.getLureWithDetails(id)?.toDomain()
    }

    @Transaction
    suspend fun deleteLureColors(lureId: String) {
        lureDao.deleteLurePrimaryColors(lureId)
        lureDao.deleteLureSecondaryColors(lureId)
        lureDao.deleteLureGlowColors(lureId)
    }

    suspend fun upsertLurePrimaryColor(crossRef: LurePrimaryColor) {
        lureDao.upsertLurePrimaryColor(crossRef.toEntity())
    }
    suspend fun upsertLureSecondaryColor(crossRef: LureSecondaryColor) {
        lureDao.upsertLureSecondaryColor(crossRef.toEntity())
    }
    suspend fun upsertLureGlowColor(crossRef: LureGlowColor) {
        lureDao.upsertLureGlowColor(crossRef.toEntity())
    }

    // Tackle Box Logic
    suspend fun addLureToTackleBox(tackleBoxId: String, lureId: String) {
        tackleBoxDao.upsertTackleBoxLure(
            TackleBoxLureEntity(
                tackleBoxId = tackleBoxId,
                lureId =lureId)
        )
    }
    suspend fun removeLureFromTackleBox(tackleBoxId: String, lureId: String) {
        tackleBoxDao.deleteTackleBoxLure(
            TackleBoxLureEntity(
                tackleBoxId = tackleBoxId,
                lureId =lureId)
        )
    }

    // Lure Operations
    suspend fun upsertLure(lure: Lure) {
        lureDao.upsertLure(lure.toEntity())
    }
    suspend fun deleteLure(lure: Lure) {
        lureDao.deleteLure(lure.toEntity())
    }
    suspend fun insertLureColor(lureColor: LureColor) {
        lureDao.insertLureColor(lureColor.toEntity())
    }
    suspend fun updateLureColor(lureColor: LureColor) {
        lureDao.upsertLureColor(lureColor.toEntity())
    }
    suspend fun deleteLureColor(lureColor: LureColor) {
        lureDao.deleteLureColor(lureColor.toEntity())
    }

    // Bait Operations
    suspend fun addBait(bait: Bait) {
        baitDao.insertBait(bait.toEntity())
    }
    suspend fun deleteBait(bait: Bait) {
        baitDao.deleteBait(bait.toEntity())
    }
    suspend fun updateBait(bait: Bait) {
        baitDao.upsertBait(bait.toEntity())
    }

    suspend fun addBaitToEvent(baitId: String, eventId: String) {
        baitDao.upsertEventBait(EventBaitEntity(eventId, baitId))
    }
    suspend fun addBaitToTrip(baitId: String, tripId: String) {
        baitDao.upsertTripBait(TripBaitEntity(tripId, baitId))
    }

    suspend fun getAllBaitsForEvent(eventId: String): List<Bait> {
        return baitDao.getAllBaitsForEvent(eventId).toBaitDomainList()
    }
    suspend fun getAllBaitsForTrip(tripId: String): List<Bait> {
        return baitDao.getAllBaitsForTrip(tripId).toBaitDomainList()
    }
    suspend fun getEventBaitsForEvent(eventId: String): List<EventBait> {
        return baitDao.getEventBaitsForEvent(eventId).toEventBaitDomainList()
    }
    suspend fun getEventBaitsForTrip(tripId: String): List<EventBait> {
        return baitDao.getEventBaitsForTrip(tripId).toEventBaitDomainList()
    }
    suspend fun getTripBaitsForTrip(tripId: String): List<TripBait> {
        return baitDao.getTripBaitsForTrip(tripId).toTripBaitDomainList()
    }

    suspend fun getAllFishingMethodsForEvent(eventId: String): List<FishingMethod> {
        return fishingMethodDao.getAllFishingMethodsForEvent(eventId).toFishingMethodDomainList()
    }
    suspend fun getAllFishingMethodsForTrip(tripId: String): List<FishingMethod> {
        return fishingMethodDao.getAllFishingMethodsForTrip(tripId).toFishingMethodDomainList()
    }
    suspend fun getEventFishingMethodsForEvent(eventId: String): List<EventFishingMethod> {
        return fishingMethodDao.getEventFishingMethodsForEvent(eventId).toEventFishingMethodDomainList()
    }
    suspend fun getEventFishingMethodsForTrip(tripId: String): List<EventFishingMethod> {
        return fishingMethodDao.getEventFishingMethodsForTrip(tripId).toEventFishingMethodDomainList()
    }
    suspend fun getTripFishingMethodsForTrip(tripId: String): List<TripFishingMethod> {
        return fishingMethodDao.getTripFishingMethodsForTrip(tripId).toTripFishingMethodDomainList()
    }

    suspend fun findOrCreateBait(item: Bait): InsertResult<Bait> {
        // Check for existing ID and equality
        val existingId = baitDao.getBaitById(item.id)
        return if ((existingId != null) && (existingId.toDomain() == item)) {
            InsertResult(item, false)
        } else {
            // Check for existing name and equality
            val existingData = baitDao.getBaitByName(item.name)
            if ((existingData != null) && (existingData.toDomain() == item)) {
                InsertResult(existingData.toDomain(), false)
            } else {
                // Determine if existing ID be used or if a new one needed
                if (existingId != null) {
                    val newObject = item.copy(id = UUID.randomUUID().toString())
                    addBait(newObject)
                    InsertResult(newObject, true)
                } else {
                    addBait(item)
                    InsertResult(item, true)
                }
            }
        }
    }

    suspend fun addFishingMethod(item: FishingMethod) {
        fishingMethodDao.insertFishingMethod(item.toEntity())
    }
    suspend fun deleteFishingMethod(item: FishingMethod) {
        fishingMethodDao.deleteFishingMethod(item.toEntity())
    }
    suspend fun updateFishingMethod(item: FishingMethod) {
        fishingMethodDao.upsertFishingMethod(item.toEntity())
    }

    suspend fun addFishingMethodToEvent(fishingMethodId: String, eventId: String) {
        fishingMethodDao.upsertEventFishingMethod(EventFishingMethodEntity(eventId, fishingMethodId))
    }
    suspend fun addFishingMethodToTrip(fishingMethodId: String, tripId: String) {
        fishingMethodDao.upsertTripFishingMethod(TripFishingMethodEntity(tripId, fishingMethodId))
    }

    suspend fun findOrCreateFishingMethod(item: FishingMethod): InsertResult<FishingMethod> {
        // Check for existing ID and equality
        val existingId = fishingMethodDao.getFishingMethodById(item.id)
        return if ((existingId != null) && (existingId.toDomain() == item)) {
            InsertResult(item, false)
        } else {
            // Check for existing name and equality
            val existingData = fishingMethodDao.getFishingMethodByName(item.name)
            if ((existingData != null) && (existingData.toDomain() == item)) {
                InsertResult(existingData.toDomain(), false)
            } else {
                // Determine if existing ID be used or if a new one needed
                if (existingId != null) {
                    val newObject = item.copy(id = UUID.randomUUID().toString())
                    addFishingMethod(newObject)
                    InsertResult(newObject, true)
                } else {
                    addFishingMethod(item)
                    InsertResult(item, true)
                }
            }
        }
    }


    // TODO move to fisherman repo
    suspend fun getFishermanById(id: String): Fisherman? {
        return fishermanDao.getFishermanById(id)?.toDomain()
    }
    fun getTackleBox(id: String): Flow<TackleBox?> {
        return tackleBoxDao.getTackleBox(id).map { entity -> entity?.toDomain() }
    }
    suspend fun updateTackleBox(tackleBox: TackleBox) {
        tackleBoxDao.updateTackleBox(tackleBox.toEntity())
    }
}