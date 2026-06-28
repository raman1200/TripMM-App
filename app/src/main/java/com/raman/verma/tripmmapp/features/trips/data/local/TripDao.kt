package com.raman.verma.tripmmapp.features.trips.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.raman.verma.tripmmapp.features.trips.data.model.TripEntity
import com.raman.verma.tripmmapp.features.trips.data.model.TripMemberCrossRef
import com.raman.verma.tripmmapp.features.trips.data.model.TripWithMembersRoom
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllTripMemberCrossRef(crossRefs: List<TripMemberCrossRef>)

    @Transaction
    suspend fun insertTripWithMembers(trip: TripEntity, memberIds: List<Long>): Long {
        val tripId = insertTrip(trip)

        val crossRefs = memberIds.map { memberId ->
            TripMemberCrossRef(tripId, memberId)
        }

        insertAllTripMemberCrossRef(crossRefs)

        return tripId
    }


    @Transaction
    @Query("SELECT * FROM trips ORDER BY createdAt DESC")
    fun streamAllTripsWithMembers(): Flow<List<TripWithMembersRoom>>
}