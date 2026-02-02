package com.example.equalizer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.clock.PlayerId
import com.example.equalizer.ui.theme.NidoTheme
import androidx.compose.ui.draw.clipToBounds

@Composable
fun HistoryGraphContent(
    results: List<PartyResult>,
    modifier: Modifier = Modifier
) {
    if (results.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No games recorded yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val sortedResults = results.sortedBy { it.partyDateMs }
    val colorA = MaterialTheme.colorScheme.primary
    val colorB = MaterialTheme.colorScheme.secondary

    // Zoom and pan state
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Graph area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds() // Ensure drawing doesn't leak
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale *= zoom
                        // Limit scale
                        scale = scale.coerceIn(1f, 10f)
                        
                        // Apply pan, but simple addition might drift if zoomed. 
                        // For a simple list graph, dragging X is the main thing.
                        offsetX += pan.x
                        
                        // Optional: constrain offsetX so we don't scroll too far away?
                        // For now, free scroll is easiest to implement robustly without knowing exact widths ahead of time.
                    }
                }
        ) {
            ScoreCanvas(
                results = sortedResults,
                colorA = colorA,
                colorB = colorB,
                scale = scale,
                offsetX = offsetX,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(name = results.firstOrNull()?.aPlayName ?: "Player A", color = colorA)
            Spacer(modifier = Modifier.width(24.dp))
            LegendItem(name = results.firstOrNull()?.bPlayName ?: "Player B", color = colorB)
        }
    }
}

@Composable
fun ScoreCanvas(
    results: List<PartyResult>,
    colorA: Color,
    colorB: Color,
    scale: Float,
    offsetX: Float,
    modifier: Modifier = Modifier
) {
    val maxScore = (results.maxOfOrNull { maxOf(it.aScore, it.bScore) } ?: 20).coerceAtLeast(10)

    // Pre-convert colors for paint
    val argbA = colorA.toArgb()
    val argbB = colorB.toArgb()

    // Create and remember Paint objects to avoid allocation in onDraw
    val textPaint = remember {
        android.graphics.Paint().apply {
            textSize = 30f // approx 12sp, consider using density to scale
            textAlign = android.graphics.Paint.Align.LEFT
            isAntiAlias = true
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val padding = 20.dp.toPx()
        val graphWidth = width - padding * 2
        val graphHeight = height - padding * 2

        // Draw axes (Fixed)
        drawLine(
            color = Color.Gray,
            start = Offset(padding, height - padding),
            end = Offset(width - padding, height - padding),
            strokeWidth = 2f
        )
        drawLine(
            color = Color.Gray,
            start = Offset(padding, padding),
            end = Offset(padding, height - padding),
            strokeWidth = 2f
        )

        val pointRadius = 5.dp.toPx()
        val textOffset = 20f

        results.forEachIndexed { index, result ->
            // Calculate base X position (0..1 range within graph width)
            val relX = if (results.size > 1) index.toFloat() / (results.size - 1) else 0.5f
            
            // Apply zoom and pan
            // We want 'scale' to expand the distance between points.
            // And offsetX to move them.
            // We anchor at the beginning?
            
            // X coordinate in the graph area
            val xGraph = relX * graphWidth
            val xTransformed = xGraph * scale + offsetX
            
            val x = padding + xTransformed
            
            // Y coordinates (fixed vertical scale for now, as scores usually fit)
            val yA = height - padding - (result.aScore.toFloat() / maxScore * graphHeight)
            val yB = height - padding - (result.bScore.toFloat() / maxScore * graphHeight)

            // Only draw if within visible bounds (optional optimization, but good for cleanliness)
            if (x >= 0 && x <= width) {
                // Player A
                drawCircle(color = colorA, radius = pointRadius, center = Offset(x, yA))
                
                // Player B
                drawCircle(color = colorB, radius = pointRadius, center = Offset(x, yB))
                
                // Draw scores
                drawIntoCanvas {
                    // Score A
                    textPaint.color = argbA
                    it.nativeCanvas.drawText(result.aScore.toString(), x + textOffset, yA + pointRadius, textPaint)

                    // Score B
                    textPaint.color = argbB
                    it.nativeCanvas.drawText(result.bScore.toString(), x + textOffset, yB + pointRadius, textPaint)
                }
            }
        }
    }
}

@Composable
fun LegendItem(name: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(12.dp)) {
            drawCircle(color = color)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 600)
@Composable
fun HistoryGraphPreview() {
    val dummyResults = listOf(
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 5,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 10,
            bScore = 15,
            winner = PlayerId.B,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 4,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 12,
            bScore = 8,
            winner = PlayerId.A,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 3,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 15,
            bScore = 15,
            winner = PlayerId.A,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 2,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 8,
            bScore = 12,
            winner = PlayerId.B,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 1,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 18,
            bScore = 10,
            winner = PlayerId.A,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        )
    )
    NidoTheme {
        HistoryGraphContent(results = dummyResults)
    }
}
