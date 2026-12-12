package com.cubora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cubora.app.ui.theme.CuboraBackground
import com.cubora.app.ui.theme.CuboraMutedText
import com.cubora.app.ui.theme.CuboraPrimaryText

@Composable
fun CompeteScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CuboraBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Compete",
                color = CuboraPrimaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Daily challenges, achievements\nand leaderboards come in Phase 6.",
                color = CuboraMutedText,
                fontSize = 14.sp
            )
        }
    }
}
