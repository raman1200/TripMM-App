package com.raman.verma.tripmmapp.features.trips.presentation.create

import com.raman.verma.tripmmapp.features.members.domain.models.MemberData
import com.raman.verma.tripmmapp.features.trips.domain.models.CreateTripRequest

sealed interface CreateAction {

    data object StreamAllMembers: CreateAction
    data class ValidateAndInsertMembers(val members: List<MemberData>): CreateAction
    data class ValidateAndInsertTripWithMembers(val request: CreateTripRequest): CreateAction
}