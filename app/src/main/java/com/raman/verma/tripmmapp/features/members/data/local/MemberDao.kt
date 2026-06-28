package com.raman.verma.tripmmapp.features.members.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.raman.verma.tripmmapp.features.members.data.model.MemberEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<MemberEntity>): List<Long>

    @Query("SELECT * FROM members ORDER BY name COLLATE NOCASE ASC")
    fun streamAllMembers(): Flow<List<MemberEntity>>

}