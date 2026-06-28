package com.raman.verma.tripmmapp.features.trips.presentation.trips

sealed interface TripAction {
    object StreamAllTripWithMembers: TripAction
}