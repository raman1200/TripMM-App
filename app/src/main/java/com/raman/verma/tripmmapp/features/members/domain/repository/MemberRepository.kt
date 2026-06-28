package com.raman.verma.tripmmapp.features.members.domain.repository

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.members.domain.models.MemberData
import kotlinx.coroutines.flow.Flow

interface MemberRepository {
    fun streamAllMembers(): Flow<DataResult<List<MemberData>>>

    suspend fun insertMembers(members: List<MemberData>): DataResult<List<Long>>
}