package com.example.equalizer.clock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.equalizer.R
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.clock.PlayerId
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material.icons.filled.Delete

@Composable
fun PartyResultsListDialog(
    results: List<PartyResult>,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false) // Make it take up more space
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.game_history_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider()

                PartyResultsListContent(results = results)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyResultsListContent(
    results: List<PartyResult>,
    onDelete: ((PartyResult) -> Unit)? = null
) {
    if (results.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.no_games_recorded),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = results.sortedByDescending { it.partyDateMs },
                key = { it.partyDateMs } // Assuming timestamp is unique enough for key
            ) { result ->
                if (onDelete != null) {
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = {
                            if (it == SwipeToDismissBoxValue.EndToStart) {
                                onDelete(result)
                                return@rememberSwipeToDismissBoxState true
                            }
                            false
                        }
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            val color = MaterialTheme.colorScheme.errorContainer
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(color)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        },
                        enableDismissFromStartToEnd = false
                    ) {
                        PartyResultItem(result)
                    }
                } else {
                    PartyResultItem(result)
                }
            }
        }
    }
}

@Composable
fun PartyResultItem(result: PartyResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp)
        ) {
            // Left Column: Date, Total, Winner Moves
            Column(
                modifier = Modifier.weight(0.35f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatDate(result.partyDateMs),
                    style = MaterialTheme.typography.labelMedium
                )
                
                Text(
                    text = stringResource(R.string.total_duration_label, formatDuration(result.totalDuration)),
                    style = MaterialTheme.typography.labelMedium
                )

                // Winner Moves (displayed here instead of under player)
                 val movesCount = kotlin.math.max(result.aMoves, result.bMoves)
                 val movesText = if (result.winner == null) {
                     stringResource(R.string.moves_count_draw_fmt, movesCount)
                 } else {
                     stringResource(R.string.moves_count_fmt, movesCount)
                 }
                Text(
                    text = movesText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )

                // Starter (Tiny line below moves)
                val starterName = when (result.starter) {
                    PlayerId.A -> result.aPlayName
                    PlayerId.B -> result.bPlayName
                    null -> null
                }
                if (starterName != null) {
                   Text(
                       text = stringResource(R.string.starter_label, starterName),
                       style = MaterialTheme.typography.labelSmall,
                       fontWeight = FontWeight.Normal,
                       color = MaterialTheme.colorScheme.onSurfaceVariant
                   )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Area: Players
            Row(
                 modifier = Modifier.weight(0.65f),
                 horizontalArrangement = Arrangement.SpaceBetween,
                 verticalAlignment = Alignment.CenterVertically
            ) {
                 // Player A
                PlayerInfo(
                    name = result.aPlayName,
                    playTime = result.aPlayMs,
                    avgTime = result.aAvgMs,
                    score = result.aScore,
                    isWinner = result.winner == PlayerId.A
                )
                
                // Player B
                PlayerInfo(
                    name = result.bPlayName,
                    playTime = result.bPlayMs,
                    avgTime = result.bAvgMs,
                    score = result.bScore,
                    isWinner = result.winner == PlayerId.B
                )
            }
        }
    }
}

@Composable
fun PlayerInfo(
    name: String,
    playTime: Long,
    avgTime: Long,
    score: Int,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Name only (winner indicated by blue color and bold)
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
            color = if (isWinner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
       
        Spacer(modifier = Modifier.height(4.dp))

        // Score
        Text(
            text = stringResource(R.string.score_points_fmt, score),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
            color = if (isWinner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Total time and Average time on same line
        val timeStr = formatDuration(playTime)
        val avgStr = formatPreciseDuration(avgTime)
        Text(
            text = stringResource(R.string.time_avg_format, timeStr, avgStr),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatDate(ms: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(ms))
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}

private fun formatPreciseDuration(ms: Long): String {
    val sec = ms / 1000.0
    return "%.2fs".format(sec)
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun PartyResultItemPreview() {
    MaterialTheme {
        PartyResultItem(
            result = PartyResult(
                partyDateMs = System.currentTimeMillis(),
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
                winner = PlayerId.A
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun PartyResultsListDialogPreview() {
    val results = listOf(
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 1000 * 60 * 60,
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
            winner = PlayerId.A
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 1000 * 60 * 60 * 25,
            aPlayName = "Charlie",
            bPlayName = "Dave",
            totalDuration = 450000,
            pausesDuration = 50000,
            effectivePlayDuration = 400000,
            aAvgMs = 7000,
            bAvgMs = 6500,
            aPlayMs = 210000,
            bPlayMs = 190000,
            aMoves = 40,
            bMoves = 40,
            winner = PlayerId.B
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 1000 * 60 * 60 * 48,
            aPlayName = "Alice",
            bPlayName = "Eve",
            totalDuration = 200000,
            pausesDuration = 0,
            effectivePlayDuration = 200000,
            aAvgMs = 4000,
            bAvgMs = 4200,
            aPlayMs = 95000,
            bPlayMs = 105000,
            aMoves = 20,
            bMoves = 20,
            winner = PlayerId.A
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 1000 * 60 * 60 * 72,
            aPlayName = "Bob",
            bPlayName = "Frank",
            totalDuration = 600000,
            pausesDuration = 10000,
            effectivePlayDuration = 590000,
            aAvgMs = 10000,
            bAvgMs = 9500,
            aPlayMs = 300000,
            bPlayMs = 290000,
            aMoves = 30,
            bMoves = 30,
            winner = PlayerId.B
        ),
         PartyResult(
            partyDateMs = System.currentTimeMillis() - 1000 * 60 * 60 * 96,
            aPlayName = "Grace",
            bPlayName = "Heidi",
            totalDuration = 350000,
            pausesDuration = 0,
            effectivePlayDuration = 350000,
            aAvgMs = 5500,
            bAvgMs = 5200,
            aPlayMs = 180000,
            bPlayMs = 170000,
            aMoves = 35,
            bMoves = 35,
            winner = PlayerId.B
        ),
         PartyResult(
            partyDateMs = System.currentTimeMillis() - 1000 * 60 * 60 * 120,
            aPlayName = "Ivan",
            bPlayName = "Judy",
            totalDuration = 150000,
            pausesDuration = 0,
            effectivePlayDuration = 150000,
            aAvgMs = 3000,
            bAvgMs = 3500,
            aPlayMs = 70000,
            bPlayMs = 80000,
            aMoves = 15,
            bMoves = 15,
            winner = PlayerId.A
        )
    )

    MaterialTheme {
        PartyResultsListDialog(
            results = results,
            onDismiss = {}
        )
    }
    }
