package com.raman.verma.tripmmapp.data.repository

import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import kotlinx.coroutines.flow.Flow

interface TripRepository {

    // Trip operations
    suspend fun addTrip(trip: TripData)
    suspend fun updateTrip(trip: TripData)
    suspend fun deleteTrip(trip: TripData)
    fun getTrips(): Flow<List<TripData>>

    // Member operations
    suspend fun addMembers(list: List<MemberData>)
    suspend fun updateMember(member: MemberData)
    suspend fun deleteMember(member: MemberData)
    fun getMembersByTrip(tripId: Long): Flow<List<MemberData>>

    // Trip member operations
    suspend fun insertTripWithMembers(tripWithMembers: TripWithMembers)
    fun getTripsWithMembers(): Flow<List<TripWithMembers>>
    suspend fun getTripWithMembers(tripId: Long): TripWithMembers
}