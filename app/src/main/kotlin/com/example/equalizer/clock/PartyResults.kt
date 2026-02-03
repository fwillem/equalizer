package com.example.equalizer.clock
import kotlinx.serialization.Serializable
import java.util.Date


@Serializable
data class PartyResult (
    val partyDateMs : Long, // Kotlin dates are non serializable
    val aPlayName: String,
    val bPlayName: String,
    val totalDuration : Long,
    val pausesDuration : Long,
    val effectivePlayDuration : Long,
    val aAvgMs : Long, // Average play time of A
    val bAvgMs : Long, // Average play time of B
    val aPlayMs: Long, // Total play time of A
    val bPlayMs: Long, // Total play time of B
    val aMoves: Int, // Total of moves of A
    val bMoves: Int, // Total of moves of B
    val winner : PlayerId?,
    val aScore: Int = 0,
    val bScore: Int = 0,
    val starter: PlayerId? = null // Who started the game? (Added in Schema v2)
)

