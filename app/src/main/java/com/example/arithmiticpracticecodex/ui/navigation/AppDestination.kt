package com.example.arithmiticpracticecodex.ui.navigation

sealed class AppDestination(val route: String) {
    data object Home : AppDestination("home")
    data object ModeDetail : AppDestination("mode/{modeId}") {
        const val MODE_ID_KEY = "modeId"
        fun createRoute(modeId: String) = "mode/$modeId"
    }
    data object Practice : AppDestination("practice")
    data object Summary : AppDestination("summary")
    data object Progress : AppDestination("progress")
}
