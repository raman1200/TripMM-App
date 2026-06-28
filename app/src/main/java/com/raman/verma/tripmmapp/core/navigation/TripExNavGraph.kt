package com.raman.verma.tripmmapp.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.raman.verma.tripmmapp.features.home.presentation.HomeScreen
import com.raman.verma.tripmmapp.features.settings.presentation.SettingsScreen
import com.raman.verma.tripmmapp.features.stats.presentation.StatsScreen
import com.raman.verma.tripmmapp.features.trips.presentation.trips.TripsScreen

@Composable
fun TripExNavGraph(navController: NavHostController) {

    NavHost(navController = navController, startDestination = TripExRoute.Home) {

        composable<TripExRoute.Home> { HomeScreen() }
        composable<TripExRoute.Trips> { TripsScreen() }
        composable<TripExRoute.Stats> { StatsScreen() }
        composable<TripExRoute.Settings> { SettingsScreen() }

    }
}