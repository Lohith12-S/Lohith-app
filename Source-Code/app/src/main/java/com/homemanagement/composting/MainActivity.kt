package com.homemanagement.composting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.homemanagement.composting.ui.HomeManagementApp
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.viewmodel.HomeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as HomeManagementApplication).appContainer

        setContent {
            HomeManagementTheme {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.factory(appContainer)
                )
                HomeManagementApp(homeViewModel = homeViewModel)
            }
        }
    }
}
