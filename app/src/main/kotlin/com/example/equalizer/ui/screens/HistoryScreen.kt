package com.example.equalizer.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.equalizer.ui.components.EqualizerScreenScaffold
import com.example.equalizer.ui.components.VersionLabel
import com.example.equalizer.ui.components.VersionOptions
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.EqualizerTheme
import com.example.equalizer.clock.PlayerId

@Composable
fun HistoryScreen(
    partyResults: List<PartyResult>,
    activeStore: Int,
    onSwitchStore: (Int) -> Unit,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    onDeletePartyResult: (PartyResult) -> Unit = {},
    modifier: Modifier = Modifier,
    initialTabIndex: Int = 0 // <-- Added this to allow previews to control the starting tab!
) {
    var showClearConfirmation by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableStateOf(initialTabIndex) }

    // Rectangle shape for buttons
    val buttonShape = RoundedCornerShape(8.dp)

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text(text = stringResource(R.string.clear_history_title)) },
            text = { Text(text = stringResource(R.string.clear_history_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirmation = false
                    }
                ) {
                    Text(stringResource(R.string.clear), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    EqualizerScreenScaffold(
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
                    text = stringResource(R.string.game_history_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // The extracted history list or graph
            Box(
                modifier = Modifier
                    .weight(1f) // Take available space
                    .fillMaxWidth()
            ) {
                if (selectedTabIndex == 0) {
                    PartyResultsListContent(
                        results = partyResults,
                        onDelete = onDeletePartyResult
                    )
                } else {
                    com.example.equalizer.ui.components.HistoryGraphContent(results = partyResults)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Actions - Tabs on Left, OK and CLEAR on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: List / Graph buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // List Button
                    if (selectedTabIndex == 0) {
                        Button(
                            onClick = { selectedTabIndex = 0 },
                            shape = buttonShape
                        ) {
                            Text("List")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { selectedTabIndex = 0 },
                            shape = buttonShape
                        ) {
                            Text("List")
                        }
                    }

                    // Graph Button
                    if (selectedTabIndex == 1) {
                        Button(
                            onClick = { selectedTabIndex = 1 },
                            shape = buttonShape
                        ) {
                            Text("Graph")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { selectedTabIndex = 1 },
                            shape = buttonShape
                        ) {
                            Text("Graph")
                        }
                    }
                }

                // Center: Store 1 / 2 toggle
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    val outlinedColors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.tertiary
                    )

                    if (activeStore == 1) {
                        Button(
                            onClick = { onSwitchStore(1) },
                            shape = buttonShape,
                            colors = colors
                        ) {
                            Text("Store")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSwitchStore(1) },
                            shape = buttonShape,
                            colors = outlinedColors
                        ) {
                            Text("Store")
                        }
                    }

                    if (activeStore == 2) {
                        Button(
                            onClick = { onSwitchStore(2) },
                            shape = buttonShape,
                            colors = colors
                        ) {
                            Text("ß-Store")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSwitchStore(2) },
                            shape = buttonShape,
                            colors = outlinedColors
                        ) {
                            Text("ß-Store")
                        }
                    }
                }

                // Right: Clear / OK buttons
                Row(horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                        onClick = { showClearConfirmation = true },
                        shape = buttonShape,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(R.string.clear))
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = onBack,
                        shape = buttonShape
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}

// --- PREVIEWS ---

// Dummy data shared across both previews
private val dummyResults = listOf(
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
        aScore = 180,
        bScore = 155,
        winner = PlayerId.A
    ),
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
        aScore = 150,
        bScore = 165,
        winner = PlayerId.B
    ),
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
        aScore = 140,
        bScore = 170,
        winner = PlayerId.B
    )
)

@EqualizerPreview(name = "HistoryScreen_List")
@Composable
fun HistoryScreenListPreview() {
    EqualizerTheme {
        HistoryScreen(
            partyResults = dummyResults,
            activeStore = 1,
            onSwitchStore = {},
            onBack = {},
            onClearHistory = {},
            initialTabIndex = 0 // Renders the List view
        )
    }
}

@EqualizerPreview(name = "HistoryScreen_Graph")
@Composable
fun HistoryScreenGraphPreview() {
    EqualizerTheme {
        HistoryScreen(
            partyResults = dummyResults,
            activeStore = 1,
            onSwitchStore = {},
            onBack = {},
            onClearHistory = {},
            initialTabIndex = 1 // Renders the Graph view!
        )
    }
}