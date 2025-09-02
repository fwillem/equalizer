package com.example.equalizer.clock

enum class PlayerId { A, B }

data class ClockState(
    val totalMs: Long = 0L,        // accumulated over the whole game
    val turnMs: Long = 0L,         // time spent on the current turn only
    val running: Boolean = false,  // true if this player's clock is currently ticking
    val lostOnTime: Boolean = false
)

data class ClocksUiState(
    val limitMs: Long,             // e.g. 30.minutes.inWholeMilliseconds
    val active: PlayerId?,         // whose turn is running (null when paused/finished)
    val a: ClockState,
    val b: ClockState
) {
    companion object {
        fun initial(limitMs: Long, start: PlayerId = PlayerId.A) = ClocksUiState(
            limitMs = limitMs,
            active = start,
            a = ClockState(running = start == PlayerId.A),
            b = ClockState(running = start == PlayerId.B),
        )
    }
}
