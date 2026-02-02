package com.example.equalizer.ui


sealed class AppScreen(val route: String) {
    object Splash : AppScreen(Routes.SPLASH)
    object Landing : AppScreen(Routes.LANDING)
    object Setup : AppScreen(Routes.SETUP)
    // object Game : AppScreen(Routes.GAME) // Removed
    // object Score : AppScreen(Routes.SCORE) // Removed
    object CounterScreen : AppScreen(Routes.COUNTER_SCREEN)

    // Object to hold route constants
    object Routes {
        const val SPLASH = "splash"
        const val LANDING = "landing"
        const val SETUP = "setup"
        const val HISTORY = "history"
        const val COUNTER_SCREEN = "counter_screen"
    }
}