package com.raman.verma.tripmmapp.features.members.data.local

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.members.data.model.MemberEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MemberLocalDataSourceImpl @Inject constructor(private val memberDao: MemberDao): MemberLocalDataSource {
    override fun streamAllMembers(): Flow<DataResult<List<MemberEntity>>> {
        return memberDao.streamAllMembers().map { rawList ->
            DataResult.Success(rawList) as DataResult<List<MemberEntity>>
        }.catch { throwable ->
            emit(DataResult.Failure("Database stream failed", throwable))
        }
    }

    override suspend fun insertMembers(members: List<MemberEntity>): DataResult<List<Long>> {
        return try {
            val id = memberDao.insertMembers(members)
            DataResult.Success(id)
        } catch (e: Exception) {
            DataResult.Failure(message = "Member insertion failed", throwable = e)
        }
    }

}