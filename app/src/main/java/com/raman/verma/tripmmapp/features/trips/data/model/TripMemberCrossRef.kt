package com.raman.verma.tripmmapp.features.trips.data.model

import androidx.room.Entity

@Entity(
    tableName = "trip_member_cross_ref",
    primaryKeys = ["tripId", "memberId"]
)
data class TripMemberCrossRef(
    val tripId: Long,
    val memberId: Long
)
