package com.funjim.fishstory.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(
    tableName = "fish_table",
    foreignKeys = [
        ForeignKey(
            entity = BaitEntity::class,
            parentColumns = ["id"],
            childColumns = ["baitId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = BodyOfWaterEntity::class,
            parentColumns = ["id"],
            childColumns = ["bodyOfWaterId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FishermanEntity::class,
            parentColumns = ["id"],
            childColumns = ["fishermanId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FishingMethodEntity::class,
            parentColumns = ["id"],
            childColumns = ["fishingMethodId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = LureEntity::class,
            parentColumns = ["id"],
            childColumns = ["lureId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = SpeciesEntity::class,
            parentColumns = ["id"],
            childColumns = ["speciesId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WaterEntity::class,
            parentColumns = ["id"],
            childColumns = ["waterId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = WeatherEntity::class,
            parentColumns = ["id"],
            childColumns = ["weatherId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["baitId"]),
        Index(value = ["bodyOfWaterId"]),
        Index(value = ["eventId"]),
        Index(value = ["eventId", "timestamp"]),
        Index(value = ["fishermanId"]),
        Index(value = ["fishingMethodId"]),
        Index(value = ["lureId"]),
        Index(value = ["speciesId"]),
        Index(value = ["timestamp"]),
        Index(value = ["tripId"]),
        Index(value = ["tripId", "timestamp"]),
        Index(value = ["waterId"]),
        Index(value = ["weatherId"])
    ]
)
data class FishEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val speciesId: String,
    val fishermanId: String,
    val tripId: String,
    val eventId: String,
    val caughtCount: Int = 0,
    val keptCount: Int = 0,
    val lureId: String? = null,
    val baitId: String? = null,
    val fishingMethodId: String? = null,
    val length: Long? = null,
    val weight: Long? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val bodyOfWaterId: String? = null,
    val waterId: String? = null,
    val weatherId: String? = null,
    val holeNumber: Int? = null,
    val isLocked: Boolean = false,
    val isFavorite: Boolean = false
)

data class FishEntityWithPhotos(
    @Embedded val fish: FishEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "parentId"
    )
    val photos: List<FishPhotoEntity>
)

data class FishEntityWithDetails(
    @Embedded val fish: FishEntity,
    @Relation(
        parentColumn = "speciesId",
        entityColumn = "id"
    )
    val species: SpeciesEntity,
    @Relation(
        parentColumn = "fishermanId",
        entityColumn = "id"
    )
    val fisherman: FishermanEntity,
    @Relation(
        parentColumn = "tripId",
        entityColumn = "id"
    )
    val trip: TripEntity,
    @Relation(
        parentColumn = "eventId",
        entityColumn = "id"
    )
    val event: EventEntity,
    @Relation(
        entity = LureEntity::class,
        parentColumn = "lureId",
        entityColumn = "id"
    )
    val lure: LureEntityWithColors?,
    @Relation(
        entity = BaitEntity::class,
        parentColumn = "baitId",
        entityColumn = "id"
    )
    val bait: BaitEntity?,
    @Relation(
        entity = FishingMethodEntity::class,
        parentColumn = "fishingMethodId",
        entityColumn = "id"
    )
    val fishingMethod: FishingMethodEntity?,
    @Relation(
        entity = BodyOfWaterEntity::class,
        parentColumn = "bodyOfWaterId",
        entityColumn = "id"
    )
    val bodyOfWater: BodyOfWaterEntity?,
    @Relation(
        entity = WaterEntity::class,
        parentColumn = "waterId",
        entityColumn = "id"
    )
    val water: WaterEntityWithDetails?,
    @Relation(
        entity = WeatherEntity::class,
        parentColumn = "weatherId",
        entityColumn = "id"
    )
    val weather: WeatherEntityWithDetails?,
    val noteCount: Int = 0,
    val photoCount: Int = 0
)

data class FishCountsEntity(
    val totalCaught: Int = 0,
    val totalKept: Int = 0,
    val totalTargetCaught: Int = 0,
    val totalTargetKept: Int = 0,
    val bodyOfWaterCount: Int = 0,
    val eventCount: Int = 0,
    val fishermanCount: Int = 0,
    val lureCount: Int = 0,
    val tripCount: Int = 0,
)

data class TripEntityWithCounts(
    @Embedded val trip: TripEntity,
    val totalCaught: Int = 0,
    val totalKept: Int = 0
)

data class EventEntityWithCounts(
    @Embedded val event: EventEntity,
    val totalCaught: Int = 0,
    val totalKept: Int = 0
)

data class FishermanEntityWithCounts(
    @Embedded val fisherman: FishermanEntity,
    val totalCaught: Int = 0,
    val totalKept: Int = 0
)

data class SpeciesEntityWithCounts(
    @Embedded val species: SpeciesEntity,
    val totalCaught: Int = 0,
    val totalKept: Int = 0
)

data class LureEntityWithCounts(
    @Embedded val lure: LureEntityWithColors,
    val totalCaught: Int = 0,
    val totalKept: Int = 0
)
