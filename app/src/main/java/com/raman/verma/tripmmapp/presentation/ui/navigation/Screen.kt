package com.raman.verma.tripmmapp.presentation.ui.navigation

import com.raman.verma.tripmmapp.data.models.TripWithMembers
import kotlinx.serialization.Serializable

sealed interface Dest {

    @Serializable
    data object HomeScreen : Dest

    @Serializable
    data class TripDetailScreen(val tripWithMembers: TripWithMembers) : Dest

    @Serializable
    data object AddTripScreen : Dest

    @Serializable
    data class SettlementScreen(val tripId: Long) : Dest

}