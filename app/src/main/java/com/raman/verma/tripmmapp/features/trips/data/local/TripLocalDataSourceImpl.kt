package com.raman.verma.tripmmapp.features.trips.data.local

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.trips.data.model.TripEntity
import com.raman.verma.tripmmapp.features.trips.data.model.TripWithMembersRoom
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TripLocalDataSourceImpl @Inject constructor(private val tripDao: TripDao): TripLocalDataSource {
    override fun streamAllTripWithMembers(): Flow<DataResult<List<TripWithMembersRoom>>> {
        return tripDao.streamAllTripsWithMembers()
            .map { rawList ->
                DataResult.Success(rawList) as DataResult<List<TripWithMembersRoom>>
            }
            .catch { throwable ->
                emit(DataResult.Failure("Database stream failed", throwable))
            }
    }

    override suspend fun createTrip(trip: TripEntity,  memberIds: List<Long>): DataResult<Long> {
        return try {
            val id = tripDao.insertTripWithMembers(trip, memberIds)
            DataResult.Success(id)
        } catch (e: Exception) {
            DataResult.Failure(message = "Database trip creation failed", throwable = e)
        }
    }
}