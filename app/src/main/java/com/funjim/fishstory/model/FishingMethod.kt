package com.funjim.fishstory.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class FishingMethod(
    val id: String = UUID.randomUUID().toString(),
    val name: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true

        if (other !is FishingMethod) return false

        return this.name == other.name
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        return result
    }
}

@Serializable
data class EventFishingMethod(
    val eventId: String,
    val fishingMethodId: String
)

@Serializable
data class TripFishingMethod(
    val tripId: String,
    val fishingMethodId: String
)

data class FishingMethodSummary(
    val fishingMethod: FishingMethod,
    val fishCaught: Int,
    val fishKept: Int,
    val targetFishCaught: Int,
    val targetFishKept: Int,
    val largestFish: Long,
    val smallestFish: Long
)
