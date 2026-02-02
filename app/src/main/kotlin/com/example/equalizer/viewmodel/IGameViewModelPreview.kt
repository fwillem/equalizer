package com.example.equalizer.game

import com.example.equalizer.clock.PartyResult
import com.example.equalizer.data.SavedPlayer
import com.example.equalizer.data.model.Hand
import com.example.equalizer.utils.Debug
import kotlinx.coroutines.flow.StateFlow

interface IGameViewModelPreview {
    val gameState: StateFlow<GameState>
    val savedPlayers: StateFlow<List<SavedPlayer>>
    val savedPartyResults: StateFlow<List<PartyResult>>
    val savedPointLimit: StateFlow<Int>
    val savedDebug : StateFlow<Debug>
    val activeHistoryStore: StateFlow<Int>

    // Methods that MainScreen needs to call
    fun updateGameState(newState: GameState)
    fun updatePlayerHand(playerIndex: Int, newHand: Hand)
    fun savePlayers(players: List<SavedPlayer>)
    fun savePointLimit(limit: Int)
    fun saveDebug (debug: Debug)
    fun appendPartyResult(result: PartyResult)
    fun savePartyResults(partyResults: List<PartyResult>)
    fun saveActiveHistoryStore(store: Int)


    // Add any other methods from GameViewModel that MainScreen directly calls
    // and that your FakeGameViewModelForPreview would need to implement.
    // For now, the above cover what's visible in your current GameViewModel.
}
