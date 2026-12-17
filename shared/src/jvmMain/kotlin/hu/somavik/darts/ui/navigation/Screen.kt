package hu.somavik.darts.ui.navigation

sealed interface Screen {
    data object Setup : Screen
    data object Game : Screen
    data object Stats : Screen
}
