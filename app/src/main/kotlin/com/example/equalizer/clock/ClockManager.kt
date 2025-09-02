package com.example.equalizer.clock

// 🟠 changes: added sound effects pipeline (emit/consume), kept snap+carry logic, count moves, emit TurnStart on start/flip.

import android.os.SystemClock
import com.example.equalizer.game.SoundEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val LIMIT_MINUTE = 240      // Default limit (minutes) used by reset/start
private const val UI_TICK_MS = 100L       // UI publish cadence (accuracy comes from dt, not this)
private val SOUND_PLAYER_PRESSED : SoundEffect = SoundEffect.CardPlayed // Skip Card PLayed

/**
 * Central clock manager: single ticker, flip-flop logic, pause handling.
 *
 * Visual syncing strategy:
 * - When a player's turn (re)starts, we SNAP their total to the whole second (floor),
 *   remember the sub-second remainder into a small "carry" buffer, and start turn at 0ms.
 *   => No visual "catch-up" at the beginning of a turn.
 * - When a player's turn ENDS (flip) or they LOSE on time, we REINJECT the carry into their total,
 *   restoring long-term accuracy "subreptitiously".
 */
class ClockManager(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
) {
    private val _ui = MutableStateFlow(ClocksUiState.idle(limitMs = LIMIT_MINUTE * 60_000L))
    val ui: StateFlow<ClocksUiState> = _ui

    private var ticker: Job? = null

    // 🔊 Sound effects queue for UI
    private val _effects = MutableStateFlow<List<SoundEffect>>(emptyList())
    val effects: StateFlow<List<SoundEffect>> = _effects

    private fun emit(effect: SoundEffect) {
        _effects.update { it + effect }
    }
    fun consumeEffect(effect: SoundEffect) {
        _effects.update { list ->
            val idx = list.indexOf(effect)
            if (idx >= 0) list.toMutableList().also { it.removeAt(idx) } else list
        }
    }

    // Carry buffers (sub-second remainders) for each player.
    private var carryA: Long = 0L
    private var carryB: Long = 0L

    // Helper: floor a time to the previous whole second.
    private fun floorToSecond(ms: Long): Long = ms - (ms % 1000L)

    /** Start immediately with a given limit and starting player. */
    fun start(limitMinutes: Int = LIMIT_MINUTE, start: PlayerId = PlayerId.A) {
        stopTicker()
        carryA = 0L
        carryB = 0L
        _ui.value = ClocksUiState.initial(
            limitMs = limitMinutes * 60_000L,
            start = start,
            paused = false
        )
        // Snap + carry for the starting player; turn starts at 0ms (no visual catch-up)
        _ui.update { s ->
            when (start) {
                PlayerId.A -> {
                    carryA = s.a.totalMs % 1000L
                    s.copy(
                        a = s.a.copy(totalMs = floorToSecond(s.a.totalMs), turnMs = 0L),
                        b = s.b
                    )
                }
                PlayerId.B -> {
                    carryB = s.b.totalMs % 1000L
                    s.copy(
                        a = s.a,
                        b = s.b.copy(totalMs = floorToSecond(s.b.totalMs), turnMs = 0L)
                    )
                }
            }
        }
        emit(SOUND_PLAYER_PRESSED) // 🟢 beep at initial start
        startTickerIfNeeded()
    }

    /**
     * Player pressed their button.
     * - If idle (no active), start that player's clock: snap total, set carry, turn=0.
     * - If active == player, flip to the other player:
     *     reinject current player's carry into total (+1 move), then snap+carry next player's total and set turn=0.
     * - Ignore taps while paused/finished or on the wrong side.
     */
    fun onPlayerPressed(player: PlayerId) {
        val cur = _ui.value
        if (cur.paused) return
        if (cur.a.lostOnTime || cur.b.lostOnTime) return

        // Idle → start
        if (cur.active == null) {
            _ui.update { s ->
                when (player) {
                    PlayerId.A -> {
                        carryA = s.a.totalMs % 1000L
                        s.copy(
                            active = PlayerId.A,
                            a = s.a.copy(running = true, totalMs = floorToSecond(s.a.totalMs), turnMs = 0L),
                            b = s.b.copy(running = false)
                        )
                    }
                    PlayerId.B -> {
                        carryB = s.b.totalMs % 1000L
                        s.copy(
                            active = PlayerId.B,
                            a = s.a.copy(running = false),
                            b = s.b.copy(running = true, totalMs = floorToSecond(s.b.totalMs), turnMs = 0L)
                        )
                    }
                }
            }
            emit(SOUND_PLAYER_PRESSED) // 🟢 beep at start-from-idle
            startTickerIfNeeded()
            return
        }

        // Wrong side tapped
        if (cur.active != player) return

        // Flip-flop
        _ui.update { s ->
            when (player) {
                PlayerId.A -> {
                    // 1) Reinject A's carry into A's total (end of A's turn) and count the move
                    val reinjectedTotal = s.a.totalMs + carryA
                    carryA = 0L
                    val lost = reinjectedTotal >= s.limitMs
                    val aFinal = s.a.copy(
                        totalMs = reinjectedTotal,
                        running = false,
                        lostOnTime = lost,
                        moves = s.a.moves + 1 // completed move
                    )
                    if (lost) {
                        s.copy(active = null, a = aFinal, b = s.b.copy(running = false))
                    } else {
                        // 2) Prepare B: snap+carry, turn=0
                        carryB = s.b.totalMs % 1000L
                        val bStart = s.b.copy(
                            totalMs = floorToSecond(s.b.totalMs),
                            turnMs = 0L,
                            running = true
                        )
                        s.copy(active = PlayerId.B, a = aFinal, b = bStart)
                    }
                }
                PlayerId.B -> {
                    val reinjectedTotal = s.b.totalMs + carryB
                    carryB = 0L
                    val lost = reinjectedTotal >= s.limitMs
                    val bFinal = s.b.copy(
                        totalMs = reinjectedTotal,
                        running = false,
                        lostOnTime = lost,
                        moves = s.b.moves + 1
                    )
                    if (lost) {
                        s.copy(active = null, b = bFinal, a = s.a.copy(running = false))
                    } else {
                        carryA = s.a.totalMs % 1000L
                        val aStart = s.a.copy(
                            totalMs = floorToSecond(s.a.totalMs),
                            turnMs = 0L,
                            running = true
                        )
                        s.copy(active = PlayerId.A, a = aStart, b = bFinal)
                    }
                }
            }
        }
        // Emit sound only if game continues (not lost on flip)
        val stillRunning = _ui.value.active != null && !_ui.value.paused
        if (stillRunning) emit(SOUND_PLAYER_PRESSED)
        startTickerIfNeeded()
    }

    /** Toggle pause/resume. */
    fun pause() {
        val now = _ui.value
        if (!now.paused) {
            _ui.update { it.copy(paused = true, a = it.a.copy(running = false), b = it.b.copy(running = false)) }
            stopTicker()
        } else {
            _ui.update { it.copy(paused = false) }
            startTickerIfNeeded()
        }
    }

    /**
     * Reset to idle:
     * - Zero both clocks
     * - No active player
     * - Not paused
     * Also clear carry buffers.
     */
    fun reset(limitMinutes: Int = LIMIT_MINUTE) {
        stopTicker()
        carryA = 0L
        carryB = 0L
        _ui.value = ClocksUiState.idle(limitMs = limitMinutes * 60_000L)
    }

    /** Backward-compatible overload; 'start' param now ignored. */
    fun reset(limitMinutes: Int = LIMIT_MINUTE, @Suppress("UNUSED_PARAMETER") start: PlayerId = PlayerId.A) {
        reset(limitMinutes)
    }

    // ---- ticker ----

    private fun startTickerIfNeeded() {
        if (ticker?.isActive == true) return
        val s = _ui.value
        if (s.active == null || s.paused) return

        ticker = scope.launch {
            var last = SystemClock.elapsedRealtime()
            while (isActive && _ui.value.active != null && !_ui.value.paused) {
                val now = SystemClock.elapsedRealtime()
                val dt = (now - last).coerceAtLeast(0L)
                last = now
                tick(dt)
                delay(UI_TICK_MS) // UI rhythm; precision comes from dt integration
            }
        }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    /** Apply delta time to the active player's total & turn; stop if limit exceeded. */
    private fun tick(deltaMs: Long) {
        _ui.update { s ->
            when (s.active) {
                PlayerId.A -> {
                    val newTotal = s.a.totalMs + deltaMs
                    val newTurn  = s.a.turnMs  + deltaMs
                    val lost = newTotal >= s.limitMs
                    // If A loses during their turn, reinject carryA before finishing (count the move too)
                    val finalTotal = if (lost) newTotal + carryA else newTotal
                    val finalMoves = if (lost) s.a.moves + 1 else s.a.moves
                    if (lost) carryA = 0L
                    val newA = s.a.copy(
                        totalMs = finalTotal,
                        turnMs  = newTurn,
                        running = !lost,
                        lostOnTime = lost,
                        moves = finalMoves
                    )
                    if (lost) s.copy(active = null, a = newA, b = s.b.copy(running = false))
                    else s.copy(a = newA, b = s.b.copy(running = false))
                }
                PlayerId.B -> {
                    val newTotal = s.b.totalMs + deltaMs
                    val newTurn  = s.b.turnMs  + deltaMs
                    val lost = newTotal >= s.limitMs
                    val finalTotal = if (lost) newTotal + carryB else newTotal
                    val finalMoves = if (lost) s.b.moves + 1 else s.b.moves
                    if (lost) carryB = 0L
                    val newB = s.b.copy(
                        totalMs = finalTotal,
                        turnMs  = newTurn,
                        running = !lost,
                        lostOnTime = lost,
                        moves = finalMoves
                    )
                    if (lost) s.copy(active = null, b = newB, a = s.a.copy(running = false))
                    else s.copy(b = newB, a = s.a.copy(running = false))
                }
                null -> s // idle/paused/finished
            }
        }

        // Stop the ticker when inactive
        if (_ui.value.active == null) stopTicker()
    }
}
