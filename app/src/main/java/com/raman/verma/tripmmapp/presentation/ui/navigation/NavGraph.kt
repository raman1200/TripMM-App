package com.raman.verma.tripmmapp.presentation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.presentation.ui.screens.home.HomeScreen
import com.raman.verma.tripmmapp.presentation.ui.screens.home.add_trip.AddTripScreen
import com.raman.verma.tripmmapp.presentation.ui.screens.settlement.SettlementScreen
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.TripDetailScreen
import kotlin.reflect.typeOf

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {

    NavHost(
        navController = navController,
        startDestination = Dest.HomeScreen
    ) {

        composable<Dest.HomeScreen> {
            HomeScreen(
                onCreateTripClick = { navController.navigate(Dest.AddTripScreen) },
                onTripClick = { tripWithMembers ->
                    navController.navigate(Dest.TripDetailScreen(tripWithMembers))
                }
            )
        }

        composable<Dest.TripDetailScreen>(
            typeMap = mapOf(
                typeOf<TripWithMembers>() to CustomNavType(TripWithMembers.serializer())
            )
        ) {
            val tripWithMembers = it.toRoute<Dest.TripDetailScreen>().tripWithMembers
            TripDetailScreen(
                tripWithMembers = tripWithMembers,
                onBackClick = { navController.popBackStack() },
                onNavigateToSettlements = { navController.navigate(Dest.SettlementScreen(tripWithMembers.trip.id)) }
            )
        }
        composable<Dest.AddTripScreen> {
            AddTripScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable<Dest.SettlementScreen> {
            val tripId = it.toRoute<Dest.SettlementScreen>().tripId
            SettlementScreen(
                tripId = tripId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

    }

}