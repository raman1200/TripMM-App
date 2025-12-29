package com.raman.verma.tripmmapp.data.repository.impl

import com.raman.verma.tripmmapp.data.db.dao.TripDao
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.data.models.TripStatus
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.data.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TripRepositoryImpl @Inject constructor(
    private val tripDao: TripDao,
) : TripRepository {

    override suspend fun addTrip(trip: TripData) {
        tripDao.insertTrip(trip)
    }

    override suspend fun updateTrip(trip: TripData) {
        tripDao.updateTrip(trip)
    }

    override suspend fun deleteTrip(trip: TripData) {
        tripDao.deleteTrip(trip)
    }

    override fun getTrips(): Flow<List<TripData>> = tripDao.getAllTrips()

    override suspend fun addMembers(list: List<MemberData>) {
        tripDao.insertMembers(list)
    }

    override suspend fun updateMember(member: MemberData) {
        tripDao.updateMember(member)
    }

    override suspend fun deleteMember(member: MemberData) {
        tripDao.deleteMember(member)
    }

    override fun getMembersByTrip(tripId: Long): Flow<List<MemberData>> =
        tripDao.getMembersByTrip(tripId)

    override suspend fun insertTripWithMembers(tripWithMembers: TripWithMembers) {
        tripDao.insertTripWithMembers(tripWithMembers)
    }

    override fun getTripsWithMembers(): Flow<List<TripWithMembers>> = tripDao.getTripsWithMembers()

    override suspend fun getTripWithMembers(tripId: Long): TripWithMembers =
        tripDao.getTripWithMembers(tripId)

    fun computeStatus(trip: TripData, currentTime: Long = System.currentTimeMillis()): String {
        return when {
            trip.status == TripStatus.CANCELLED -> TripStatus.CANCELLED
            trip.endAt != 0L && currentTime > trip.endAt -> TripStatus.COMPLETED
            currentTime >= trip.createdAt -> TripStatus.ONGOING
            currentTime < trip.createdAt -> TripStatus.UPCOMING
            else -> trip.status
        }
    }
}