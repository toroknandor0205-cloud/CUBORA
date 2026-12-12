package com.cubora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.cubora.app.ui.theme.CuboraAccent
import com.cubora.app.ui.theme.CuboraBackground
import com.cubora.app.ui.theme.CuboraCard
import com.cubora.app.ui.theme.CuboraMutedText
import com.cubora.app.ui.theme.CuboraPrimaryText
import com.cubora.app.ui.timer.TimerViewModel

@Composable
fun ProfileScreen(viewModel: TimerViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val stats = state.stats

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CuboraBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "Profile",
            color = CuboraPrimaryText,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "CUBORA · Offline",
            color = CuboraMutedText,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CuboraCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CUBER",
                    color = CuboraAccent,
                    fontSize = 14.sp,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Local Profile",
                    color = CuboraPrimaryText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "No account required",
                    color = CuboraMutedText,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Personal Bests", color = CuboraPrimaryText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStat(Modifier = Modifier.weight(1f), "Best Single", StatisticsCalculator.formatTime(stats.bestMs))
            MiniStat(modifier = Modifier.weight(1f), "Best Ao5", StatisticsCalculator.formatTime(stats.ao5Ms ?: stats.currentAo5Ms))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStat(modifier = Modifier.weight(1f), "Best Ao12", StatisticsCalculator.formatTime(stats.ao12Ms ?: stats.currentAo12Ms))
            MiniStat(modifier = Modifier.weight(1f), "Total Solves", stats.totalSolves.toString())
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Version 0.4.0 · Phases 1–4",
            color = CuboraMutedText,
            fontSize = 12.sp
        )
        Text(
            text = "Timer · Scramble · Stats · Academy",
            color = CuboraMutedText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MiniStat(modifier: Modifier = Modifier, label: String, value: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CuboraCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = CuboraMutedText, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = CuboraPrimaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
