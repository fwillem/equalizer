package com.example.equalizer.clock

// Identifies the player whose clock can run.
enum class PlayerId { A, B }

// Per-player clock data.
data class ClockState(
    val totalMs: Long = 0L,        // Accumulated time over the whole game
    val turnMs: Long = 0L,         // Time for the current turn only
    val running: Boolean = false,  // True if this player's clock is currently ticking
    val lostOnTime: Boolean = false,
    val moves: Int = 0             // 🆕 number of completed moves
)

// UI-facing state for both clocks.
data class ClocksUiState(
    val limitMs: Long,             // e.g. 30 minutes => 30 * 60_000
    val active: PlayerId?,         // Whose turn is running (null when finished or idle)
    val paused: Boolean = false,   // True when clocks are paused
    val a: ClockState,
    val b: ClockState
) {
    companion object {
        fun initial(
            limitMs: Long,
            start: PlayerId = PlayerId.A,
            paused: Boolean = false
        ) = ClocksUiState(
            limitMs = limitMs,
            active = start,
            paused = paused,
            a = ClockState(running = start == PlayerId.A),
            b = ClockState(running = start == PlayerId.B),
        )

        /**
         * Idle state: both clocks zeroed, nobody active, not paused.
         * Used by Reset so the next tap starts the game.
         */
        fun idle(limitMs: Long) = ClocksUiState(
            limitMs = limitMs,
            active = null,
            paused = false,
            a = ClockState(),
            b = ClockState()
        )
    }
}
