package com.cubora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cubora.app.data.CuboraDatabase
import com.cubora.app.data.entity.AlgorithmEntity
import com.cubora.app.ui.theme.CuboraAccent
import com.cubora.app.ui.theme.CuboraBackground
import com.cubora.app.ui.theme.CuboraCard
import com.cubora.app.ui.theme.CuboraMutedText
import com.cubora.app.ui.theme.CuboraPrimaryText
import com.cubora.app.ui.theme.CuboraSecondaryText

@Composable
fun LearnScreen() {
    val context = LocalContext.current
    val db = remember { CuboraDatabase.getInstance(context) }
    val algorithms by db.algorithmDao().getAllAlgorithms().collectAsState(initial = emptyList())

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val categories = listOf("All", "Beginner", "2-Look OLL", "2-Look PLL", "Full PLL")

    val filtered = if (selectedCategory == null || selectedCategory == "All") {
        algorithms
    } else {
        algorithms.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CuboraBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "Academy",
            color = CuboraPrimaryText,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Algorithms & training",
            color = CuboraMutedText,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Category chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val selected = (cat == "All" && selectedCategory == null) || cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = if (cat == "All") null else cat },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CuboraAccent,
                        selectedLabelColor = CuboraBackground,
                        containerColor = CuboraCard,
                        labelColor = CuboraSecondaryText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${filtered.size} algorithms",
            color = CuboraMutedText,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { algo ->
                AlgorithmCard(algo)
            }
        }
    }
}

@Composable
private fun AlgorithmCard(algo: AlgorithmEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CuboraCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = algo.name,
                    color = CuboraPrimaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = algo.category,
                    color = CuboraMutedText,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = algo.moves,
                color = CuboraAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            if (algo.recognition.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = algo.recognition,
                    color = CuboraSecondaryText,
                    fontSize = 12.sp
                )
            }
        }
    }
}
