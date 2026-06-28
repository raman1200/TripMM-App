package com.raman.verma.tripmmapp.features.trips.data.mapper

import com.raman.verma.tripmmapp.features.members.data.mapper.toMemberData
import com.raman.verma.tripmmapp.features.trips.data.model.TripEntity
import com.raman.verma.tripmmapp.features.trips.data.model.TripWithMembersRoom
import com.raman.verma.tripmmapp.features.trips.domain.models.TripData
import com.raman.verma.tripmmapp.features.trips.domain.models.TripStatus
import com.raman.verma.tripmmapp.features.trips.domain.models.TripWithMembersData

fun TripEntity.toTripData() = TripData(
    id = id,
    name = name,
    createdAt = createdAt,
    endAt = endAt,
    status = TripStatus.fromValue(status)
)
fun TripData.toTripEntity() = TripEntity(
    id = id,
    name = name,
    createdAt = createdAt,
    endAt = endAt,
    status = status.value
)

fun TripWithMembersRoom.toTripWithMembers() = TripWithMembersData(
    trip = trip.toTripData(),
    members = members.map { member -> member.toMemberData() }
)


