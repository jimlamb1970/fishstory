package com.funjim.fishstory.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.funjim.fishstory.database.entity.EventFishingMethodEntity
import com.funjim.fishstory.database.entity.FishingMethodEntity
import com.funjim.fishstory.database.entity.TripFishingMethodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FishingMethodDao {
    // CRUD operations
    @Delete
    suspend fun deleteFishingMethod(fishingMethod: FishingMethodEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFishingMethod(fishingMethod: FishingMethodEntity)
    @Upsert
    suspend fun upsertFishingMethod(fishingMethod: FishingMethodEntity)
    @Query("DELETE FROM fishing_method_table")
    suspend fun deleteAllFishingMethods()

    // CRUD operations for Trip Cross-References
    @Query("DELETE FROM trip_fishing_method WHERE tripId = :tripId AND fishingMethodId = :fishingMethodId")
    suspend fun deleteFishingMethodForTrip(tripId: String, fishingMethodId: String)
    @Upsert
    suspend fun upsertTripFishingMethod(crossRef: TripFishingMethodEntity)
    @Query("DELETE FROM trip_fishing_method")
    suspend fun deleteAllTripFishingMethods()

    // CRUD operations for Event Cross-References
    @Query("DELETE FROM event_fishing_method WHERE eventId = :eventId AND fishingMethodId = :fishingMethodId")
    suspend fun deleteFishingMethodForEvent(eventId: String, fishingMethodId: String)
    @Upsert
    suspend fun upsertEventFishingMethod(crossRef: EventFishingMethodEntity)
    @Query("DELETE FROM event_fishing_method WHERE eventId IN (:eventIds) AND fishingMethodId = :fishingMethodId")
    suspend fun deleteFishingMethodForEvents(eventIds: List<String>, fishingMethodId: String)
    @Upsert
    suspend fun upsertFishingMethodForEvents(crossRefs: List<EventFishingMethodEntity>)
    @Query("DELETE FROM event_fishing_method")
    suspend fun deleteAllEventFishingMethods()

    // Single object queries
    @Query("SELECT * FROM fishing_method_table WHERE id = :id")
    fun getFishingMethod (id: String): Flow<FishingMethodEntity?>
    @Query("SELECT * FROM fishing_method_table WHERE id = :id LIMIT 1")
    suspend fun getFishingMethodById(id: String): FishingMethodEntity?
    @Query("SELECT * FROM fishing_method_table WHERE name = :name LIMIT 1")
    suspend fun getFishingMethodByName(name: String): FishingMethodEntity?

    // Multiple object queries
    @Query("SELECT * FROM fishing_method_table ORDER BY name ASC")
    fun getAllFishingMethods(): Flow<List<FishingMethodEntity>>
    @Query("""
        SELECT fishing_method_table.* FROM fishing_method_table
        INNER JOIN event_fishing_method ON fishing_method_table.id = event_fishing_method.fishingMethodId
        WHERE event_fishing_method.eventId = :eventId
        ORDER BY name ASC
        """)
    fun getFishingMethodsForEvent(eventId: String): Flow<List<FishingMethodEntity>>
    @Query("""
        SELECT DISTINCT fishing_method_table.* FROM fishing_method_table
        INNER JOIN trip_fishing_method ON fishing_method_table.id = trip_fishing_method.fishingMethodId
        WHERE trip_fishing_method.tripId = :tripId
        ORDER BY name ASC
        """)
    fun getFishingMethodsForTrip(tripId: String): Flow<List<FishingMethodEntity>>

    // Multiple object Trip Cross-References queries
    @Query("SELECT * FROM trip_fishing_method")
    fun getAllTripFishingMethods(): Flow<List<TripFishingMethodEntity>>

    // Multiple object Event Cross-References queries
    @Query("SELECT * FROM event_fishing_method")
    fun getAllEventFishingMethods(): Flow<List<EventFishingMethodEntity>>

    // Multiple object queries used for import/export
    @Query("SELECT * FROM fishing_method_table ORDER BY name ASC")
    suspend fun getAllFishingMethodsList(): List<FishingMethodEntity>
    @Query("""
        SELECT fishing_method_table.* FROM fishing_method_table
        INNER JOIN event_fishing_method ON fishing_method_table.id = event_fishing_method.fishingMethodId
        WHERE event_fishing_method.eventId = :eventId
        UNION
        SELECT fishing_method_table.* FROM fishing_method_table 
        INNER JOIN fish_table ON fishing_method_table.id = fish_table.fishingMethodId  
        WHERE fish_table.eventId = :eventId
        ORDER BY name ASC
    """)
    suspend fun getAllFishingMethodsForEvent(eventId: String): List<FishingMethodEntity>
    @Query("""
    SELECT fishing_method_table.* FROM fishing_method_table
    INNER JOIN trip_fishing_method ON fishing_method_table.id = trip_fishing_method.fishingMethodId
    WHERE trip_fishing_method.tripId = :tripId
    UNION
    SELECT fishing_method_table.* FROM fishing_method_table
    INNER JOIN event_fishing_method ON fishing_method_table.id = event_fishing_method.fishingMethodId
    INNER JOIN event_table ON event_fishing_method.eventId = event_table.id
    WHERE event_table.tripId = :tripId
    UNION
    SELECT fishing_method_table.* FROM fishing_method_table
    INNER JOIN fish_table ON fishing_method_table.id = fish_table.fishingMethodId
    WHERE fish_table.tripId = :tripId
    ORDER BY name ASC
""")
    suspend fun getAllFishingMethodsForTrip(tripId: String): List<FishingMethodEntity>

    // Multiple object Trip Cross-References queries for import/export
    @Query("SELECT * FROM trip_fishing_method")
    suspend fun getAllTripFishingMethodsList(): List<TripFishingMethodEntity>
    @Query("""
        SELECT trip_fishing_method.* FROM trip_fishing_method WHERE tripId = :tripId
    """)
    suspend fun getTripFishingMethodsForTrip(tripId: String): List<TripFishingMethodEntity>

    // Multiple object Event Cross-References queries for import/export
    @Query("SELECT * FROM event_fishing_method")
    suspend fun getAllEventFishingMethodsList(): List<EventFishingMethodEntity>
    @Query("""
        SELECT event_fishing_method.* FROM event_fishing_method WHERE eventId = :eventId
    """)
    suspend fun getEventFishingMethodsForEvent(eventId: String): List<EventFishingMethodEntity>
    @Query("""
        SELECT event_fishing_method.* FROM event_fishing_method 
        INNER JOIN event_table ON event_fishing_method.eventId = event_table.id
        WHERE event_table.tripId = :tripId
    """)
    suspend fun getEventFishingMethodsForTrip(tripId: String): List<EventFishingMethodEntity>

    // Specialized queries
    @Query("""
        SELECT DISTINCT fishing_method_table.* FROM fishing_method_table 
        INNER JOIN fish_table ON fishing_method_table.id = fish_table.fishingMethodId  
        WHERE (:eventId IS NULL OR fish_table.eventId = :eventId)
          AND (:fishermanId IS NULL OR fish_table.fishermanId = :fishermanId)
          AND (:lureId IS NULL OR fish_table.lureId = :lureId)
          AND (:speciesId IS NULL OR fish_table.speciesId = :speciesId)
          AND (:tripId IS NULL OR fish_table.tripId = :tripId)
        ORDER BY name ASC
    """)
    fun getFishingMethodsWithFish(
        eventId: String?,
        fishermanId: String?,
        lureId: String?,
        speciesId: String? = null,
        tripId: String?): Flow<List<FishingMethodEntity>>
}