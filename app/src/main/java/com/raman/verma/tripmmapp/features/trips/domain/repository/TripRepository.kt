package com.raman.verma.tripmmapp.features.trips.domain.repository

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.trips.domain.models.CreateTripRequest
import com.raman.verma.tripmmapp.features.trips.domain.models.TripWithMembersData
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun streamAllTripWithMembers() : Flow<DataResult<List<TripWithMembersData>>>

    suspend fun createTrip(request: CreateTripRequest): DataResult<Long>
}