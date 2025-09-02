package com.example.equalizer.viewmodel

import com.example.equalizer.data.SavedPlayer
import com.example.equalizer.data.model.Hand
import com.example.equalizer.data.model.PlayerType
import com.example.equalizer.game.GameState
import com.example.equalizer.game.IGameViewModelPreview
import com.example.equalizer.utils.Constants.GAME_DEFAULT_POINT_LIMIT
import com.example.equalizer.utils.Debug
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class FakeGameViewModelForPreview(
    initialGameState: GameState,
    initialSavedPlayers: List<SavedPlayer> = listOf(SavedPlayer("PreviewUser", "👤", PlayerType.LOCAL)),
    initialPointLimit: Int = GAME_DEFAULT_POINT_LIMIT,
    initialDebug: Debug = Debug()
) : IGameViewModelPreview {
    private val _gameState = MutableStateFlow(initialGameState)
    override val gameState: StateFlow<GameState> = _gameState

    private val _savedPlayers = MutableStateFlow(initialSavedPlayers)
    override val savedPlayers: StateFlow<List<SavedPlayer>> = _savedPlayers

    private val _savedPointLimit = MutableStateFlow(initialPointLimit)
    override val savedPointLimit: StateFlow<Int> = _savedPointLimit

    private val _savedDebug = MutableStateFlow(initialDebug)
    override val savedDebug: StateFlow<Debug> = _savedDebug


    override fun updateGameState(newState: GameState) {
        _gameState.value = newState
    }

    override fun updatePlayerHand(playerIndex: Int, newHand: Hand) {
        // No-op for preview (implement if you want interaction in the preview)
    }

    override fun savePlayers(players: List<SavedPlayer>) {
        _savedPlayers.value = players
    }

    override fun savePointLimit(limit: Int) {
        _savedPointLimit.value = limit
    }

    override fun saveDebug(debug: Debug) {
        _savedDebug.value = debug
    }

}
