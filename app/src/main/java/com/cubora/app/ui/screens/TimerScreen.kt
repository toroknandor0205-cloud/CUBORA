package com.cubora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cubora.app.domain.stats.StatisticsCalculator
import com.cubora.app.domain.timer.TimerState
import com.cubora.app.ui.theme.CuboraAccent
import com.cubora.app.ui.theme.CuboraBackground
import com.cubora.app.ui.theme.CuboraCard
import com.cubora.app.ui.theme.CuboraMutedText
import com.cubora.app.ui.theme.CuboraPrimaryText
import com.cubora.app.ui.theme.CuboraSecondaryText
import com.cubora.app.ui.timer.TimerViewModel

@Composable
fun TimerScreen(viewModel: TimerViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    // Auto-save when timer stops
    LaunchedEffect(state.timer.state) {
        if (state.timer.state == TimerState.STOPPED && state.timer.displayTimeMs > 0) {
            viewModel.onStopAndSave()
        }
    }

    val timeColor = when (state.timer.state) {
        TimerState.HOLDING -> if (state.timer.holdProgress >= 1f) CuboraAccent else CuboraSecondaryText
        TimerState.READY -> CuboraAccent
        TimerState.INSPECTION -> CuboraAccent
        TimerState.RUNNING -> CuboraPrimaryText
        else -> CuboraPrimaryText
    }

    val displayText = when (state.timer.state) {
        TimerState.INSPECTION -> {
            val sec = (state.timer.inspectionRemainingMs / 1000).toInt()
            sec.toString()
        }
        else -> StatisticsCalculator.formatTime(state.timer.displayTimeMs)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CuboraBackground)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        viewModel.onPressDown()
                        tryAwaitRelease()
                        viewModel.onPressUp()
                    }
                )
            }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: session + scramble
            Text(
                text = state.currentSession?.name ?: "Session",
                color = CuboraMutedText,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.scramble,
                color = CuboraPrimaryText,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Big timer
            Text(
                text = displayText,
                color = timeColor,
                fontSize = 72.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1).sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when (state.timer.state) {
                    TimerState.IDLE -> "Hold to start"
                    TimerState.HOLDING -> if (state.timer.holdProgress >= 1f) "Release" else "Hold..."
                    TimerState.READY -> "Release to start"
                    TimerState.INSPECTION -> "Inspection"
                    TimerState.RUNNING -> "Tap to stop"
                    TimerState.STOPPED -> "Stopped"
                },
                color = CuboraSecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatChip("Ao5", StatisticsCalculator.formatTime(state.stats.currentAo5Ms))
                StatChip("Ao12", StatisticsCalculator.formatTime(state.stats.currentAo12Ms))
                StatChip("Best", StatisticsCalculator.formatTime(state.stats.bestMs))
                StatChip("Mean", StatisticsCalculator.formatTime(state.stats.meanMs))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmallAction("New Scramble") { viewModel.newScramble() }
                SmallAction("+2") { viewModel.applyPenalty("PLUS2") }
                SmallAction("DNF") { viewModel.applyPenalty("DNF") }
                SmallAction("Delete") { viewModel.deleteLastSolve() }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Last few times
            if (state.recentSolves.isNotEmpty()) {
                Text(
                    text = state.recentSolves.take(5).joinToString("  ·  ") {
                        val t = StatisticsCalculator.formatTime(it.finalDurationMs)
                        when (it.penalty) {
                            "PLUS2" -> "$t+"
                            "DNF" -> "DNF"
                            else -> t
                        }
                    },
                    color = CuboraMutedText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = CuboraMutedText, fontSize = 11.sp)
        Text(text = value, color = CuboraPrimaryText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SmallAction(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = CuboraSecondaryText)
    ) {
        Text(text = text, fontSize = 13.sp)
    }
}
