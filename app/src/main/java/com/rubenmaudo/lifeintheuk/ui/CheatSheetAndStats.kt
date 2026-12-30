package com.rubenmaudo.lifeintheuk.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rubenmaudo.lifeintheuk.data.CheatSheetData
import com.rubenmaudo.lifeintheuk.model.ChapterStat
import com.rubenmaudo.lifeintheuk.model.ExamHistoryEntry
import com.rubenmaudo.lifeintheuk.ui.theme.LocalAppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CheatSheetScreen() {
    val colors = LocalAppColors.current
    var query by remember { mutableStateOf("") }
    val expandedMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            // Expand the first two high-yield sections by default
            CheatSheetData.sections.forEachIndexed { idx, s ->
                put(s.title, idx < 2)
            }
        }
    }

    val trimmed = query.trim().lowercase()
    val filteredSections = remember(trimmed) {
        if (trimmed.isEmpty()) {
            CheatSheetData.sections
        } else {
            CheatSheetData.sections.mapNotNull { section ->
                val matchesTitle = section.title.lowercase().contains(trimmed) ||
                    section.subtitle.lowercase().contains(trimmed)
                val matchingItems = if (matchesTitle) {
                    section.items
                } else {
                    section.items.filter {
                        it.key.lowercase().contains(trimmed) || it.value.lowercase().contains(trimmed)
                    }
                }
                if (matchingItems.isEmpty()) null else section.copy(items = matchingItems)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search dates, kings, ages, saints...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredSections, key = { it.title }) { section ->
                val isExpanded = trimmed.isNotEmpty() || (expandedMap[section.title] == true)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedMap[section.title] = !isExpanded }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = section.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = section.subtitle,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = colors.textSecondary
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HorizontalDivider(color = colors.cardBorder)
                                section.items.forEach { item ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = item.key,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primaryAccent
                                        )
                                        Text(
                                            text = item.value,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterStatsCard(
    stats: List<ChapterStat>,
    onPracticeChapter: (String) -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Mastery by Chapter",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            stats.forEach { stat ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onPracticeChapter(stat.category) }
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stat.category,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        val accStr = stat.accuracyPercent?.let { " · $it% acc" } ?: ""
                        Text(
                            text = "${stat.mastered}/${stat.total} (${stat.masteredPercent}%)$accStr",
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { stat.masteredPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = if (stat.masteredPercent >= 75) colors.success else colors.primaryAccent,
                        trackColor = colors.progressTrack
                    )
                }
            }
            Text(
                text = "Tap any chapter to drill it in Study mode",
                fontSize = 11.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
fun ExamHistoryCard(history: List<ExamHistoryEntry>) {
    val colors = LocalAppColors.current
    val dateFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mock Exam History",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                if (history.isNotEmpty()) {
                    val passCount = history.count { it.passed }
                    Text(
                        text = "$passCount/${history.size} passed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.success
                    )
                }
            }

            if (history.isEmpty()) {
                Text(
                    text = "No mock exams completed yet. Take your first 24-question exam above!",
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
            } else {
                history.take(10).forEach { entry ->
                    val pct = if (entry.total == 0) 0 else ((entry.score * 100f) / entry.total).toInt()
                    val accent = if (entry.passed) colors.success else colors.error
                    val mins = entry.elapsedSeconds / 60
                    val secs = entry.elapsedSeconds % 60
                    val dur = "%02d:%02d".format(mins, secs)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${entry.score} / ${entry.total} ($pct%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${dateFmt.format(Date(entry.timestampMillis))} · $dur",
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (entry.passed) colors.successContainer else colors.errorContainer,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (entry.passed) "PASSED" else "FAILED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
