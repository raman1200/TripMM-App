package com.raman.verma.tripmmapp.features.trips.presentation.create

sealed interface CreateTripEffect {
    data object MemberInserted : CreateTripEffect
    data object TripCreated : CreateTripEffect
    data class ShowSnackbar(val message: String) : CreateTripEffect
}