package hu.somavik.darts

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import darts.shared.generated.resources.Res
import hu.somavik.darts.data.CheckoutLoader
import hu.somavik.darts.ui.navigation.AppNavigation
import hu.somavik.darts.ui.theme.DartsTheme
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** A kiszálló táblázat betöltése az erőforrásokból; indulás előtt kell meghívni. */
@OptIn(ExperimentalResourceApi::class)
suspend fun loadCheckoutTable() {
    CheckoutLoader.load(Res.readBytes("files/darts_checkout_table.csv").decodeToString())
}

@Composable
fun App() {
    DartsTheme {
        Scaffold { innerPadding ->
            AppNavigation(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}
