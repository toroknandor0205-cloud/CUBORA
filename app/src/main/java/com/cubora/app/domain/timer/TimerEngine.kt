package com.cubora.app.domain.timer

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class TimerState {
    IDLE, HOLDING, INSPECTION, READY, RUNNING, STOPPED
}

data class TimerUiState(
    val state: TimerState = TimerState.IDLE,
    val displayTimeMs: Long = 0L,
    val inspectionRemainingMs: Long = 15000L,
    val isInspectionOvertime: Boolean = false,
    val holdProgress: Float = 0f
)

class TimerEngine(
    private val inspectionDurationMs: Long = 15000L,
    private val holdDurationMs: Long = 300L
) {
    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var startElapsedRealtime = 0L
    private var inspectionStart = 0L
    private var holdStart = 0L
    private var accumulatedMs = 0L

    fun onPressDown() {
        when (_uiState.value.state) {
            TimerState.IDLE, TimerState.STOPPED -> {
                holdStart = SystemClock.elapsedRealtime()
                _uiState.value = _uiState.value.copy(
                    state = TimerState.HOLDING,
                    holdProgress = 0f
                )
            }
            TimerState.RUNNING -> {
                // Stop on press
                stop()
            }
            else -> {}
        }
    }

    fun onPressUp() {
        val current = _uiState.value
        when (current.state) {
            TimerState.HOLDING -> {
                val held = SystemClock.elapsedRealtime() - holdStart
                if (held >= holdDurationMs) {
                    // Start inspection or running
                    startInspection()
                } else {
                    _uiState.value = current.copy(state = TimerState.IDLE, holdProgress = 0f)
                }
            }
            TimerState.READY -> {
                startRunning()
            }
            else -> {}
        }
    }

    fun tick() {
        val now = SystemClock.elapsedRealtime()
        val current = _uiState.value

        when (current.state) {
            TimerState.HOLDING -> {
                val held = now - holdStart
                val progress = (held.toFloat() / holdDurationMs).coerceIn(0f, 1f)
                if (held >= holdDurationMs) {
                    _uiState.value = current.copy(
                        state = TimerState.READY,
                        holdProgress = 1f
                    )
                } else {
                    _uiState.value = current.copy(holdProgress = progress)
                }
            }
            TimerState.INSPECTION -> {
                val elapsed = now - inspectionStart
                val remaining = inspectionDurationMs - elapsed
                if (remaining <= 0) {
                    // Auto start after inspection (or overtime)
                    startRunning()
                } else {
                    _uiState.value = current.copy(
                        inspectionRemainingMs = remaining,
                        isInspectionOvertime = false,
                        displayTimeMs = remaining
                    )
                }
            }
            TimerState.RUNNING -> {
                val elapsed = now - startElapsedRealtime + accumulatedMs
                _uiState.value = current.copy(displayTimeMs = elapsed)
            }
            else -> {}
        }
    }

    private fun startInspection() {
        inspectionStart = SystemClock.elapsedRealtime()
        _uiState.value = TimerUiState(
            state = TimerState.INSPECTION,
            displayTimeMs = inspectionDurationMs,
            inspectionRemainingMs = inspectionDurationMs
        )
    }

    private fun startRunning() {
        startElapsedRealtime = SystemClock.elapsedRealtime()
        accumulatedMs = 0L
        _uiState.value = TimerUiState(
            state = TimerState.RUNNING,
            displayTimeMs = 0L
        )
    }

    fun stop(): Long {
        val now = SystemClock.elapsedRealtime()
        val finalMs = now - startElapsedRealtime + accumulatedMs
        _uiState.value = TimerUiState(
            state = TimerState.STOPPED,
            displayTimeMs = finalMs
        )
        return finalMs
    }

    fun reset() {
        _uiState.value = TimerUiState()
        accumulatedMs = 0L
    }

    fun getCurrentTimeMs(): Long = _uiState.value.displayTimeMs
}
