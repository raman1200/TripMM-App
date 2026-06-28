package com.raman.verma.tripmmapp.core.navigation

import kotlinx.serialization.Serializable

sealed interface TripExRoute {
    sealed interface Tab: TripExRoute
    sealed interface Screen: TripExRoute

    @Serializable object Home : Tab
    @Serializable object Trips : Tab
    @Serializable object Stats : Tab
    @Serializable object Settings : Tab

    @Serializable data class AddTrip(val tripId: String? = null) : Screen
}