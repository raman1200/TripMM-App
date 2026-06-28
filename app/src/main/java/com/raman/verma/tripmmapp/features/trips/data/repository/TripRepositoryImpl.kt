package com.raman.verma.tripmmapp.features.trips.data.repository

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.trips.data.local.TripLocalDataSource
import com.raman.verma.tripmmapp.features.trips.data.mapper.toTripEntity
import com.raman.verma.tripmmapp.features.trips.data.mapper.toTripWithMembers
import com.raman.verma.tripmmapp.features.trips.domain.models.CreateTripRequest
import com.raman.verma.tripmmapp.features.trips.domain.models.TripWithMembersData
import com.raman.verma.tripmmapp.features.trips.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TripRepositoryImpl @Inject constructor(private val tripLocalDataSource: TripLocalDataSource): TripRepository {
    override fun streamAllTripWithMembers(): Flow<DataResult<List<TripWithMembersData>>> {
        return tripLocalDataSource.streamAllTripWithMembers().map { result ->
            when (result) {
                is DataResult.Success -> {
                    val domainList = result.data.map { it.toTripWithMembers() }
                    DataResult.Success(domainList)
                }

                is DataResult.Failure -> {
                    DataResult.Failure(result.message, result.throwable)
                }
            }
        }
    }

    override suspend fun createTrip(request: CreateTripRequest): DataResult<Long> {
        return tripLocalDataSource.createTrip(
            trip = request.trip.toTripEntity(),
            memberIds = request.memberIds,
        )
    }
}