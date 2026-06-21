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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.equalizer.clock.PartyResult
import com.example.equalizer.clock.PlayerId
import com.example.equalizer.ui.theme.EqualizerTheme
import androidx.compose.ui.draw.clipToBounds
import kotlin.math.abs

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
    // Player A -> Yellow, Player B -> Blue
    val colorA = Color(0xFFFFD700) // Gold/Yellow
    val colorB = Color(0xFF2196F3) // Blue

    // Zoom and pan state
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }

    // On réduit drastiquement le padding vertical externe pour gagner de la place en haut et en bas
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Légende sur la gauche
        Column(
            modifier = Modifier.padding(end = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            LegendItem(
                name = results.firstOrNull()?.aPlayName ?: com.example.equalizer.utils.Constants.DEFAULT_LOCAL_PLAYER_NAME,
                color = colorA
            )
            Spacer(modifier = Modifier.height(16.dp))
            LegendItem(
                name = results.firstOrNull()?.bPlayName ?: com.example.equalizer.utils.Constants.DEFAULT_SECOND_PLAYER_NAME,
                color = colorB
            )
        }

        // Zone du Graphique
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale *= zoom
                        scale = scale.coerceIn(1f, 10f)
                        offsetX += pan.x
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
    val averageAScore = results.sumOf { it.aScore }.toFloat() / results.size
    val averageBScore = results.sumOf { it.bScore }.toFloat() / results.size

    // Mathématiques de la plage dynamique (identique)
    val dataMax = results.maxOfOrNull { maxOf(it.aScore, it.bScore) }?.toFloat() ?: 20f
    val dataMin = minOf(
        results.minOfOrNull { minOf(it.aScore, it.bScore) }?.toFloat() ?: 0f,
        averageAScore,
        averageBScore
    )

    var yMin = dataMin
    var yMax = dataMax
    var range = yMax - yMin

    if (range == 0f) {
        range = 10f
        yMin -= 5f
        yMax += 5f
    } else {
        // Marge mathématique réduite à 5%
        val padding = range * 0.05f
        yMin -= padding
        yMax += padding
        range = yMax - yMin
    }

    val argbA = colorA.toArgb()
    val argbB = colorB.toArgb()

    // NOUVELLE COULEUR POUR L'ÉCART : Un gris foncé uni pour une clarté maximale
    val argbGapText = Color.DarkGray.toArgb()

    // Paints pour scores et dates
    val textPaint = remember {
        android.graphics.Paint().apply {
            textSize = 30f // approx 12sp
            textAlign = android.graphics.Paint.Align.LEFT
            isAntiAlias = true
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }

    // Paint dédié à l'écart (MODIFIÉ : Plus grand et gris foncé uni)
    val gapPaint = remember(argbGapText) { // Add color to remember key
        android.graphics.Paint().apply {
            textSize = 36f // MODIFIÉ : "Plus gros encore" (est maintenant plus grand que les scores)
            textAlign = android.graphics.Paint.Align.LEFT
            isAntiAlias = true
            color = argbGapText // MODIFIÉ : "Plus clair aussi" (gris foncé uni)
            typeface = android.graphics.Typeface.DEFAULT
        }
    }

    val dateFormat = remember { java.text.SimpleDateFormat("MMM-dd", java.util.Locale.getDefault()) }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val cumulativeScoreY = gapPaint.textSize + 4.dp.toPx()

        // Paddings physiques réduits, avec un espace supérieur pour les scores cumulés
        val topPadding = cumulativeScoreY + 10.dp.toPx()
        val bottomPadding = 35.dp.toPx() // Axe X beaucoup plus bas
        val startPadding = 50.dp.toPx()
        val endPadding = 50.dp.toPx()

        val graphWidth = width - startPadding - endPadding
        val graphHeight = height - topPadding - bottomPadding

        // X-Axis
        drawLine(
            color = Color.Gray,
            start = Offset(startPadding, height - bottomPadding),
            end = Offset(width - endPadding, height - bottomPadding),
            strokeWidth = 2f
        )

        val pointRadius = 6.dp.toPx()
        val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        val averageStrokeWidth = 1.dp.toPx() // Thinner stroke
        val averageDashedEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)

        fun scoreToY(score: Float): Float =
            height - bottomPadding - ((score - yMin) / range * graphHeight)

        // Définition de l'épaisseur de la ligne de connexion renforcée (identique)
        val connectorStrokeWidth = 2.dp.toPx()

        // Lignes de moyenne, dessinées dans le fond du nuage de points.
        drawLine(
            color = colorA.copy(alpha = 0.75f),
            start = Offset(startPadding, scoreToY(averageAScore)),
            end = Offset(width - endPadding, scoreToY(averageAScore)),
            strokeWidth = averageStrokeWidth,
            pathEffect = averageDashedEffect
        )
        drawLine(
            color = colorB.copy(alpha = 0.75f),
            start = Offset(startPadding, scoreToY(averageBScore)),
            end = Offset(width - endPadding, scoreToY(averageBScore)),
            strokeWidth = averageStrokeWidth,
            pathEffect = averageDashedEffect
        )

        // Ligne continue représentant la moyenne de chaque partie
        val matchAveragePath = androidx.compose.ui.graphics.Path()
        var hasValidPath = false
        results.forEachIndexed { index, result ->
            val relX = if (results.size > 1) index.toFloat() / (results.size - 1) else 0.5f
            val xGraph = relX * graphWidth
            val xTransformed = xGraph * scale + offsetX
            val x = startPadding + xTransformed

            val avgScore = (result.aScore + result.bScore) / 2f
            val yAvg = scoreToY(avgScore)

            if (!hasValidPath) {
                matchAveragePath.moveTo(x, yAvg)
                hasValidPath = true
            } else {
                matchAveragePath.lineTo(x, yAvg)
            }
        }
        
        if (hasValidPath) {
            drawPath(
                path = matchAveragePath,
                color = Color.DarkGray.copy(alpha = 0.75f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = averageStrokeWidth,
                    pathEffect = averageDashedEffect
                )
            )
        }

        results.forEachIndexed { index, result ->
            val relX = if (results.size > 1) index.toFloat() / (results.size - 1) else 0.5f
            val xGraph = relX * graphWidth
            val xTransformed = xGraph * scale + offsetX
            val x = startPadding + xTransformed

            // Y CALCULATIONS
            val yA = height - bottomPadding - ((result.aScore - yMin) / range * graphHeight)
            val yB = height - bottomPadding - ((result.bScore - yMin) / range * graphHeight)

            if (x >= 0 && x <= width) {

                // Dessiner la ligne de connexion EN POINTILLÉS ET ÉPAISSEUR RENFORCÉE (identique)
                drawLine(
                    color = Color.Gray.copy(alpha = 0.5f),
                    start = Offset(x, yA),
                    end = Offset(x, yB),
                    strokeWidth = connectorStrokeWidth,
                    pathEffect = dashedEffect
                )

                // Player A Dot
                drawCircle(color = colorA, radius = pointRadius, center = Offset(x, yA))
                // Player B Dot
                drawCircle(color = colorB, radius = pointRadius, center = Offset(x, yB))

                drawIntoCanvas { canvas ->
                    val scoreLabelX = x + pointRadius + 5f
                    val gapLabelX = x + pointRadius + 5f
                    val cumulativeLabelX = x

                    // Draw scores (identique)
                    textPaint.color = argbA
                    textPaint.textAlign = android.graphics.Paint.Align.LEFT
                    canvas.nativeCanvas.drawText(result.aScore.toString(), scoreLabelX, yA - pointRadius, textPaint)

                    textPaint.color = argbB
                    canvas.nativeCanvas.drawText(result.bScore.toString(), scoreLabelX, yB - pointRadius, textPaint)

                    // --- Dessiner le chiffre de l'écart au milieu de la ligne ---
                    val yMiddle = (yA + yB) / 2f
                    val gap = abs(result.aScore - result.bScore)
                    // Dessiné légèrement décalé à droite pour ne pas chevaucher la ligne, verticalement centré
                    gapPaint.textAlign = android.graphics.Paint.Align.LEFT
                    canvas.nativeCanvas.drawText(gap.toString(), gapLabelX, yMiddle, gapPaint)

                    // Draw cumulative score at a fixed height near the top of the graph.
                    val cumulativeScore = result.aScore + result.bScore
                    gapPaint.textAlign = android.graphics.Paint.Align.CENTER
                    canvas.nativeCanvas.drawText(cumulativeScore.toString(), cumulativeLabelX, cumulativeScoreY, gapPaint)

                    // Draw Date Label (identique)
                    val dateStr = dateFormat.format(java.util.Date(result.partyDateMs))
                    textPaint.color = android.graphics.Color.BLACK
                    textPaint.textSize = 24f
                    textPaint.textAlign = android.graphics.Paint.Align.RIGHT

                    canvas.save()
                    canvas.translate(x, height - bottomPadding + 15f)
                    canvas.rotate(-45f)
                    canvas.nativeCanvas.drawText(dateStr, 0f, 0f, textPaint)
                    canvas.restore()

                    textPaint.textSize = 30f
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

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
fun HistoryGraphPreview() {
    val dummyResults = listOf(
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 5,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 180,
            bScore = 155,
            winner = PlayerId.A,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 4,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 170,
            bScore = 162,
            winner = PlayerId.B,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        ),
        PartyResult(
            partyDateMs = System.currentTimeMillis() - 86400000 * 3,
            aPlayName = "Alice",
            bPlayName = "Bob",
            aScore = 150,
            bScore = 165,
            winner = PlayerId.B,
            totalDuration = 0, pausesDuration = 0, effectivePlayDuration = 0, aAvgMs = 0, bAvgMs = 0, aPlayMs = 0, bPlayMs = 0, aMoves = 0, bMoves = 0
        )
    )
    EqualizerTheme {
        HistoryGraphContent(results = dummyResults)
    }
}
