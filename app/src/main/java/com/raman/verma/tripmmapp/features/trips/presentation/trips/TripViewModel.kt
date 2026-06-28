package com.raman.verma.tripmmapp.features.trips.presentation.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.trips.domain.useCases.StreamAllTripWithMembersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripsViewModel @Inject constructor(
    private val streamAllTripWithMembersUseCase: StreamAllTripWithMembersUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow<TripUiState>(TripUiState())
    val uiState = _uiState.asStateFlow()

    fun handleIntent(intent: TripIntent) {
        when(intent) {
            TripIntent.LoadTrips -> handleAction(TripAction.StreamAllTripWithMembers)
        }
    }

    private fun handleAction(action: TripAction) {
        when (action) {
            TripAction.StreamAllTripWithMembers -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true) }
                    streamAllTripWithMembersUseCase.invoke().collectLatest { result ->
                        when (result) {
                            is DataResult.Failure ->  _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                            is DataResult.Success ->  _uiState.update { it.copy(isLoading = false, errorMessage = null, trips = result.data) }
                        }
                    }
                }
            }
        }
    }

}