package com.raman.verma.tripmmapp.features.members.domain.useCases

import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.members.domain.models.MemberData
import com.raman.verma.tripmmapp.features.members.domain.repository.MemberRepository
import javax.inject.Inject

class CreateMembersUseCase @Inject constructor(
    private val memberRepository: MemberRepository
) {

    suspend operator fun invoke(
        members: List<MemberData>
    ): DataResult<List<Long>> {

        if (members.isEmpty()) {
            return DataResult.Failure(
                message = "Member list cannot be empty.",
                throwable = IllegalArgumentException("Empty member list")
            )
        }

        val normalizedMembers = members.map { member ->
            member.copy(
                name = member.name.trim(),
                email = member.email.trim(),
                phone = member.phone.trim()
            )
        }

        val invalidMember =
            normalizedMembers.firstOrNull {
                it.name.isBlank()
            }

        if (invalidMember != null) {
            return DataResult.Failure(
                message = "Member name cannot be empty.",
                throwable = IllegalArgumentException("Blank member name")
            )
        }

        return memberRepository.insertMembers(
            normalizedMembers
        )
    }
}