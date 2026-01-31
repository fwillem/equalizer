package com.example.equalizer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.equalizer.R
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.clock.ui.PartyResultsListContent
import com.example.equalizer.ui.components.NidoScreenScaffold
import com.example.equalizer.ui.components.VersionLabel
import com.example.equalizer.ui.components.VersionOptions
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.NidoTheme
import com.example.equalizer.clock.PlayerId

@Composable
fun HistoryScreen(
    partyResults: List<PartyResult>,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearConfirmation by remember { mutableStateOf(false) }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text(text = "Clear History?") },
            text = { Text(text = "Are you sure you want to delete all game history? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirmation = false
                    }
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    NidoScreenScaffold(
        cardInnerPaddingVertical = 8.dp,
        maxContentWidth = 700.dp,
        maxContentHeight = null
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(0.dp)
        ) {
            // Centered headline
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Game History",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // The extracted history list
            Box(
                modifier = Modifier
                    .weight(1f) // Take available space
                    .fillMaxWidth()
            ) {
                 PartyResultsListContent(results = partyResults)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Actions - OK and CLEAR buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier.widthIn(min = 120.dp)
                ) {
                    Text("OK")
                }

                Spacer(modifier = Modifier.width(16.dp))

                OutlinedButton(
                    onClick = { showClearConfirmation = true },
                    modifier = Modifier.widthIn(min = 120.dp)
                ) {
                    Text("Clear")
                }
            }
        }
        
        Row(modifier = Modifier.align(Alignment.BottomEnd)) {
            Spacer(modifier = Modifier.weight(1f))
            VersionLabel(modifier = Modifier.align(Alignment.CenterVertically), option = VersionOptions.TAG)
        }
    }
}

@EqualizerPreview(name = "HistoryScreen")
@Composable
fun HistoryScreenPreview() {
    val dummyResults = listOf(
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 3600000,
            aPlayName = "Alice",
            bPlayName = "Bob",
            totalDuration = 300000,
            pausesDuration = 0,
            effectivePlayDuration = 300000,
            aAvgMs = 5000,
            bAvgMs = 6000,
            aPlayMs = 140000,
            bPlayMs = 160000,
            aMoves = 30,
            bMoves = 29,
            aScore = 15,
            bScore = 10,
            winner = PlayerId.A
        )
    )
    NidoTheme {
        HistoryScreen(
            partyResults = dummyResults,
            onBack = {},
            onClearHistory = {}
        )
    }
}
