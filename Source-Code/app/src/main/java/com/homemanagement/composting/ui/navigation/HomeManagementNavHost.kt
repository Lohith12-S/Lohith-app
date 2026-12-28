package com.homemanagement.composting.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.homemanagement.composting.ui.screens.HomeScreen
import com.homemanagement.composting.viewmodel.HomeViewModel

@Composable
fun HomeManagementNavHost(
    homeViewModel: HomeViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(route = Screen.Home.route) {
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            HomeScreen(uiState = uiState)
        }
    }
}
