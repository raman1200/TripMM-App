package com.raman.verma.tripmmapp.features.members.data.repository

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.members.data.local.MemberLocalDataSource
import com.raman.verma.tripmmapp.features.members.data.mapper.toMemberData
import com.raman.verma.tripmmapp.features.members.data.mapper.toMemberEntity
import com.raman.verma.tripmmapp.features.members.domain.models.MemberData
import com.raman.verma.tripmmapp.features.members.domain.repository.MemberRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MemberRepositoryImpl @Inject constructor(private val memberLocalDataSource: MemberLocalDataSource): MemberRepository {
    override fun streamAllMembers(): Flow<DataResult<List<MemberData>>> {
        return memberLocalDataSource.streamAllMembers().map { result ->
            when (result) {
                is DataResult.Success -> {
                    val domainList = result.data.map { it.toMemberData() }
                    DataResult.Success(domainList)
                }

                is DataResult.Failure -> {
                    DataResult.Failure(result.message, result.throwable)
                }
            }
        }

    }

    override suspend fun insertMembers(members: List<MemberData>): DataResult<List<Long>> {
        return memberLocalDataSource.insertMembers(members.map { member -> member.toMemberEntity() })
    }
}