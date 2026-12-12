package com.cubora.app.ui.timer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cubora.app.data.CuboraDatabase
import com.cubora.app.data.entity.SessionEntity
import com.cubora.app.data.entity.SolveEntity
import com.cubora.app.domain.scramble.ScrambleGenerator
import com.cubora.app.domain.stats.SessionStats
import com.cubora.app.domain.stats.StatisticsCalculator
import com.cubora.app.domain.timer.TimerEngine
import com.cubora.app.domain.timer.TimerState
import com.cubora.app.domain.timer.TimerUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class TimerScreenState(
    val timer: TimerUiState = TimerUiState(),
    val scramble: String = "",
    val currentSession: SessionEntity? = null,
    val recentSolves: List<SolveEntity> = emptyList(),
    val stats: SessionStats = SessionStats(),
    val lastSolveMs: Long? = null
)

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CuboraDatabase.getInstance(application)
    private val solveDao = db.solveDao()
    private val sessionDao = db.sessionDao()

    private val engine = TimerEngine()
    private var tickerJob: Job? = null

    private val _scramble = MutableStateFlow(ScrambleGenerator.generate3x3())
    private val _lastSolveMs = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<TimerScreenState> = combine(
        engine.uiState,
        _scramble,
        sessionDao.getCurrentSession(),
        solveDao.getRecentSolves(50),
        _lastSolveMs
    ) { timer, scramble, session, solves, lastSolve ->
        val sessionSolves = if (session != null) {
            solves.filter { it.sessionId == session.id }
        } else emptyList()
        TimerScreenState(
            timer = timer,
            scramble = scramble,
            currentSession = session,
            recentSolves = sessionSolves,
            stats = StatisticsCalculator.calculate(sessionSolves),
            lastSolveMs = lastSolve
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TimerScreenState()
    )

    init {
        viewModelScope.launch {
            // Ensure a current session exists
            val current = sessionDao.getCurrentSessionOnce()
            if (current == null) {
                sessionDao.insert(SessionEntity(name = "Session 1", isCurrent = true))
            }
        }
        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                engine.tick()
                delay(16) // ~60fps
            }
        }
    }

    fun onPressDown() = engine.onPressDown()
    fun onPressUp() = engine.onPressUp()

    fun onStopAndSave() {
        val timeMs = engine.stop()
        viewModelScope.launch {
            val session = sessionDao.getCurrentSessionOnce() ?: return@launch
            val scramble = _scramble.value
            val solve = SolveEntity(
                timestamp = System.currentTimeMillis(),
                puzzleType = "333",
                rawDurationMs = timeMs,
                penalty = "NONE",
                finalDurationMs = timeMs,
                scramble = scramble,
                sessionId = session.id
            )
            solveDao.insert(solve)
            _lastSolveMs.value = timeMs
            // New scramble for next solve
            _scramble.value = ScrambleGenerator.generate3x3()
        }
    }

    fun applyPenalty(penalty: String) {
        viewModelScope.launch {
            val session = sessionDao.getCurrentSessionOnce() ?: return@launch
            val solves = solveDao.getSolvesForSessionOnce(session.id)
            val last = solves.maxByOrNull { it.timestamp } ?: return@launch
            val finalMs = when (penalty) {
                "PLUS2" -> last.rawDurationMs + 2000
                "DNF" -> 0L
                else -> last.rawDurationMs
            }
            solveDao.update(
                last.copy(
                    penalty = penalty,
                    finalDurationMs = finalMs
                )
            )
        }
    }

    fun deleteLastSolve() {
        viewModelScope.launch {
            val session = sessionDao.getCurrentSessionOnce() ?: return@launch
            val solves = solveDao.getSolvesForSessionOnce(session.id)
            val last = solves.maxByOrNull { it.timestamp } ?: return@launch
            solveDao.delete(last)
        }
    }

    fun newScramble() {
        _scramble.value = ScrambleGenerator.generate3x3()
        engine.reset()
    }

    fun resetTimer() {
        engine.reset()
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }
}
