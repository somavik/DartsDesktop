package hu.somavik.darts

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.runBlocking

fun main() {
    // A kiszálló táblázatot indulás előtt betöltjük, így a játék közben már rendelkezésre áll
    runBlocking { loadCheckoutTable() }

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Darts 501",
            // A felület álló elrendezésre készült, ezért keskeny, magas ablakkal indul
            state = rememberWindowState(width = 480.dp, height = 900.dp)
        ) {
            App()
        }
    }
}
