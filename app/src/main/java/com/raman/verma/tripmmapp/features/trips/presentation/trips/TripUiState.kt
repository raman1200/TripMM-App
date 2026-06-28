package com.raman.verma.tripmmapp.features.trips.presentation.trips

import com.raman.verma.tripmmapp.features.trips.domain.models.TripWithMembersData

data class TripUiState(
    val isLoading: Boolean = false,
    val trips: List<TripWithMembersData> = emptyList(),
    val errorMessage: String? = null
)