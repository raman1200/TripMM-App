package com.raman.verma.tripmmapp.features.members.domain.useCases

import com.raman.verma.tripmmapp.features.members.domain.repository.MemberRepository
import javax.inject.Inject

class StreamAllMembersUseCase @Inject constructor(private val memberRepository: MemberRepository) {
    operator fun invoke() = memberRepository.streamAllMembers()
}