package com.example.equalizer.utils

// ✅ Constants file to centralize all game and UI constants.
object Constants {

    // UI General
    const val SPLASH_SCREEN_TIMEOUT = 4000L

    // APP CONSTANTS
    const val DATASTORE_NAME = "nido_preferences"
    const val MAX_PARTY_RESULTS = 50

    // Defaults
    const val DEFAULT_LOCAL_PLAYER_NAME = "Player 1"
    const val DEFAULT_LOCAL_PLAYER_AVATAR = "👤"
    const val DEFAULT_SECOND_PLAYER_NAME = "Player 2"
    const val DEFAULT_SECOND_PLAYER_AVATAR = "🤖"
    
    // Legacy / Unused but kept for build
    const val GAME_DEFAULT_POINT_LIMIT = 15
    const val GAME_MAX_POINT_LIMIT = 50

    const val DB_NAME = "nido_game"
}
