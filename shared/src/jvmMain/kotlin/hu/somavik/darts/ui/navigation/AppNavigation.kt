package hu.somavik.darts.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.somavik.darts.data.remote.PlayerApi
import hu.somavik.darts.ui.game.GameScreen
import hu.somavik.darts.ui.setup.SetupScreen
import hu.somavik.darts.ui.setup.SetupViewModel
import hu.somavik.darts.ui.stats.StatsScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Setup) }

    // A szervercímet a Gradle adja át JVM-paraméterként (local.properties → -Ddarts.apiBaseUrl)
    val setupViewModel: SetupViewModel = viewModel {
        SetupViewModel(System.getProperty("darts.apiBaseUrl")?.takeIf { it.isNotBlank() }?.let(::PlayerApi))
    }

    when (currentScreen) {
        Screen.Setup -> SetupScreen(
            modifier = modifier,
            setupViewModel = setupViewModel,
            onStartGame = { currentScreen = Screen.Game },
            onShowStats = { currentScreen = Screen.Stats }
        )

        Screen.Game -> GameScreen(
            modifier = modifier,
            setupViewModel = setupViewModel,
            onGameEnd = { currentScreen = Screen.Setup }
        )

        Screen.Stats -> {
            val profilesState by setupViewModel.profilesState.collectAsState()
            StatsScreen(
                profilesState = profilesState,
                onRefresh = setupViewModel::loadProfiles,
                onBack = { currentScreen = Screen.Setup },
                modifier = modifier
            )
        }
    }
}
