package com.homemanagement.composting.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.homemanagement.composting.ui.components.HomeTopAppBar
import com.homemanagement.composting.ui.navigation.HomeManagementNavHost
import com.homemanagement.composting.viewmodel.HomeViewModel

@Composable
fun HomeManagementApp(
    homeViewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { HomeTopAppBar() }
    ) { innerPadding ->
        HomeManagementNavHost(
            homeViewModel = homeViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
