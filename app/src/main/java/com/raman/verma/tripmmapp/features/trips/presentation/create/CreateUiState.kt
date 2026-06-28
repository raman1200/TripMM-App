package com.raman.verma.tripmmapp.features.trips.presentation.create

import com.raman.verma.tripmmapp.features.members.domain.models.MemberData

data class CreateUiState(

    val availableMembers: List<MemberData> = emptyList(),
    val selectedMembers: List<MemberData> = emptyList(),

    val isLoading: Boolean = false,
)