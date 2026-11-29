package com.funjim.fishstory.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.funjim.fishstory.database.entity.LureEntity
import com.funjim.fishstory.database.entity.LureEntityWithColors
import com.funjim.fishstory.database.entity.TackleBoxEntity
import com.funjim.fishstory.database.entity.TackleBoxLureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TackleBoxDao {
    // CRUD operations
    @Delete
    suspend fun deleteTackleBox(tackleBox: TackleBoxEntity)
    @Insert(onConflict = OnConflictStrategy.Companion.ABORT)
    suspend fun insertTackleBox(tackleBox: TackleBoxEntity)
    @Update
    suspend fun updateTackleBox(tackleBox: TackleBoxEntity)
    @Upsert
    suspend fun upsertTackleBox(tackleBox: TackleBoxEntity)

    @Query("DELETE FROM tackle_box_table")
    suspend fun deleteAllTackleBoxes()

    // CRUD operations for TackleBox-Lure cross-references
    @Delete
    suspend fun deleteTackleBoxLure(crossRef: TackleBoxLureEntity)
    @Upsert
    suspend fun upsertTackleBoxLure(crossRef: TackleBoxLureEntity)
    @Query("DELETE FROM tackle_box_lure")
    suspend fun deleteAllTackleBoxLures()

    // Single object queries
    @Query("SELECT * FROM tackle_box_table WHERE id = :id")
    fun getTackleBox(id: String): Flow<TackleBoxEntity?>
    @Query("SELECT * FROM tackle_box_table WHERE id = :id")
    suspend fun getTackleBoxById(id: String): TackleBoxEntity?
    @Query("SELECT * FROM tackle_box_table WHERE name = :name AND fishermanId = :fishermanId LIMIT 1")
    suspend fun getTackleBoxByName(
        name: String,
        fishermanId: String
    ): TackleBoxEntity?

    // Multiple object queries
    @Query("SELECT * FROM tackle_box_table")
    fun getAllTackleBoxes(): Flow<List<TackleBoxEntity>>
    @Query("SELECT * FROM tackle_box_lure")
    fun getAllTackleBoxLures(): Flow<List<TackleBoxLureEntity>>

    @Query("SELECT * FROM tackle_box_table")
    suspend fun getAllTackleBoxesList(): List<TackleBoxEntity>
    @Query("""
        SELECT tackle_box_table.* FROM tackle_box_table
        INNER JOIN event_fisherman ON tackle_box_table.id = event_fisherman.tackleBoxId
        WHERE event_fisherman.eventId = :eventId
    """)
    suspend fun getAllTackleBoxesForEvent(eventId: String): List<TackleBoxEntity>
    @Query("""
    SELECT tackle_box_table.* FROM tackle_box_table
    INNER JOIN trip_fisherman ON tackle_box_table.id = trip_fisherman.tackleBoxId
    WHERE trip_fisherman.tripId = :tripId
    UNION
    SELECT tackle_box_table.* FROM tackle_box_table
    INNER JOIN event_fisherman ON tackle_box_table.id = event_fisherman.tackleBoxId
    INNER JOIN event_table ON event_fisherman.eventId = event_table.id
    WHERE event_table.tripId = :tripId
    ORDER BY name ASC
""")
    suspend fun getAllTackleBoxesForTrip(tripId: String): List<TackleBoxEntity>

    @Query("SELECT * FROM tackle_box_lure")
    suspend fun getAllTackleBoxLuresList(): List<TackleBoxLureEntity>
    @Query("""
        SELECT tackle_box_lure.* FROM tackle_box_lure
        INNER JOIN event_fisherman ON tackle_box_lure.tackleBoxId = event_fisherman.tackleBoxId
        WHERE event_fisherman.eventId = :eventId
    """)
    suspend fun getTackleBoxLuresForEvent(eventId: String): List<TackleBoxLureEntity>
    @Query("""
        SELECT tackle_box_lure.* FROM tackle_box_lure
        INNER JOIN trip_fisherman ON tackle_box_lure.tackleBoxId = trip_fisherman.tackleBoxId
        WHERE trip_fisherman.tripId = :tripId
        UNION
        SELECT tackle_box_lure.* FROM tackle_box_lure
        INNER JOIN event_fisherman ON tackle_box_lure.tackleBoxId = event_fisherman.tackleBoxId
        INNER JOIN event_table ON event_fisherman.eventId = event_table.id
        WHERE event_table.tripId = :tripId
    """)
    suspend fun getTackleBoxLuresForTrip(tripId: String): List<TackleBoxLureEntity>

    // Special Queries
    @Query("SELECT * FROM tackle_box_table WHERE fishermanId = :fishermanId LIMIT 1")
    suspend fun getExistingTackleBoxForFisherman(fishermanId: String): TackleBoxEntity?

    @Query("SELECT * FROM tackle_box_table WHERE name = :name AND fishermanId = :fishermanId LIMIT 1")
    suspend fun getExistingTackleBoxForFishermanByName(name: String, fishermanId: String): TackleBoxEntity?

    @Query("SELECT * FROM tackle_box_table WHERE fishermanId = :fishermanId")
    fun getTackleBoxesForFisherman(fishermanId: String): Flow<List<TackleBoxEntity>>

    @Query("""
    SELECT * FROM tackle_box_table 
    WHERE id IN (
        SELECT tackleBoxId FROM event_fisherman 
        WHERE eventId = :eventId AND fishermanId = :fishermanId
    )
    LIMIT 1
""")
    fun getTackleBoxForFishermanOnEvent(
        fishermanId: String,
        eventId: String
    ): Flow<TackleBoxEntity?>
    @Query("""
    SELECT * FROM tackle_box_table 
    WHERE id IN (
        SELECT tackleBoxId FROM trip_fisherman 
        WHERE tripId = :tripId AND fishermanId = :fishermanId
    )
    LIMIT 1
""")
    fun getTackleBoxForFishermanOnTrip(
        fishermanId: String,
        tripId: String
    ): Flow<TackleBoxEntity?>

    @Transaction
    suspend fun getOrCreate(fishermanId: String, name: String): String {
        val existingTackleBox = getExistingTackleBoxForFishermanByName(name, fishermanId)
        if (existingTackleBox != null) {
            return existingTackleBox.id
        }

        val newTackleBox = TackleBoxEntity(fishermanId = fishermanId, name = name)
        upsertTackleBox(newTackleBox)
        return newTackleBox.id
    }

    @Transaction
    @Query("""
        SELECT lure_table.* FROM lure_table
        INNER JOIN tackle_box_lure ON lure_table.id = tackle_box_lure.lureId
        WHERE tackle_box_lure.tackleBoxId = :tackleBoxId
    """)
    fun getLuresInTackleBox(tackleBoxId: String): Flow<List<LureEntityWithColors>>

    @Query("""
        SELECT lure_table.* FROM lure_table
        INNER JOIN tackle_box_lure ON lure_table.id = tackle_box_lure.lureId
        INNER JOIN tackle_box_table ON tackle_box_lure.tackleBoxId = tackle_box_table.id
        WHERE tackle_box_table.fishermanId = :fishermanId
    """)
    fun getLuresForFisherman(fishermanId: String): Flow<List<LureEntity>>
}