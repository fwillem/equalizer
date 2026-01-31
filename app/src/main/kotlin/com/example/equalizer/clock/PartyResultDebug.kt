package com.example.equalizer.clock

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val partyDateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

/** Dump a single PartyResult on one line (log-friendly). Null-safe. */
fun PartyResult?.toDebugString(): String {
    if (this == null) return "PartyResult(NULL)"

    val dateStr = try {
        partyDateFormatter.format(Date(partyDateMs))
    } catch (e: Exception) {
        partyDateMs.toString()
    }

    return buildString {
        append("date=$dateStr")
        append("$aPlayName vs $bPlayName | ")
        append("winner=$winner | ")
        append("total=${totalDuration}ms | ")
        append("paused=${pausesDuration}ms | ")
        append("effective=${effectivePlayDuration}ms | ")
        append("A=${aPlayMs}ms(avg=${aAvgMs}, moves=$aMoves) | ")
        append("B=${bPlayMs}ms(avg=${bAvgMs}, moves=$bMoves) | ")
    }
}

/** Dump a list of PartyResult with index + header. Null-safe elements. */
fun List<PartyResult?>?.toDebugListString(): String =
    buildString {
        if (this@toDebugListString == null) {
            append("PartyResults(NULL)")
            return@buildString
        }

        append("PartyResults(count=${this@toDebugListString.size})")
        if (this@toDebugListString.isEmpty()) {
            append(" — EMPTY")
            return@buildString
        }

        append(":\n")
        this@toDebugListString.forEachIndexed { index, item ->
            append("  #$index ")
            append(item.toDebugString())
            append('\n')
        }
    }

/** Dump one element safely by index. */
fun List<PartyResult?>?.toDebugItemString(index: Int): String {
    if (this == null) return "PartyResults(NULL) item[$index]=N/A"
    if (index !in indices) return "PartyResults(count=$size) item[$index]=OUT_OF_RANGE"
    return "item[$index]=${this[index].toDebugString()}"
}
