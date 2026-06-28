package com.raman.verma.tripmmapp.features.trips.domain.models

import com.raman.verma.tripmmapp.features.members.domain.models.MemberData

data class TripWithMembersData(
    val trip: TripData,
    val members: List<MemberData>
)