@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.raman.verma.tripmmapp

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.raman.verma.tripmmapp.core.navigation.TripExNavGraph
import com.raman.verma.tripmmapp.core.navigation.TripExWrapperUi

@Composable
fun TripExApp(navController: NavHostController  = rememberNavController()) {
    TripExWrapperUi(navController) {
        TripExNavGraph(navController)
    }
}


