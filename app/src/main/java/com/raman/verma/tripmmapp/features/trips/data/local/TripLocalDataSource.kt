package com.raman.verma.tripmmapp.features.trips.data.local

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.trips.data.model.TripEntity
import com.raman.verma.tripmmapp.features.trips.data.model.TripWithMembersRoom
import kotlinx.coroutines.flow.Flow

interface TripLocalDataSource {
    fun streamAllTripWithMembers(): Flow<DataResult<List<TripWithMembersRoom>>>
    suspend fun createTrip(trip: TripEntity, memberIds: List<Long>): DataResult<Long>
}