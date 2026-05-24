package com.raman.verma.tripmmapp.presentation.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripsUiState(
    val isLoading: Boolean = true,
    val trips: List<TripWithMembers> = emptyList()
)

@HiltViewModel
class TripViewModel @Inject constructor(
    private val tripRepository: TripRepository
) : ViewModel() {

    val tripsUiState = tripRepository.getTripsWithMembers()
        .map { trips ->
            TripsUiState(
                isLoading = false,
                trips = trips
            )
        }
        .onStart {
            emit(TripsUiState(isLoading = true))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            TripsUiState()
        )

    fun addTripWithMembers(tripWithMembers: TripWithMembers) {
        viewModelScope.launch(Dispatchers.IO) {
            tripRepository.insertTripWithMembers(tripWithMembers)
        }
    }

    fun deleteTrip(trip: TripData) {
        viewModelScope.launch(Dispatchers.IO) {
            tripRepository.deleteTrip(trip)
        }
    }

}