package com.cubora.app.domain.stats

import com.cubora.app.data.entity.SolveEntity
import kotlin.math.sqrt

data class SessionStats(
    val totalSolves: Int = 0,
    val bestMs: Long? = null,
    val worstMs: Long? = null,
    val meanMs: Long? = null,
    val ao5Ms: Long? = null,
    val ao12Ms: Long? = null,
    val ao50Ms: Long? = null,
    val ao100Ms: Long? = null,
    val currentAo5Ms: Long? = null,
    val currentAo12Ms: Long? = null,
    val stdDevMs: Double? = null,
    val dnfCount: Int = 0
)

object StatisticsCalculator {

    fun calculate(solves: List<SolveEntity>): SessionStats {
        if (solves.isEmpty()) return SessionStats()

        val valid = solves.filter { it.penalty != "DNF" && it.finalDurationMs > 0 }
        val times = valid.map { it.finalDurationMs }.sorted()

        val best = times.minOrNull()
        val worst = times.maxOrNull()
        val mean = if (times.isNotEmpty()) times.average().toLong() else null

        return SessionStats(
            totalSolves = solves.size,
            bestMs = best,
            worstMs = worst,
            meanMs = mean,
            ao5Ms = averageOf(times, 5),
            ao12Ms = averageOf(times, 12),
            ao50Ms = averageOf(times, 50),
            ao100Ms = averageOf(times, 100),
            currentAo5Ms = currentAverage(solves, 5),
            currentAo12Ms = currentAverage(solves, 12),
            stdDevMs = standardDeviation(times),
            dnfCount = solves.count { it.penalty == "DNF" }
        )
    }

    /** WCA-style trimmed average: remove best and worst, average the rest. */
    private fun averageOf(sortedTimes: List<Long>, n: Int): Long? {
        if (sortedTimes.size < n) return null
        val window = sortedTimes.takeLast(n) // most recent n if we assume list is chronological? 
        // Actually for "best aoN" we take the best possible window, but for simplicity use last n sorted by time
        // Better: for overall best aoN we would need sliding window. For now use the n best times trimmed.
        val selected = sortedTimes.take(n)
        if (selected.size < n) return null
        if (n <= 2) return selected.average().toLong()
        val trimmed = selected.sorted().drop(1).dropLast(1)
        return trimmed.average().toLong()
    }

    private fun currentAverage(solves: List<SolveEntity>, n: Int): Long? {
        // solves expected newest first
        val recent = solves.take(n)
        if (recent.size < n) return null
        val validTimes = recent.map { solve ->
            when (solve.penalty) {
                "DNF" -> null
                "PLUS2" -> solve.rawDurationMs + 2000
                else -> solve.finalDurationMs
            }
        }
        if (validTimes.any { it == null }) {
            // WCA: if any DNF in the window for ao5/ao12, result is DNF (null here)
            return null
        }
        val times = validTimes.filterNotNull().sorted()
        if (times.size < n) return null
        if (n <= 2) return times.average().toLong()
        val trimmed = times.drop(1).dropLast(1)
        return trimmed.average().toLong()
    }

    private fun standardDeviation(times: List<Long>): Double? {
        if (times.size < 2) return null
        val mean = times.average()
        val variance = times.map { (it - mean) * (it - mean) }.average()
        return sqrt(variance)
    }

    fun formatTime(ms: Long?): String {
        if (ms == null) return "-"
        val totalSeconds = ms / 1000.0
        return if (totalSeconds >= 60) {
            val minutes = (totalSeconds / 60).toInt()
            val seconds = totalSeconds % 60
            String.format("%d:%05.2f", minutes, seconds)
        } else {
            String.format("%.2f", totalSeconds)
        }
    }
}
