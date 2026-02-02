package com.example.equalizer.clock

// Identifies the player whose clock can run.
enum class PlayerId { A, B }

// Per-player clock data.
data class ClockState(
    val totalMs: Long = 0L,        // Accumulated time over the whole game
    val turnMs: Long = 0L,         // Time for the current turn only
    val running: Boolean = false,  // True if this player's clock is currently ticking
    val lostOnTime: Boolean = false,
    val moves: Int = 0,            // 🟠 number of completed moves
    val name: String? = null,      // 🟠 name of the player
)

// UI-facing state for both clocks.
data class ClocksUiState(
    val limitMs: Long,             // e.g. 30 minutes => 30 * 60_000
    val active: PlayerId?,         // Whose turn is running (null when finished or idle)
    val paused: Boolean = false,   // True when clocks are paused
    val totalElapsedMs: Long = 0L, // Total elapsed time for the game (source of truth)
    val a: ClockState,
    val b: ClockState
) {
    companion object {

        // 🟠 CHANGE: add optional aName/bName so ClockManager.initialize(...) compiles
        fun initial(
            limitMs: Long,
            start: PlayerId? = null,
            paused: Boolean = false,
            aName: String? = com.example.equalizer.utils.Constants.DEFAULT_LOCAL_PLAYER_NAME,
            bName: String? = com.example.equalizer.utils.Constants.DEFAULT_SECOND_PLAYER_NAME,
        ) = ClocksUiState(
            limitMs = limitMs,
            active = start,
            paused = paused,
            a = ClockState(running = start == PlayerId.A, name = aName),
            b = ClockState(running = start == PlayerId.B, name = bName),
        )

        // 🟢 ADD: needed because ClockManager uses ClocksUiState.idle(...)
        fun idle(limitMs: Long) = ClocksUiState(
            limitMs = limitMs,
            active = null,
            paused = false,
            a = ClockState(),
            b = ClockState()
        )

        /** Resets timers/moves/flags but keeps names. */
        fun resetTimers(previous: ClocksUiState, limitMs: Long = previous.limitMs) = previous.copy(
            limitMs = limitMs,
            active = null,
            paused = false,
            a = previous.a.copy(
                totalMs = 0L,
                turnMs = 0L,
                running = false,
                lostOnTime = false,
                moves = 0
                // name unchanged
            ),
            b = previous.b.copy(
                totalMs = 0L,
                turnMs = 0L,
                running = false,
                lostOnTime = false,
                moves = 0
                // name unchanged
            )
        )
    }
}
