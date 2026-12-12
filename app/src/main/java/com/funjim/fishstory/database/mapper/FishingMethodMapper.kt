package com.funjim.fishstory.database.mapper

import com.funjim.fishstory.database.entity.EventFishingMethodEntity
import com.funjim.fishstory.database.entity.FishingMethodEntity
import com.funjim.fishstory.database.entity.FishingMethodSummaryEntity
import com.funjim.fishstory.database.entity.TripFishingMethodEntity
import com.funjim.fishstory.model.EventFishingMethod
import com.funjim.fishstory.model.FishingMethod
import com.funjim.fishstory.model.FishingMethodSummary
import com.funjim.fishstory.model.TripFishingMethod

fun FishingMethodEntity.toDomain(): FishingMethod {
    return FishingMethod(
        id = id,
        name = name
    )
}
fun List<FishingMethodEntity>.toFishingMethodDomainList(): List<FishingMethod> {
    return map { it.toDomain() }
}
fun FishingMethod.toEntity(): FishingMethodEntity {
    return FishingMethodEntity(
        id = id,
        name = name
    )
}

fun EventFishingMethodEntity.toDomain(): EventFishingMethod {
    return EventFishingMethod(
        eventId = eventId,
        fishingMethodId = fishingMethodId
    )
}
fun List<EventFishingMethodEntity>.toEventFishingMethodDomainList(): List<EventFishingMethod> {
    return map { it.toDomain() }
}
fun EventFishingMethod.toEntity(): EventFishingMethodEntity {
    return EventFishingMethodEntity(
        eventId = eventId,
        fishingMethodId = fishingMethodId
    )
}

fun TripFishingMethodEntity.toDomain(): TripFishingMethod {
    return TripFishingMethod(
        tripId = tripId,
        fishingMethodId = fishingMethodId
    )
}
fun List<TripFishingMethodEntity>.toTripFishingMethodDomainList(): List<TripFishingMethod> {
    return map { it.toDomain() }
}
fun TripFishingMethod.toEntity(): TripFishingMethodEntity {
    return TripFishingMethodEntity(
        tripId = tripId,
        fishingMethodId = fishingMethodId
    )
}

fun FishingMethodSummaryEntity.toDomain(): FishingMethodSummary {
    return FishingMethodSummary(
        fishingMethod = fishingMethod.toDomain(),
        fishCaught = fishCaught,
        fishKept = fishKept,
        targetFishCaught = targetFishCaught,
        targetFishKept = targetFishKept,
        largestFish = largestFish,
        smallestFish = smallestFish
    )
}
fun List<FishingMethodSummaryEntity>.toFishingMethodSummaryDomainList(): List<FishingMethodSummary> {
    return map { it.toDomain() }
}
fun FishingMethodSummary.toEntity(): FishingMethodSummaryEntity {
    return FishingMethodSummaryEntity(
        fishingMethod = fishingMethod.toEntity(),
        fishCaught = fishCaught,
        fishKept = fishKept,
        targetFishCaught = targetFishCaught,
        targetFishKept = targetFishKept,
        largestFish = largestFish,
        smallestFish = smallestFish
    )
}