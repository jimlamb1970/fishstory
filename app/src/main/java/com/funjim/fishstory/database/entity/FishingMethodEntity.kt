package com.funjim.fishstory.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "fishing_method_table",
    indices = [Index(value = ["name"], unique = true)]
)
data class FishingMethodEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String
)

@Serializable
@Entity(
    tableName = "event_fishing_method",
    primaryKeys = ["eventId", "fishingMethodId"],
    indices = [
        Index(value = ["eventId"]),
        Index(value = ["fishingMethodId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FishingMethodEntity::class,
            parentColumns = ["id"],
            childColumns = ["fishingMethodId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EventFishingMethodEntity(
    val eventId: String,
    val fishingMethodId: String
)

@Serializable
@Entity(
    tableName = "trip_fishing_method",
    primaryKeys = ["tripId", "fishingMethodId"],
    indices = [
        Index(value = ["tripId"]),
        Index(value = ["fishingMethodId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FishingMethodEntity::class,
            parentColumns = ["id"],
            childColumns = ["fishingMethodId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TripFishingMethodEntity(
    val tripId: String,
    val fishingMethodId: String
)

data class FishingMethodSummaryEntity(
    @Embedded val fishingMethod: FishingMethodEntity,

    val fishCaught: Int,
    val fishKept: Int,
    val targetFishCaught: Int,
    val targetFishKept: Int,

    val largestFish: Long,
    val smallestFish: Long
)
