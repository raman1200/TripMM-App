package com.raman.verma.tripmmapp.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    @Transaction
    @Query("SELECT * FROM trips ORDER BY createdAt DESC")
    fun getTripsWithMembers(): Flow<List<TripWithMembers>>

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :tripId")
    suspend fun getTripWithMembers(tripId: Long): TripWithMembers

    @Transaction
    suspend fun insertTripWithMembers(tripWithMembers: TripWithMembers) {
        val tripId = insertTrip(tripWithMembers.trip)
        val updatedMembers =
            tripWithMembers.members.map { it.copy(tripId = tripId) }  // provided generated trip id
        insertMembers(updatedMembers)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(data: TripData): Long

    @Update
    suspend fun updateTrip(data: TripData)

    @Delete
    suspend fun deleteTrip(data: TripData)

    @Query("SELECT * FROM trips ORDER BY createdAt DESC")
    fun getAllTrips(): Flow<List<TripData>>

    @Query("SELECT * FROM trips WHERE id = :tripId")
    fun getTripById(tripId: Long): TripData?


    // members operation
    /**
     * Get active member count for a trip
     */
    @Query("SELECT COUNT(*) FROM members WHERE tripId = :tripId AND isActive = 1")
    fun getActiveMemberCountByTrip(tripId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(data: MemberData)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(data: List<MemberData>)

    @Update
    suspend fun updateMember(data: MemberData)

    @Delete
    suspend fun deleteMember(data: MemberData)

    /**
     * Get all members for a trip
     */
    @Query("SELECT * FROM members WHERE tripId = :tripId ORDER BY name ASC")
    fun getMembersByTrip(tripId: Long): Flow<List<MemberData>>

    /**
     * Get member by ID
     */
    @Query("SELECT * FROM members WHERE id = :memberId")
    suspend fun getMemberById(memberId: Long): MemberData?
}