package com.example.equalizer.clock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.equalizer.R
import com.example.equalizer.clock.ClockState
import com.example.equalizer.clock.ClocksUiState
import com.example.equalizer.clock.PlayerId
import com.example.equalizer.ui.preview.EqualizerPreview
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalView
import android.view.SoundEffectConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.graphics.Color

/**
 * Dumb UI: two big clock cards + footer actions.
 * The Pause/Resume button reflects [state.paused].
 */
@Composable
fun ChessClockScreen(
    state: ClocksUiState,
    activeStore: Int,
    onPlayerPressed: (PlayerId) -> Unit,
    onReset: () -> Unit,
    onPause: () -> Unit,
    onExit: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Store Indicator
        val storeName = if (activeStore == 2) stringResource(R.string.store_beta) else stringResource(R.string.store_normal)
        Text(
            text = stringResource(R.string.using_store, storeName),
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        ClockCard(
            clock = state.a,
            isActive = state.active == PlayerId.A,
            paused = state.paused,
            onPress = { onPlayerPressed(PlayerId.A) },
            modifier = Modifier.weight(1f)
        )

        ClockCard(
            clock = state.b,
            isActive = state.active == PlayerId.B,
            paused = state.paused,
            onPress = { onPlayerPressed(PlayerId.B) },
            modifier = Modifier.weight(1f)
        )

        // Bottom Button ROW
        Row(
            Modifier.fillMaxWidth().height(32.dp), // Added fixed height
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically

        ) {
            Button(onClick = onBack, modifier = Modifier.weight(0.7f)) {
                 Text(stringResource(R.string.quit)) // Use stringResource for "Quit"
            }

            if (state.paused) {
                Button(onClick = onPause, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                }
            } else {
                Button(onClick = onPause, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Pause, contentDescription = null)
                }
            }

            Button(onClick = onReset, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.reset)) }

            // Actions
                Button(
                    onClick = { onExit() },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.done)) }
            }
        }

    // Haptics + system click sound on flip (A <-> B)
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    var lastActive = remember { mutableStateOf(state.active) }

    LaunchedEffect(state.active) {
        val old = lastActive.value
        val new = state.active
        // We only signal "flip" when both sides are non-null and different (no idle start)
        if (old != null && new != null && old != new) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress) // short bump
            view.playSoundEffect(SoundEffectConstants.CLICK)           // subtle system click
        }
        lastActive.value = new
    }
    }


@Composable
private fun ClockCard(
    clock: ClockState,
    isActive: Boolean,
    paused: Boolean,
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
    fallbackTitle: String = "John Doe",
) {
    val bg = when {
        clock.lostOnTime -> MaterialTheme.colorScheme.errorContainer
//        isActive -> MaterialTheme.colorScheme.primaryContainer
        isActive -> MaterialTheme.colorScheme.inversePrimary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Surface(
        tonalElevation = if (isActive) 4.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            // Disable taps when paused or when the player already lost
            .clickable(enabled = !clock.lostOnTime && !paused, onClick = onPress)
    ) {
        Column(
            Modifier
                .background(bg)
                .padding(4.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = clock.name ?: fallbackTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text( // current turn
                    text = formatMs(clock.turnMs),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))

                // 🆕 Summary line: Total, Moves, Average (avg on completed moves only)
                val completedMs = clock.totalMs - if (clock.running) clock.turnMs else 0L
                val avgMs = if (clock.moves > 0) completedMs / clock.moves else 0L

                val totalStr = formatMs(clock.totalMs)
                val avgStr = formatMs(avgMs)

                Text(
                    text = stringResource(R.string.clock_stats_format, totalStr, clock.moves, avgStr),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            val footer = when {
                clock.lostOnTime -> stringResource(R.string.clock_lost)
                paused -> stringResource(R.string.clock_paused)
                isActive -> stringResource(R.string.clock_tap_hint)
                else -> stringResource(R.string.clock_waiting)
            }
            Text(footer, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** mm:ss or h:mm:ss for longer games. */
private fun formatMs(ms: Long): String {
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

@Preview(showBackground = true)
@Composable
fun ClockCardPreview() {
    ClockCard(
        fallbackTitle = "Coco",
        clock = ClockState(turnMs = 120000L, totalMs = 300000L, running = true, lostOnTime = false, moves = 5),
        isActive = true,
        paused = false,
        onPress = {},
        modifier = Modifier
    )
}

@EqualizerPreview
@Composable
fun ClockCardEqualizerPreview() {
    ClockCard(
        fallbackTitle = "Coco",
        clock = ClockState(turnMs = 120000L, totalMs = 300000L, running = true, lostOnTime = false, moves = 5),
        isActive = true,
        paused = false,
        onPress = {},
        modifier = Modifier
    )
}

@Preview(showBackground = true)
@Composable
fun ChessClockScreenPreview() {
    ChessClockScreen(
        state = ClocksUiState(
            limitMs = 190000L,
            a = ClockState(turnMs = 120000L, totalMs = 300000L, running = true,  lostOnTime = false, moves = 6),
            b = ClockState(turnMs =  90000L, totalMs = 270000L, running = false, lostOnTime = false, moves = 5),
            active = PlayerId.A,
            paused = false
        ),
        activeStore = 1,
        onPlayerPressed = {},
        onReset = {},
        onPause = {},
        onExit = {},
        onBack = {}
    )
}
