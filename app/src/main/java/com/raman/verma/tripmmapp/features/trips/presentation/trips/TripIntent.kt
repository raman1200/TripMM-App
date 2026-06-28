package com.raman.verma.tripmmapp.features.trips.presentation.trips


sealed interface TripIntent {
    object LoadTrips: TripIntent
}