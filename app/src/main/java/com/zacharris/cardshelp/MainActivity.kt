package com.zacharris.cardshelp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zacharris.cardshelp.screens.EvaluateHandScreen
import com.zacharris.cardshelp.screens.ViewPastHandsScreen
import com.zacharris.cardshelp.ui.theme.CardsHelpTheme
import com.zacharris.cardshelp.viewModels.evaluateHandViewModel
import com.zacharris.cardshelp.viewModels.evaluateHandViewModelFactory
import com.zacharris.cardshelp.viewModels.viewPastHandsViewModel
import com.zacharris.cardshelp.viewModels.viewPastHandsViewModelFactory
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // light status/nav bar icons, since the app is always dark
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            CardsHelpTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }
}

@Serializable
object evaluateHandScreen

@Serializable
object viewPastHandsScreen


@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val evaluateHandVM: evaluateHandViewModel = viewModel(factory = evaluateHandViewModelFactory())
    val viewPastHandsVM: viewPastHandsViewModel = viewModel(factory = viewPastHandsViewModelFactory())

    NavHost(
        navController = navController,
        startDestination = evaluateHandScreen,
        modifier = modifier
    ) {
        composable<evaluateHandScreen> {
            EvaluateHandScreen(
                viewModel = evaluateHandVM,
                onOpenViewPastHands = { navController.navigate(viewPastHandsScreen) }
            )
        }
        composable<viewPastHandsScreen> {
            ViewPastHandsScreen(
                viewModel = viewPastHandsVM,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
