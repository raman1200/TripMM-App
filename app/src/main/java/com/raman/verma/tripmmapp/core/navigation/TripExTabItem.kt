package com.raman.verma.tripmmapp.core.navigation

import androidx.annotation.StringRes
import com.raman.verma.tripmmapp.R

data class TripExTabItem(
    val route: TripExRoute.Tab,
    val icon: Int,
    @StringRes val labelRes: Int,
)

val TRIPEX_TABS = listOf(
    TripExTabItem(TripExRoute.Home, R.drawable.tab_home, R.string.tab_home),
    TripExTabItem(TripExRoute.Trips, R.drawable.tab_trips, R.string.tab_trips),
    TripExTabItem(TripExRoute.Stats, R.drawable.tab_stats, R.string.tab_stats),
    TripExTabItem(TripExRoute.Settings, R.drawable.tab_settings, R.string.tab_settings),
)