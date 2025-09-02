package com.example.equalizer.clock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.equalizer.clock.*

@Composable
fun ChessClockScreen(
    state: ClocksUiState,
    onPlayerPressed: (PlayerId) -> Unit,
    onReset: () -> Unit,
    onPause: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

        ClockCard(
            title = "Player A",
            clock = state.a,
            isActive = state.active == PlayerId.A,
            onPress = { onPlayerPressed(PlayerId.A) },
            modifier = Modifier.weight(1f)
        )

        ClockCard(
            title = "Player B",
            clock = state.b,
            isActive = state.active == PlayerId.B,
            onPress = { onPlayerPressed(PlayerId.B) },
            modifier = Modifier.weight(1f)
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPause, modifier = Modifier.weight(1f)) { Text("Pause") }
            Button(onClick = onReset, modifier = Modifier.weight(1f)) { Text("Reset") }
        }
    }
}

@Composable
private fun ClockCard(
    title: String,
    clock: ClockState,
    isActive: Boolean,
    onPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (clock.lostOnTime) MaterialTheme.colorScheme.errorContainer
    else if (isActive) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant

    Surface(
        tonalElevation = if (isActive) 4.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = !clock.lostOnTime, onClick = onPress)
    ) {
        Column(
            Modifier
                .background(bg)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text( // current turn
                    text = formatMs(clock.turnMs),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text( // total
                    text = "Total: " + formatMs(clock.totalMs),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            val footer = when {
                clock.lostOnTime -> "Lost on time"
                isActive -> "Tap when your move is done"
                else -> "Waiting…"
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
