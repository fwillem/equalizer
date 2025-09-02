package com.example.equalizer.clock

import android.os.SystemClock
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class ClockManager( // you can also embed these fields directly in your GameManager
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) {

    private val _ui = MutableStateFlow(ClocksUiState.initial(limitMs = 30L * 60_000L)) // 30 min default
    val ui: StateFlow<ClocksUiState> = _ui

    private var ticker: Job? = null

    /** Start (or restart) clocks with a new limit and a starting player. */
    fun start(limitMinutes: Int = 30, start: PlayerId = PlayerId.A) {
        stopTicker()
        _ui.value = ClocksUiState.initial(limitMs = limitMinutes * 60_000L, start = start)
        startTickerIfNeeded()
    }

    /** Player pressed their button → we flip to the other player. */
    fun onPlayerPressed(player: PlayerId) {
        val cur = _ui.value
        if (cur.active == null || cur.a.lostOnTime || cur.b.lostOnTime) return // finished
        if (cur.active != player) return // ignore accidental tap on the wrong side

        val next = if (player == PlayerId.A) PlayerId.B else PlayerId.A
        _ui.update { s ->
            s.copy(
                active = next,
                a = s.a.copy(running = next == PlayerId.B, turnMs = if (next == PlayerId.A) 0 else s.a.turnMs),
                b = s.b.copy(running = next == PlayerId.A, turnMs = if (next == PlayerId.B) 0 else s.b.turnMs),
            )
        }
        startTickerIfNeeded()
    }

    fun pause() {
        _ui.update { it.copy(active = null, a = it.a.copy(running = false), b = it.b.copy(running = false)) }
        stopTicker()
    }

    fun reset(limitMinutes: Int = 30, start: PlayerId = PlayerId.A) = start(limitMinutes, start)

    // ---- ticker ----

    private fun startTickerIfNeeded() {
        if (ticker?.isActive == true) return
        if (_ui.value.active == null) return

        ticker = scope.launch {
            var last = SystemClock.elapsedRealtime()
            while (isActive && _ui.value.active != null) {
                val now = SystemClock.elapsedRealtime()
                val dt = (now - last).coerceAtLeast(0L)
                last = now
                tick(dt)
                delay(50) // 20 fps is smooth enough for UI, cheap for CPU
            }
        }
    }

    private fun stopTicker() { ticker?.cancel(); ticker = null }

    /** Apply delta time to the active player's total & turn; stop if limit exceeded. */
    private fun tick(deltaMs: Long) {
        _ui.update { s ->
            when (s.active) {
                PlayerId.A -> {
                    val newTotal = s.a.totalMs + deltaMs
                    val newTurn  = s.a.turnMs + deltaMs
                    val lost = newTotal >= s.limitMs
                    val newA = s.a.copy(totalMs = newTotal, turnMs = newTurn, running = !lost, lostOnTime = lost)
                    if (lost) {
                        s.copy(active = null, a = newA, b = s.b.copy(running = false))
                    } else s.copy(a = newA, b = s.b.copy(running = false))
                }
                PlayerId.B -> {
                    val newTotal = s.b.totalMs + deltaMs
                    val newTurn  = s.b.turnMs + deltaMs
                    val lost = newTotal >= s.limitMs
                    val newB = s.b.copy(totalMs = newTotal, turnMs = newTurn, running = !lost, lostOnTime = lost)
                    if (lost) {
                        s.copy(active = null, b = newB, a = s.a.copy(running = false))
                    } else s.copy(b = newB, a = s.a.copy(running = false))
                }
                null -> s // paused/finished
            }
        }

        // stop the ticker when inactive
        if (_ui.value.active == null) stopTicker()
    }
}
