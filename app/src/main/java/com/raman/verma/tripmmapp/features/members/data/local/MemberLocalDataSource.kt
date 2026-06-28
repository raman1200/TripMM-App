package com.raman.verma.tripmmapp.features.members.data.local

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.members.data.model.MemberEntity
import kotlinx.coroutines.flow.Flow

interface MemberLocalDataSource {

    fun streamAllMembers(): Flow<DataResult<List<MemberEntity>>>

    suspend fun insertMembers(members: List<MemberEntity>): DataResult<List<Long>>
}