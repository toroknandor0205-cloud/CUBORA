package com.cubora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cubora.app.domain.stats.StatisticsCalculator
import com.cubora.app.ui.theme.CuboraBackground
import com.cubora.app.ui.theme.CuboraCard
import com.cubora.app.ui.theme.CuboraMutedText
import com.cubora.app.ui.theme.CuboraPrimaryText
import com.cubora.app.ui.theme.CuboraSecondaryText
import com.cubora.app.ui.timer.TimerViewModel

@Composable
fun StatisticsScreen(viewModel: TimerViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val stats = state.stats

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CuboraBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "Statistics",
            color = CuboraPrimaryText,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = state.currentSession?.name ?: "Current session",
            color = CuboraMutedText,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Overview cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(Modifier = Modifier.weight(1f), label = "Solves", value = stats.totalSolves.toString())
            StatCard(modifier = Modifier.weight(1f), label = "Best", value = StatisticsCalculator.formatTime(stats.bestMs))
            StatCard(modifier = Modifier.weight(1f), label = "Mean", value = StatisticsCalculator.formatTime(stats.meanMs))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), label = "Ao5", value = StatisticsCalculator.formatTime(stats.currentAo5Ms ?: stats.ao5Ms))
            StatCard(modifier = Modifier.weight(1f), label = "Ao12", value = StatisticsCalculator.formatTime(stats.currentAo12Ms ?: stats.ao12Ms))
            StatCard(modifier = Modifier.weight(1f), label = "Ao50", value = StatisticsCalculator.formatTime(stats.ao50Ms))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), label = "Worst", value = StatisticsCalculator.formatTime(stats.worstMs))
            StatCard(modifier = Modifier.weight(1f), label = "Std Dev", value = stats.stdDevMs?.let { String.format("%.2f", it / 1000.0) } ?: "-")
            StatCard(modifier = Modifier.weight(1f), label = "DNFs", value = stats.dnfCount.toString())
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Recent Solves",
            color = CuboraPrimaryText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (state.recentSolves.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No solves yet. Go to Timer and start practicing.", color = CuboraMutedText)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(state.recentSolves.take(30)) { solve ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CuboraCard, RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (solve.penalty) {
                                "PLUS2" -> StatisticsCalculator.formatTime(solve.finalDurationMs) + "+"
                                "DNF" -> "DNF"
                                else -> StatisticsCalculator.formatTime(solve.finalDurationMs)
                            },
                            color = CuboraPrimaryText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = solve.scramble.take(24) + if (solve.scramble.length > 24) "…" else "",
                            color = CuboraMutedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier = Modifier, label: String, value: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CuboraCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = CuboraMutedText, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = CuboraPrimaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
