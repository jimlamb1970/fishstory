package com.funjim.fishstory.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.MapColumn
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.funjim.fishstory.database.entity.EventFishermanEntity
import com.funjim.fishstory.database.entity.FishermanEntity
import com.funjim.fishstory.database.entity.FishermanEntityFullStatistics
import com.funjim.fishstory.database.entity.FishermanEntitySummary
import com.funjim.fishstory.database.entity.FishermanEntityWithDetails
import com.funjim.fishstory.database.entity.FishermanEntityWithTrips
import com.funjim.fishstory.database.entity.TripEntitySummary
import com.funjim.fishstory.database.entity.TripFishermanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FishermanDao {
    // CRUD operations
    @Delete
    suspend fun deleteFisherman(fisherman: FishermanEntity)
    @Query("DELETE FROM fisherman_table WHERE id = :id")
    suspend fun deleteFishermanById(id: String)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFisherman(fisherman: FishermanEntity)
    @Upsert
    suspend fun upsertFisherman(fisherman: FishermanEntity)

    @Query("DELETE FROM fisherman_table")
    suspend fun deleteAllFishermen()

    // CRUD operations for Trip Cross-References
    @Query("DELETE FROM trip_fisherman WHERE tripId = :tripId AND fishermanId = :fishermanId")
    suspend fun deleteTripFisherman(tripId: String, fishermanId: String)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTripFisherman(crossRef: TripFishermanEntity)
    @Upsert
    suspend fun upsertTripFisherman(crossRef: TripFishermanEntity)

    @Query("DELETE FROM trip_fisherman")
    suspend fun deleteAllTripFishermen()

    // CRUD operations for Event Cross-References
    @Delete
    suspend fun deleteEventFisherman(crossRef: EventFishermanEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEventFisherman(crossRef: EventFishermanEntity)
    @Upsert
    suspend fun upsertEventFisherman(crossRef: EventFishermanEntity)

    @Query("DELETE FROM event_fisherman")
    suspend fun deleteAllEventFishermen()
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEventFishermen(crossRefs: List<EventFishermanEntity>)
    @Query("""
    DELETE FROM event_fisherman 
    WHERE fishermanId = :fishermanId 
    AND eventId IN (SELECT id FROM event_table WHERE tripId = :tripId)
""")
    suspend fun deleteFishermanFromEvents(tripId: String, fishermanId: String)

    // Helper functions for adding fishermen to Events and Trips
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM trip_fisherman 
            WHERE tripId = :tripId AND fishermanId = :fishermanId
        )
    """)
    suspend fun doesTripFishermanExist(
        tripId: String,
        fishermanId: String): Boolean

    @Query("SELECT id FROM event_table WHERE tripId = :tripId")
    suspend fun getEventIdsForTrip(tripId: String): List<String>
    suspend fun addFishermanToEvent(
        eventId: String,
        fishermanId: String,
        tackleBoxId: String? = null
    ) {
        upsertEventFisherman(
            EventFishermanEntity(
                eventId = eventId,
                fishermanId = fishermanId,
                tackleBoxId = tackleBoxId
            )
        )
    }
    @Transaction
    suspend fun addFishermanToEventAndTrip(
        tripId: String,
        eventId: String,
        fishermanId: String,
        tackleBoxId: String? = null
    ) {
        upsertEventFisherman(
            EventFishermanEntity(
                eventId = eventId,
                fishermanId = fishermanId,
                tackleBoxId = tackleBoxId
            )
        )

        upsertTripFisherman(
            TripFishermanEntity(
                tripId = tripId,
                fishermanId = fishermanId,
                tackleBoxId = tackleBoxId
            )
        )
    }
    @Transaction
    suspend fun addFishermanToTrip(
        tripId: String,
        fishermanId: String,
        tackleBoxId: String? = null
    ) {
        insertTripFisherman(
            TripFishermanEntity(
                tripId = tripId,
                fishermanId = fishermanId,
                tackleBoxId = tackleBoxId
            )
        )

        val eventIds = getEventIdsForTrip(tripId)
        if (eventIds.isNotEmpty()) {
            val eventFishermen = eventIds.map { eventId ->
                EventFishermanEntity(
                    eventId = eventId,
                    fishermanId = fishermanId,
                    tackleBoxId = tackleBoxId
                )
            }
            insertEventFishermen(eventFishermen)
        }
    }
    @Transaction
    suspend fun updateTripFisherman(
        tripFisherman: TripFishermanEntity,
        includeEvents: Boolean = false
    ) {
        upsertTripFisherman(tripFisherman)

        val eventIds = getEventIdsForTrip(tripFisherman.tripId)
        if (eventIds.isNotEmpty()) {
            eventIds.forEach { eventId ->
                val eventFisherman = EventFishermanEntity(
                    eventId = eventId,
                    fishermanId = tripFisherman.fishermanId,
                    tackleBoxId = tripFisherman.tackleBoxId
                )
                upsertEventFisherman(eventFisherman)
            }
        }
    }

    @Transaction
    suspend fun removeFishermanFromTrip(tripId: String, fishermanId: String) {
        deleteTripFisherman(tripId, fishermanId)
        deleteFishermanFromEvents(tripId, fishermanId)
    }

    // Single object queries
    @Query("SELECT * FROM fisherman_table WHERE id = :id")
    fun getFisherman (id: String): Flow<FishermanEntity?>
    @Query("SELECT * FROM fisherman_table WHERE id = :id")
    suspend fun getFishermanById(id: String): FishermanEntity?
    @Query("""
        SELECT * FROM fisherman_table
        WHERE firstName = :first AND lastName = :last AND nickname = :nickname LIMIT 1
    """)
    suspend fun getFishermanByName(
        first: String,
        last: String,
        nickname: String): FishermanEntity?

    // Multiple object queries
    @Query("SELECT * FROM fisherman_table")
    fun getAllFishermen(): Flow<List<FishermanEntity>>
    @Query("""
        SELECT f.* FROM fisherman_table AS f
        JOIN event_fisherman AS sref ON f.id = sref.fishermanId
        WHERE sref.eventId = :eventId
        ORDER BY f.firstName, f.nickname, f.lastName ASC
    """)
    fun getFishermenForEvent(eventId: String): Flow<List<FishermanEntity>>
    @Query("""
        SELECT f.* FROM fisherman_table AS f
        JOIN trip_fisherman AS tref ON f.id = tref.fishermanId
        WHERE tref.tripId = :tripId 
        ORDER BY f.firstName, f.nickname, f.lastName ASC
    """)
    fun getFishermenForTrip(tripId: String): Flow<List<FishermanEntity>>

    // Multiple object queries used for import/export
    @Query("SELECT * FROM fisherman_table")
    suspend fun getAllFishermenList(): List<FishermanEntity>
    @Query("""
        SELECT f.* FROM fisherman_table AS f
        INNER JOIN event_fisherman ON f.id = event_fisherman.fishermanId
        WHERE event_fisherman.eventId = :eventId 
        UNION
        SELECT f.* FROM fisherman_table AS f
        INNER JOIN fish_table ON f.id = fish_table.fishermanId  
        WHERE fish_table.eventId = :eventId
        ORDER BY f.firstName, f.nickname, f.lastName ASC
    """)
    suspend fun getAllFishermenForEvent(eventId: String): List<FishermanEntity>
    @Query("""
    SELECT f.* FROM fisherman_table AS f
    INNER JOIN trip_fisherman ON f.id = trip_fisherman.fishermanId
    WHERE trip_fisherman.tripId = :tripId
    UNION
    SELECT f.* FROM fisherman_table AS f
    INNER JOIN event_fisherman ON f.id = event_fisherman.fishermanId
    INNER JOIN event_table ON event_fisherman.eventId = event_table.id
    WHERE event_table.tripId = :tripId
    UNION
    SELECT f.* FROM fisherman_table AS f
    INNER JOIN fish_table ON f.id = fish_table.fishermanId
    WHERE fish_table.tripId = :tripId
    ORDER BY firstName, nickname, lastName ASC
""")
    suspend fun getAllFishermenForTrip(tripId: String): List<FishermanEntity>

    @Query("SELECT * FROM trip_fisherman")
    fun getAllTripFishermen(): Flow<List<TripFishermanEntity>>

    @Query("SELECT * FROM trip_fisherman")
    suspend fun getAllTripFishermenList(): List<TripFishermanEntity>
    @Query("""
        SELECT * FROM trip_fisherman 
        WHERE tripId = :tripId
    """)
    suspend fun getTripFishermenForTrip(tripId: String): List<TripFishermanEntity>

    @Query("SELECT * FROM event_fisherman")
    fun getAllEventFishermen(): Flow<List<EventFishermanEntity>>

    @Query("SELECT * FROM event_fisherman")
    suspend fun getAllEventFishermenList(): List<EventFishermanEntity>
    @Query("""
        SELECT * FROM event_fisherman
        WHERE event_fisherman.eventId = :eventId
    """)
    suspend fun getEventFishermenForEvent(eventId: String): List<EventFishermanEntity>
    @Query("""
        SELECT event_fisherman.* FROM event_fisherman 
        INNER JOIN event_table ON event_fisherman.eventId = event_table.id
        WHERE event_table.tripId = :tripId
    """)
    suspend fun getEventFishermenForTrip(tripId: String): List<EventFishermanEntity>

    @Query("SELECT COUNT(*) FROM trip_fisherman WHERE tripId = :tripId AND tackleBoxId IS NOT NULL")
    suspend fun getTackleBoxCountForTrip(tripId: String): Int
    @Query("SELECT COUNT(*) FROM event_fisherman WHERE eventId = :eventId AND tackleBoxId IS NOT NULL")
    suspend fun getTackleBoxCountForEvent(eventId: String): Int

    @Query("UPDATE trip_fisherman SET tackleBoxId = NULL WHERE tripId = :tripId")
    suspend fun clearTackleBoxesForTrip(tripId: String)
    @Query("UPDATE event_fisherman SET tackleBoxId = NULL WHERE eventId = :eventId")
    suspend fun clearTackleBoxesForEvent(eventId: String)

    // If events also have tackle box assignments that need clearing:
    @Query("UPDATE event_fisherman SET tackleBoxId = NULL WHERE eventId IN (SELECT id FROM event_table WHERE tripId = :tripId)")
    suspend fun clearTackleBoxesForEventsInTrip(tripId: String)

    @Transaction
    @Query("SELECT * FROM fisherman_table WHERE id = :fishermanId")
    fun getFishermanWithTrips(fishermanId: String): Flow<FishermanEntityWithTrips?>
    @Transaction
    @Query("SELECT * FROM fisherman_table WHERE id = :fishermanId")
    fun getFishermanWithDetails(fishermanId: String): Flow<FishermanEntityWithDetails?>

    @Query("""
        SELECT 
            f.*,
            SUM(fish.caughtCount) AS fishCaught,
            SUM(fish.keptCount) AS fishKept,
            MAX(fish.length) AS largestFish,
            COALESCE(MIN(CASE WHEN fish.length > 0 THEN fish.length END), 0) AS smallestFish,
            (
                SELECT COALESCE(SUM(
                    CASE 
                        WHEN target.eventId IS NOT NULL THEN ft_sub.caughtCount 
                        ELSE 0 
                    END
                ), 0)
                FROM fish_table AS ft_sub
                LEFT JOIN event_target_species AS target 
                    ON ft_sub.eventId = target.eventId 
                    AND ft_sub.speciesId = target.speciesId
                WHERE ft_sub.fishermanId = f.id
            ) as targetFishCaught,
            (
                SELECT COALESCE(SUM(
                    CASE 
                        WHEN target.eventId IS NOT NULL THEN ft_sub.keptCount 
                        ELSE 0 
                    END
                ), 0)
                FROM fish_table AS ft_sub
                LEFT JOIN event_target_species AS target 
                    ON ft_sub.eventId = target.eventId 
                    AND ft_sub.speciesId = target.speciesId
                WHERE ft_sub.fishermanId = f.id
            ) as targetFishKept,
    
            (SELECT COUNT(*) FROM trip_fisherman WHERE fishermanId = f.id) AS totalTrips,
            (SELECT COUNT(*) FROM tackle_box_table WHERE fishermanId = f.id) AS totalTackleBoxes
        FROM fisherman_table AS f
        LEFT JOIN fish_table AS fish ON f.id = fish.fishermanId
        GROUP BY f.id
        ORDER BY f.firstName, f.nickname, f.lastName ASC
    """)
    fun getFishermanSummaries(): Flow<List<FishermanEntitySummary>>

    @Query("""
        SELECT 
            f.*, 
            COALESCE(SUM(fish.caughtCount), 0) AS fishCaught,
            COALESCE(SUM(fish.keptCount), 0) AS fishKept,
            COALESCE(MAX(fish.length), 0) AS largestFish,
            COALESCE(MIN(CASE WHEN fish.length > 0 THEN fish.length END), 0) AS smallestFish,
            
            -- Target species catches strictly evaluated against eventId
            COALESCE(SUM(
                CASE 
                    WHEN target.eventId IS NOT NULL THEN fish.caughtCount 
                    ELSE 0 
                END
            ), 0) AS targetFishCaught,
            
            COALESCE(SUM(
                CASE 
                    WHEN target.eventId IS NOT NULL THEN fish.keptCount 
                    ELSE 0 
                END
            ), 0) AS targetFishKept,
    
            (SELECT COUNT(*) FROM trip_fisherman WHERE fishermanId = f.id) AS totalTrips,
            (SELECT COUNT(*) FROM tackle_box_table WHERE fishermanId = f.id) AS totalTackleBoxes
        FROM fisherman_table AS f
        LEFT JOIN event_fisherman AS ef 
            ON ef.fishermanId = f.id AND ef.eventId = :eventId
        LEFT JOIN fish_table AS fish 
            ON f.id = fish.fishermanId 
            AND fish.eventId = :eventId
        LEFT JOIN event_target_species AS target 
            ON target.eventId = :eventId 
            AND target.speciesId = fish.speciesId 
        WHERE 
            (
                EXISTS (SELECT 1 FROM event_fisherman WHERE eventId = :eventId)
                AND ef.eventId = :eventId
            )
        GROUP BY f.id
        ORDER BY f.firstName, f.nickname, f.lastName ASC
    """)
    fun getEventFishermanSummaries(
        eventId: String
    ): Flow<List<FishermanEntitySummary>>

    @Query("""
        SELECT 
            f.*, 
            COALESCE(SUM(fish.caughtCount), 0) AS fishCaught,
            COALESCE(SUM(fish.keptCount), 0) AS fishKept,
            COALESCE(MAX(fish.length), 0) AS largestFish,
            COALESCE(MIN(CASE WHEN fish.length > 0 THEN fish.length END), 0) AS smallestFish,
            
            -- Target species catches strictly evaluated against eventId
            COALESCE(SUM(
                CASE 
                    WHEN target.eventId IS NOT NULL THEN fish.caughtCount 
                    ELSE 0 
                END
            ), 0) AS targetFishCaught,
            
            COALESCE(SUM(
                CASE 
                    WHEN target.eventId IS NOT NULL THEN fish.keptCount 
                    ELSE 0 
                END
            ), 0) AS targetFishKept,
    
            (SELECT COUNT(*) FROM trip_fisherman WHERE fishermanId = f.id) AS totalTrips,
            (SELECT COUNT(*) FROM tackle_box_table WHERE fishermanId = f.id) AS totalTackleBoxes
        FROM fisherman_table AS f
        LEFT JOIN trip_fisherman AS tf 
            ON tf.fishermanId = f.id AND tf.tripId = :tripId
        LEFT JOIN fish_table AS fish 
            ON f.id = fish.fishermanId 
            AND fish.tripId = :tripId
        LEFT JOIN event_target_species AS target 
            ON target.eventId = fish.eventId 
            AND target.speciesId = fish.speciesId 
        WHERE 
            (
                EXISTS (SELECT 1 FROM trip_fisherman WHERE tripId = :tripId)
                AND tf.tripId = :tripId
            )
        GROUP BY f.id
        ORDER BY f.firstName, f.nickname, f.lastName ASC
    """)
    fun getTripFishermanSummaries(
        tripId: String
    ): Flow<List<FishermanEntitySummary>>

    @Transaction
    @Query(
        """
        WITH 
        -- 1. Identify the Largest Fish for this fisherman
        LargestFish AS (
            SELECT f.length, f.timestamp, sp.name as speciesName
            FROM fish_table f
            JOIN species_table sp ON f.speciesId = sp.id
            WHERE f.fishermanId = :fId
            ORDER BY f.length DESC, f.timestamp DESC LIMIT 1
        ),
        -- 2. Identify the Smallest Fish for this fisherman
        SmallestFish AS (
            SELECT f.length, f.timestamp, sp.name as speciesName
            FROM fish_table f
            JOIN species_table sp ON f.speciesId = sp.id
            WHERE f.fishermanId = :fId AND f.length > 0
            ORDER BY f.length ASC, f.timestamp DESC LIMIT 1
        ),
        -- 3. Calculate Trip stats (Only for trips that have already started)
        TripStats AS (
            SELECT 
                t.name, t.startTime, 
                COUNT(fish.id) as catchCount,
                ROW_NUMBER() OVER (ORDER BY COUNT(fish.id) DESC, t.id DESC) as best_row,
                ROW_NUMBER() OVER (ORDER BY COUNT(fish.id) ASC, t.id DESC) as worst_row
            FROM trip_fisherman tref
            JOIN trip_table t ON tref.tripId = t.id
            LEFT JOIN fish_table fish ON t.id = fish.tripId AND fish.fishermanId = :fId
            WHERE tref.fishermanId = :fId 
              AND t.startTime <= :currentTime  -- Exclude future trips
            GROUP BY t.id
        ),
        -- 4. Calculate Event stats (Only for events that have already started)
        EventStats AS (
            SELECT 
                s.name, s.startTime, t.name as tripName,
                COUNT(fish.id) as catchCount,
                ROW_NUMBER() OVER (ORDER BY COUNT(fish.id) DESC, s.id DESC) as best_row,
                ROW_NUMBER() OVER (ORDER BY COUNT(fish.id) ASC, s.id DESC) as worst_row
            FROM event_fisherman sref
            JOIN event_table s ON sref.eventId = s.id
            JOIN trip_table t ON s.tripId = t.id
            LEFT JOIN fish_table fish ON s.id = fish.eventId AND fish.fishermanId = :fId
            WHERE sref.fishermanId = :fId 
              AND s.startTime <= :currentTime -- Exclude future events
            GROUP BY s.id
        )
        
        SELECT 
            f.*,
        
            -- Overall Totals
            (SELECT COUNT(*) FROM fish_table WHERE fishermanId = :fId) AS totalFishCaught,
            (SELECT COUNT(*) FROM trip_fisherman WHERE fishermanId = :fId) AS totalTrips,
            
            -- Largest Fish
            (SELECT length FROM LargestFish) AS largestFishLength,
            (SELECT timestamp FROM LargestFish) AS largestFishTimestamp,
            (SELECT speciesName FROM LargestFish) AS largestFishSpecies,
        
            -- Smallest Fish
            (SELECT length FROM SmallestFish) AS smallestFishLength,
            (SELECT timestamp FROM SmallestFish) AS smallestFishTimestamp,
            (SELECT speciesName FROM SmallestFish) AS smallestFishSpecies,
        
            -- Best Trip
            (SELECT catchCount FROM TripStats WHERE best_row = 1) AS mostTripCatches,
            (SELECT name FROM TripStats WHERE best_row = 1) AS bestTripName,
            (SELECT startTime FROM TripStats WHERE best_row = 1) AS bestTripTime,
        
            -- Worst Trip (Skunk Trip)
            (SELECT catchCount FROM TripStats WHERE worst_row = 1) AS fewestTripCatches,
            (SELECT name FROM TripStats WHERE worst_row = 1) AS worstTripName,
            (SELECT startTime FROM TripStats WHERE worst_row = 1) AS worstTripTime,
        
            -- Best Event
            (SELECT catchCount FROM EventStats WHERE best_row = 1) AS mostEventCatches,
            (SELECT name FROM EventStats WHERE best_row = 1) AS bestEventName,
            (SELECT tripName FROM EventStats WHERE best_row = 1) AS bestEventTripName,
            (SELECT startTime FROM EventStats WHERE best_row = 1) AS bestEventTime,
        
            -- Worst Event (Skunk Event)
            (SELECT catchCount FROM EventStats WHERE worst_row = 1) AS fewestEventCatches,
            (SELECT name FROM EventStats WHERE worst_row = 1) AS worstEventName,
            (SELECT tripName FROM EventStats WHERE worst_row = 1) AS worstEventTripName,
            (SELECT startTime FROM EventStats WHERE worst_row = 1) AS worstEventTime
        
        FROM fisherman_table AS f
        WHERE f.id = :fId
    """
    )
    fun getFishermanFullStatistics(
        fId: String,
        currentTime: Long
    ): Flow<FishermanEntityFullStatistics?>

    @Transaction
    @Query(
        """
        SELECT 
            t.*, 
            0 as eventCount,
            SUM(f.caughtCount) AS fishCaught,
            SUM(f.keptCount) AS fishKept,
            -1 as fishermanCount,
            -1 as tackleBoxCount,
            SUM(f.caughtCount) AS targetFishCaught,
            SUM(f.keptCount) AS targetFishKept
        FROM trip_table AS t
        JOIN trip_fisherman AS tref ON t.id = tref.tripId
        LEFT JOIN fish_table AS f ON t.id = f.tripId AND f.fishermanId = :fishermanId
        WHERE tref.fishermanId = :fishermanId
        GROUP BY t.id
        ORDER BY t.startTime DESC
    """
    )
    fun getTripSummariesForFisherman(fishermanId: String): Flow<List<TripEntitySummary>>

    @Transaction
    @Query(
        """
        SELECT 
            t.*, 
            0 as eventCount,
            SUM(f.caughtCount) AS fishCaught,
            SUM(f.keptCount) AS fishKept,
            -1 as fishermanCount,
            -1 as tackleBoxCount,
            SUM(
                CASE 
                    WHEN EXISTS (
                        SELECT 1 
                        FROM event_target_species AS target 
                        WHERE target.eventId = f.eventId 
                          AND target.speciesId = f.speciesId
                    ) THEN f.caughtCount 
                    ELSE 0 
                END
            ) AS targetFishCaught,
            SUM(
                CASE 
                    WHEN EXISTS (
                        SELECT 1 
                        FROM event_target_species AS target 
                        WHERE target.eventId = f.eventId 
                          AND target.speciesId = f.speciesId
                    ) THEN f.keptCount 
                    ELSE 0 
                END
            ) AS targetFishKept
        FROM trip_table AS t
        JOIN trip_fisherman AS tref ON t.id = tref.tripId
        LEFT JOIN fish_table AS f ON t.id = f.tripId AND f.fishermanId = :fishermanId
        WHERE tref.fishermanId = :fishermanId
          AND (t.startTime > :currentTime)
        GROUP BY t.id
        ORDER BY t.startTime ASC
    """
    )
    fun getUpcomingTripSummariesForFisherman(
        fishermanId: String,
        currentTime: Long
    ): Flow<List<TripEntitySummary>>

    @Transaction
    @Query(
        """
        SELECT 
            t.*, 
            0 as eventCount,
            SUM(f.caughtCount) AS fishCaught,
            SUM(f.keptCount) AS fishKept,
            -1 as fishermanCount,
            -1 as tackleBoxCount,
            SUM(
                CASE 
                    WHEN EXISTS (
                        SELECT 1 
                        FROM event_target_species AS target 
                        WHERE target.eventId = f.eventId 
                          AND target.speciesId = f.speciesId
                    ) THEN f.caughtCount 
                    ELSE 0 
                END
            ) AS targetFishCaught,
            SUM(
                CASE 
                    WHEN EXISTS (
                        SELECT 1 
                        FROM event_target_species AS target 
                        WHERE target.eventId = f.eventId 
                          AND target.speciesId = f.speciesId
                    ) THEN f.keptCount 
                    ELSE 0 
                END
            ) AS targetFishKept
        FROM trip_table AS t
        JOIN trip_fisherman AS tref ON t.id = tref.tripId
        LEFT JOIN fish_table AS f ON t.id = f.tripId AND f.fishermanId = :fishermanId
        WHERE tref.fishermanId = :fishermanId
          AND (t.startTime <= :currentTime) AND (t.endTime >= :currentTime)
        GROUP BY t.id
        ORDER BY t.startTime DESC
    """
    )
    fun getActiveTripSummariesForFisherman(fishermanId: String, currentTime: Long): Flow<List<TripEntitySummary>>

    @Transaction
    @Query(
        """
        SELECT 
            t.*, 
            0 as eventCount,
            SUM(f.caughtCount) AS fishCaught,
            SUM(f.keptCount) AS fishKept,
            -1 as fishermanCount,
            -1 as tackleBoxCount,
            SUM(
                CASE 
                    WHEN EXISTS (
                        SELECT 1 
                        FROM event_target_species AS target 
                        WHERE target.eventId = f.eventId 
                          AND target.speciesId = f.speciesId
                    ) THEN f.caughtCount 
                    ELSE 0 
                END
            ) AS targetFishCaught,
            SUM(
                CASE 
                    WHEN EXISTS (
                        SELECT 1 
                        FROM event_target_species AS target 
                        WHERE target.eventId = f.eventId 
                          AND target.speciesId = f.speciesId
                    ) THEN f.keptCount 
                    ELSE 0 
                END
            ) AS targetFishKept
        FROM trip_table AS t
        JOIN trip_fisherman AS tref ON t.id = tref.tripId
        LEFT JOIN fish_table AS f ON t.id = f.tripId AND f.fishermanId = :fishermanId
        WHERE tref.fishermanId = :fishermanId
          AND (t.endTime < :currentTime)
        GROUP BY t.id
        ORDER BY t.startTime DESC
    """
    )
    fun getPastTripSummariesForFisherman(
        fishermanId: String,
        currentTime: Long
    ): Flow<List<TripEntitySummary>>

    @Query("""
        SELECT DISTINCT f.* FROM fisherman_table AS f
        INNER JOIN fish_table ON f.id = fish_table.fishermanId 
        WHERE (:bodyOfWaterId IS NULL OR fish_table.bodyOfWaterId = :bodyOfWaterId)
          AND (:eventId IS NULL OR fish_table.eventId = :eventId)
          AND (:lureId IS NULL OR fish_table.lureId = :lureId)
          AND (:speciesId IS NULL OR fish_table.speciesId = :speciesId)
          AND (:tripId IS NULL OR fish_table.tripId = :tripId)
        GROUP BY f.id
        ORDER BY f.firstName, f.nickname, f.lastName ASC
    """)
    fun getFishermenWithFish(
        bodyOfWaterId: String? = null,
        eventId: String? = null,
        lureId: String? = null,
        speciesId: String? = null,
        tripId: String? = null
    ): Flow<List<FishermanEntity>>

    @Query("""
    SELECT fishermanId, tackleBoxId 
    FROM trip_fisherman 
    WHERE tripId = :tripId
""")
    fun getTripTackleBoxMap(tripId: String): Flow<Map<
            @MapColumn(columnName = "fishermanId") String,
            @MapColumn(columnName = "tackleBoxId") String?
            >>

    @Query(
        """
    SELECT fishermanId, tackleBoxId 
    FROM event_fisherman 
    WHERE eventId = :eventId
"""
    )
    fun getEventTackleBoxMap(eventId: String): Flow<Map<
            @MapColumn(columnName = "fishermanId") String,
            @MapColumn(columnName = "tackleBoxId") String?
            >>
}

