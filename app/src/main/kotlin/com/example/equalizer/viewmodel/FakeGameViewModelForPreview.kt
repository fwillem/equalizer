package com.example.equalizer.viewmodel

import com.example.equalizer.clock.PartyResult
import com.example.equalizer.clock.PlayerId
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
    initialPartyResults: List<PartyResult> = listOf(
        PartyResult(
            partyDateMs = System.currentTimeMillis(),
            aPlayName = "Alice",
            bPlayName = "Bob",
            totalDuration = 12 * 60_000L,
            pausesDuration = 1 * 60_000L,
            effectivePlayDuration = 11 * 60_000L,
            aAvgMs = 25_000L,
            bAvgMs = 28_000L,
            aPlayMs = 5 * 60_000L,
            bPlayMs = 6 * 60_000L,
            aMoves = 12,
            bMoves = 11,
            winner = PlayerId.A
        )),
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

    private val _savedPartyResults = MutableStateFlow(initialPartyResults)
    override val savedPartyResults: StateFlow<List<PartyResult>> = _savedPartyResults

    private val _activeHistoryStore = MutableStateFlow(1)
    override val activeHistoryStore: StateFlow<Int> = _activeHistoryStore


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

    override fun appendPartyResult(result: PartyResult) {
        _savedPartyResults.value = _savedPartyResults.value + result

    }

    override fun savePartyResults(partyResults: List<PartyResult>) {
        _savedPartyResults.value = partyResults
    }

    override fun saveActiveHistoryStore(store: Int) {
        _activeHistoryStore.value = store
    }

}
