package com.example.equalizer.clock

// 🟠 changes: stats snapshot (start/pause tracking), sound effects pipeline kept, snap+carry logic kept,
//             move counting kept, and a GameStats data class exposed for the dialog.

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
private val SOUND_PLAYER_PRESSED: SoundEffect = SoundEffect.CardPlayed // small click
private val SOUND_PAUSE_ON : SoundEffect = SoundEffect.GameOverLose
private val SOUND_PAUSE_OFF: SoundEffect = SoundEffect.CardPlayed
/**
 * Central clock manager: single ticker, flip-flop logic, pause handling, and session stats.
 *
 * Visual syncing strategy (snap + carry):
 * - On turn start: floor player's total to whole second, keep sub-second remainder in a carry, set turn=0.
 * - On turn end: reinject carry into player's total (accuracy restored), increment moves.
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

    // ---- snap+carry internal state ----
    private var carryA: Long = 0L
    private var carryB: Long = 0L
    private fun floorToSecond(ms: Long): Long = ms - (ms % 1000L)

    // ---- session stats tracking ----
    private var gameStartAtMs: Long? = null          // wall-clock (elapsedRealtime) at first move
    private var pauseStartAtMs: Long? = null         // when we entered pause
    private var accumulatedPauseMs: Long = 0L        // total pause time (excl. ongoing pause slice)

    /** Start immediately with a given limit and starting player. */
    fun playSound(sound : SoundEffect) {
        emit(sound)
    }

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
        // Start-of-session marker if not already set
        if (gameStartAtMs == null) gameStartAtMs = SystemClock.elapsedRealtime()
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
        emit(SOUND_PLAYER_PRESSED) // beep at initial start
        startTickerIfNeeded()
    }

    /**
     * Player pressed their button.
     * - If idle: start that player's clock (snap+carry + turn=0) and set session start time if null.
     * - If active == player: flip to the other player (reinject carry, +1 move, snap+carry next).
     * - Ignore taps while paused/finished or on the wrong side.
     */
    fun onPlayerPressed(player: PlayerId) {
        val cur = _ui.value
        if (cur.paused) return
        if (cur.a.lostOnTime || cur.b.lostOnTime) return

        // Idle → start
        if (cur.active == null) {
            if (gameStartAtMs == null) gameStartAtMs = SystemClock.elapsedRealtime()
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
            emit(SOUND_PLAYER_PRESSED) // beep at start-from-idle
            startTickerIfNeeded()
            return
        }

        // Wrong side tapped
        if (cur.active != player) return

        // Flip-flop
        _ui.update { s ->
            when (player) {
                PlayerId.A -> {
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
        val stillRunning = _ui.value.active != null && !_ui.value.paused
        if (stillRunning) emit(SOUND_PLAYER_PRESSED)
        startTickerIfNeeded()
    }

    /** Toggle pause/resume (tracks pause time for stats). */
    fun pause() {
        val now = SystemClock.elapsedRealtime()
        val cur = _ui.value
        if (!cur.paused) {
            // enter pause
            emit(SOUND_PAUSE_ON)
            pauseStartAtMs = now
            _ui.update { it.copy(paused = true, a = it.a.copy(running = false), b = it.b.copy(running = false)) }
            stopTicker()
        } else {
            // exit pause
            val started = pauseStartAtMs
            if (started != null) {
                accumulatedPauseMs += (now - started).coerceAtLeast(0L)
                pauseStartAtMs = null
            }
            emit(SOUND_PAUSE_OFF)
            _ui.update { it.copy(paused = false) }
            startTickerIfNeeded()
        }
    }

    /** Reset to idle (clears carry + stats timers). */
    fun reset(limitMinutes: Int = LIMIT_MINUTE) {
        stopTicker()
        carryA = 0L
        carryB = 0L
        gameStartAtMs = null
        pauseStartAtMs = null
        accumulatedPauseMs = 0L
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

    // ---- public stats snapshot for the dialog ----

    /**
     * Returns a snapshot of the current session stats. This does NOT mutate the UI state.
     * - sinceFirstMoveMs: wall-clock since first move (includes pauses)
     * - totalPausedMs: cumulative paused time
     * - effectivePlayMs: sinceFirstMoveMs - totalPausedMs
     * - a/b times: totals with carry of the *currently active* player included for accuracy
     * - averages are on completed moves only (exclude current running turn)
     */
    fun snapshotStats(): GameStats {
        val now = SystemClock.elapsedRealtime()
        val start = gameStartAtMs
        val wallSinceStart = if (start != null) (now - start).coerceAtLeast(0L) else 0L
        val pausedMs = accumulatedPauseMs + (
                if (_ui.value.paused && pauseStartAtMs != null)
                    (now - pauseStartAtMs!!).coerceAtLeast(0L)
                else 0L
                )

        val s = _ui.value
        val aTotal = s.a.totalMs + if (s.active == PlayerId.A) carryA else 0L
        val bTotal = s.b.totalMs + if (s.active == PlayerId.B) carryB else 0L

        val aCompleted = aTotal - if (s.active == PlayerId.A) s.a.turnMs else 0L
        val bCompleted = bTotal - if (s.active == PlayerId.B) s.b.turnMs else 0L

        val aAvg = if (s.a.moves > 0) aCompleted / s.a.moves else 0L
        val bAvg = if (s.b.moves > 0) bCompleted / s.b.moves else 0L

        return GameStats(
            sinceFirstMoveMs = wallSinceStart,
            totalPausedMs = pausedMs,
            effectivePlayMs = (wallSinceStart - pausedMs).coerceAtLeast(0L),
            aPlayMs = aTotal,
            bPlayMs = bTotal,
            aMoves = s.a.moves,
            bMoves = s.b.moves,
            aAvgMs = aAvg,
            bAvgMs = bAvg
        )
    }

    companion object
}

/** Immutable snapshot used by the summary dialog. */
data class GameStats(
    val sinceFirstMoveMs: Long,
    val totalPausedMs: Long,
    val effectivePlayMs: Long,
    val aPlayMs: Long,
    val bPlayMs: Long,
    val aMoves: Int,
    val bMoves: Int,
    val aAvgMs: Long,
    val bAvgMs: Long
)
