package com.example.equalizer.game

import com.example.equalizer.data.model.Card
import com.example.equalizer.data.model.Player
import kotlinx.coroutines.flow.StateFlow

interface IGameStateProvider {
    val gameState: StateFlow<GameState>
    fun isGameOver(): Boolean
    fun getGameWinners(): List<Player>
    fun getPlayerRankings(): List<Pair<Player, Int>>
    fun getPlayerHandScores(): List<Pair<Player, Int>>
    fun getCurrentPlayerHandSize(): Int
    fun isCurrentPlayerLocal(): Boolean
    fun currentPlayerHasValidCombination(): Boolean
    fun isValidMove(selectedCards: List<Card>): Boolean
    fun hasPlayedAllRemainingCards(): Boolean
}
