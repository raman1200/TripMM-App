package com.raman.verma.tripmmapp.features.trips.presentation.create

import com.raman.verma.tripmmapp.features.members.domain.models.MemberData
import com.raman.verma.tripmmapp.features.trips.domain.models.CreateTripRequest

sealed interface CreateIntent {
    data class CreateMember(val members: List<MemberData>): CreateIntent
    data class CreateTrip(val request: CreateTripRequest): CreateIntent
}