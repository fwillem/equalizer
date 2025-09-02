package com.example.equalizer.game

import com.example.equalizer.data.model.Card
import com.example.equalizer.data.model.Player


interface IGameActions {
        fun initialize(viewModel: GameViewModel)
        fun startNewGame(selectedPlayers: List<Player>, selectedPointLimit: Int, doNotAutoPlayAI: Boolean,aiTimerDuration: Int)
        fun startNewRound()
        fun playCombination(selectedCards: List<Card>, cardToKeep: Card?)
        fun skipTurn()
        fun getAIMove()
        fun processSkip()
       // fun withdrawCardsFromMat(cardsToWithdraw: List<Card>)

    }

