package com.aile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.aile.ui.home.HomeRoute
import com.aile.ui.home.HomeViewModel
import com.aile.ui.theme.AileTheme

class MainActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by lazy {
        val appContainer = (application as AileApplication).appContainer
        ViewModelProvider(this, appContainer.homeViewModelFactory)[HomeViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AileTheme {
                HomeRoute(viewModel = homeViewModel)
            }
        }
    }
}