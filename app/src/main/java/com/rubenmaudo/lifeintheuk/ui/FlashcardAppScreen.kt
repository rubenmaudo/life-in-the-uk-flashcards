package com.rubenmaudo.lifeintheuk.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rubenmaudo.lifeintheuk.BuildConfig
import com.rubenmaudo.lifeintheuk.model.AppTab
import com.rubenmaudo.lifeintheuk.model.BankStatusFilter
import com.rubenmaudo.lifeintheuk.model.CardProgress
import com.rubenmaudo.lifeintheuk.model.MockExamState
import com.rubenmaudo.lifeintheuk.model.Question
import com.rubenmaudo.lifeintheuk.model.QuestionType
import com.rubenmaudo.lifeintheuk.model.StudyMode
import com.rubenmaudo.lifeintheuk.ui.theme.LocalAppColors
import com.rubenmaudo.lifeintheuk.util.HapticHelper

private val CATEGORIES = listOf(
    "All",
    "Values & Principles",
    "What is the UK?",
    "UK History",
    "Modern Society",
    "Government & Law"
)

@Composable
fun FlashcardAppScreen(viewModel: FlashcardViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalAppColors.current

    var selectedTab by remember { mutableStateOf(AppTab.STUDY) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.pageBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AppTopBar(
                state = state,
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                onToggleTheme = { viewModel.cycleDarkLight(colors.isDark) },
                onSetTarget = { viewModel.setMasteryTarget(it) },
                onOpenSettings = { showSettingsDialog = true }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            // Update available banner
            if (state.availableUpdate != null) {
                Surface(
                    color = colors.primaryAccent.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSettingsDialog = true }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Update v${state.availableUpdate!!.versionName} available — tap to install",
                            color = colors.primaryAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            when (selectedTab) {
                AppTab.STUDY -> StudyScreen(
                    state = state,
                    viewModel = viewModel,
                    onOpenBank = { selectedTab = AppTab.BANK }
                )
                AppTab.EXAM -> ExamScreen(
                    state = state,
                    viewModel = viewModel,
                    onPracticeChapter = { cat ->
                        viewModel.setSelectedCategory(cat)
                        viewModel.setStudyMode(StudyMode.ACTIVE)
                        selectedTab = AppTab.STUDY
                    }
                )
                AppTab.GUIDE -> CheatSheetScreen()
                AppTab.BANK -> CardBankScreen(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }

    if (showSettingsDialog) {
        val activityContext = LocalContext.current
        SettingsAndUpdateDialog(
            state = state,
            onDismiss = { showSettingsDialog = false },
            onCheckUpdate = { viewModel.checkForUpdateManually() },
            onInstallUpdate = { viewModel.downloadAndInstallUpdate(activityContext) },
            onOpenInBrowser = {
                state.availableUpdate?.downloadUrl?.let { url ->
                    com.rubenmaudo.lifeintheuk.updater.GitHubUpdater.openDownloadInBrowser(activityContext, url)
                }
            },
            onResetProgress = {
                viewModel.resetAllProgress()
                showSettingsDialog = false
            }
        )
    }
}

@Composable
private fun AppTopBar(
    state: FlashcardUiState,
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onToggleTheme: () -> Unit,
    onSetTarget: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        color = colors.cardSurface,
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Title + Compact Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Life in the UK",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.masteredCount}/${state.totalCount} mastered · ${state.favoriteCount} ★",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // 2x / 3x streak target pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.pageBackground,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        Row(modifier = Modifier.padding(2.dp)) {
                            listOf(2, 3).forEach { target ->
                                val selected = state.masteryTarget == target
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) colors.primaryAccent else Color.Transparent)
                                        .clickable { onSetTarget(target) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${target}x",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) colors.onPrimaryAccent else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (colors.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle Light/Dark theme",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Settings & Updates",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Compact Segmented Navigation Pill (replaces bulky bottom NavigationBar)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.pageBackground,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    AppTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val label = when (tab) {
                            AppTab.STUDY -> "Study"
                            AppTab.EXAM -> if (state.mockExam.isRunning) {
                                formatTime(state.mockExam.remainingSeconds)
                            } else {
                                "Exam"
                            }
                            AppTab.GUIDE -> "Guide"
                            AppTab.BANK -> "Bank"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isSelected) colors.primaryAccent else Color.Transparent)
                                .clickable { onSelectTab(tab) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.onPrimaryAccent else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== STUDY SCREEN ====================

@Composable
private fun StudyScreen(
    state: FlashcardUiState,
    viewModel: FlashcardViewModel,
    onOpenBank: () -> Unit
) {
    val colors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Gamified Progress Header
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.masteredPercent}% Mastered",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = colors.textPrimary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.favoriteContainer,
                        border = BorderStroke(1.dp, colors.favorite.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = colors.favorite,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${state.dailyStreak}d streak",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.favorite
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        Text(
                            text = "Active: ${state.activeCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { state.masteredPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = colors.success,
                trackColor = colors.progressTrack
            )
        }

        // Study Mode chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudyMode.entries.forEach { mode ->
                val selected = state.studyMode == mode
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) colors.primaryAccent else colors.cardSurface,
                    border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.cardBorder),
                    modifier = Modifier.clickable { viewModel.setStudyMode(mode) }
                ) {
                    Text(
                        text = if (mode == StudyMode.FAVORITES) "★ ${mode.label}" else mode.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) colors.onPrimaryAccent else colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CATEGORIES.forEach { cat ->
                val selected = state.selectedCategory == cat
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) colors.chipBackground else Color.Transparent,
                    border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.cardBorder),
                    modifier = Modifier.clickable { viewModel.setSelectedCategory(cat) }
                ) {
                    Text(
                        text = cat,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) colors.primaryAccent else colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Flashcard or Empty State
        val card = state.currentCard
        if (card == null) {
            EmptyDeckCard(
                mode = state.studyMode,
                onPracticeAll = { viewModel.setStudyMode(StudyMode.ALL) },
                onOpenBank = onOpenBank
            )
        } else {
            val progress = state.progressMap[card.id] ?: CardProgress()
            AnimatedContent(
                targetState = card.id,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "flashcard_transition"
            ) { _ ->
                FlashcardContent(
                    card = card,
                    progress = progress,
                    state = state,
                    onTapOption = { viewModel.onOptionTapped(it) },
                    onCheckAnswer = { viewModel.submitAnswer() },
                    onNextCard = { viewModel.pickNextCard() },
                    onToggleFavorite = { viewModel.toggleFavorite(card.id) },
                    onToggleMemorized = { viewModel.toggleMemorized(card.id, advanceIfCurrent = true) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ==================== MOCK EXAM SCREEN (24 RANDOM QUESTIONS, 45 MIN) ====================

@Composable
private fun ExamScreen(
    state: FlashcardUiState,
    viewModel: FlashcardViewModel,
    onPracticeChapter: (String) -> Unit
) {
    val exam = state.mockExam
    when {
        !exam.isRunning && !exam.isFinished -> ExamIntroScreen(
            state = state,
            onStartExam = { viewModel.startMockExam() },
            onPracticeChapter = onPracticeChapter
        )
        exam.isRunning -> ExamActiveScreen(
            exam = exam,
            viewModel = viewModel
        )
        else -> ExamResultsScreen(
            exam = exam,
            progressMap = state.progressMap,
            onRetakeExam = { viewModel.startMockExam() },
            onToggleFavorite = { viewModel.toggleFavorite(it) }
        )
    }
}

@Composable
private fun ExamIntroScreen(
    state: FlashcardUiState,
    onStartExam: () -> Unit,
    onPracticeChapter: (String) -> Unit
) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(colors.primaryAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Quiz,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "Official Format Mock Exam",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "24 random questions drawn from your ${state.totalCount}-question bank.",
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExamStatBox("24", "Random Qs", Modifier.weight(1f))
                    ExamStatBox("45 min", "Time Limit", Modifier.weight(1f))
                    ExamStatBox("18 / 24", "Pass (75%)", Modifier.weight(1f))
                }

                Button(
                    onClick = onStartExam,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.onPrimaryAccent
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Start Mock Exam",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        ChapterStatsCard(
            stats = state.chapterStats,
            onPracticeChapter = onPracticeChapter
        )

        ExamHistoryCard(history = state.examHistory)

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ExamStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.pageBackground,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
            Text(label, fontSize = 11.sp, color = colors.textSecondary)
        }
    }
}

@Composable
private fun ExamActiveScreen(
    exam: MockExamState,
    viewModel: FlashcardViewModel
) {
    val colors = LocalAppColors.current
    val q = exam.questions.getOrNull(exam.currentIndex) ?: return
    val opts = exam.shuffledOptionsMap[q.id].orEmpty()
    val selected = exam.selectedAnswers[q.id].orEmpty()
    var showFinishConfirm by remember { mutableStateOf(false) }

    val isMulti = q.type == QuestionType.MULTIPLE
    val isBinary = q.type == QuestionType.TRUE_FALSE || q.type == QuestionType.YES_NO
    val typeLabel = when (q.type) {
        QuestionType.SINGLE -> "Single Choice"
        QuestionType.MULTIPLE -> "Select ${q.requiredSelections} Answers"
        QuestionType.TRUE_FALSE -> "True / False"
        QuestionType.YES_NO -> "Yes / No"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Timer & Progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${exam.currentIndex + 1} of ${exam.questions.size}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${exam.answeredCount}/${exam.questions.size} done",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
                val lowTime = exam.remainingSeconds < 5 * 60
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (lowTime) colors.errorContainer else colors.cardSurface,
                    border = BorderStroke(1.dp, if (lowTime) colors.error else colors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Timer,
                            contentDescription = null,
                            tint = if (lowTime) colors.error else colors.primaryAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = formatTime(exam.remainingSeconds),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (lowTime) colors.error else colors.textPrimary
                        )
                    }
                }
            }
        }

        // Question number jump strip (1..24)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(exam.questions) { idx, item ->
                val isCurrent = idx == exam.currentIndex
                val isAnswered = (exam.selectedAnswers[item.id]?.size ?: 0) == item.requiredSelections
                val bg = when {
                    isCurrent -> colors.primaryAccent
                    isAnswered -> colors.success.copy(alpha = 0.22f)
                    else -> colors.cardSurface
                }
                val fg = when {
                    isCurrent -> colors.onPrimaryAccent
                    isAnswered -> colors.success
                    else -> colors.textSecondary
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(
                            1.dp,
                            if (isCurrent) colors.primaryAccent else if (isAnswered) colors.success else colors.cardBorder,
                            CircleShape
                        )
                        .clickable { viewModel.examGoTo(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${idx + 1}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = fg
                    )
                }
            }
        }

        // Exam Question Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = if (colors.isDark) 0.dp else 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${q.category} · $typeLabel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = q.question,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.sp,
                        color = colors.textPrimary
                    )
                    if (isMulti) {
                        Text(
                            text = "Selected ${selected.size} of ${q.requiredSelections}",
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                if (isBinary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        opts.forEachIndexed { idx, opt ->
                            TactileOptionTile(
                                text = opt.text,
                                badgeLetter = null,
                                isSelected = idx in selected,
                                isCorrectOption = false,
                                hasSubmitted = false,
                                centered = true,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.onExamOptionTapped(idx) }
                            )
                        }
                    }
                } else {
                    val letters = listOf("A", "B", "C", "D", "E", "F")
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        opts.forEachIndexed { idx, opt ->
                            TactileOptionTile(
                                text = opt.text,
                                badgeLetter = letters.getOrElse(idx) { "${idx + 1}" },
                                isSelected = idx in selected,
                                isCorrectOption = false,
                                hasSubmitted = false,
                                centered = false,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { viewModel.onExamOptionTapped(idx) }
                            )
                        }
                    }
                }
            }
        }

        // Prev / Finish / Next row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { viewModel.examPrev() },
                enabled = exam.currentIndex > 0,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("← Prev")
            }

            if (exam.currentIndex < exam.questions.lastIndex) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showFinishConfirm = true }) {
                        Text("Finish", color = colors.textSecondary, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { viewModel.examNext() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = colors.onPrimaryAccent
                        )
                    ) {
                        Text("Next →", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Button(
                    onClick = { showFinishConfirm = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.success,
                        contentColor = Color.White
                    )
                ) {
                    Text("Submit Exam", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showFinishConfirm) {
        val unanswered = exam.questions.size - exam.answeredCount
        AlertDialog(
            onDismissRequest = { showFinishConfirm = false },
            title = { Text("Finish Mock Exam?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (unanswered > 0) {
                        "You still have $unanswered unanswered question${if (unanswered == 1) "" else "s"}. Submit anyway?"
                    } else {
                        "You've answered all ${exam.questions.size} questions. Ready to see your score?"
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showFinishConfirm = false
                    viewModel.finishMockExam()
                }) {
                    Text("Submit Exam")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishConfirm = false }) {
                    Text("Keep Reviewing")
                }
            }
        )
    }
}

@Composable
private fun ExamResultsScreen(
    exam: MockExamState,
    progressMap: Map<String, CardProgress>,
    onRetakeExam: () -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val score = exam.score
    val total = exam.questions.size
    val pct = if (total == 0) 0 else ((score * 100f) / total).toInt()
    val passed = exam.passed
    val accent = if (passed) colors.success else colors.error
    val container = if (passed) colors.successContainer else colors.errorContainer

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = container,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (passed) "PASSED ✓" else "NOT PASSED ✕",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    Text(
                        text = "$score / $total ($pct%)",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Pass mark: 18/24 (75%) · Time: ${formatTime(exam.elapsedSeconds)}",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onRetakeExam,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = colors.onPrimaryAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start New Random Exam (24 Qs)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Review All $total Answers",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        itemsIndexed(exam.questions) { idx, q ->
            val correct = exam.isQuestionCorrect(q)
            val opts = exam.shuffledOptionsMap[q.id].orEmpty()
            val chosenShuffled = exam.selectedAnswers[q.id].orEmpty()
            val chosenText = if (chosenShuffled.isEmpty()) {
                "Not answered"
            } else {
                chosenShuffled.sorted().mapNotNull { opts.getOrNull(it)?.text }.joinToString(" • ")
            }
            val correctText = q.correctIndices.sorted().joinToString(" • ") { q.options[it] }
            val p = progressMap[q.id] ?: CardProgress()
            val rowAccent = if (correct) colors.success else colors.error

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, rowAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Q${idx + 1} · ${if (correct) "✓ Correct" else "✕ Incorrect"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = rowAccent
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (p.favorite) colors.favoriteContainer else Color.Transparent,
                            border = BorderStroke(1.dp, if (p.favorite) colors.favorite else colors.cardBorder),
                            modifier = Modifier.clickable { onToggleFavorite(q.id) }
                        ) {
                            Text(
                                text = if (p.favorite) "★ Favorited" else "☆ Favorite",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (p.favorite) colors.favorite else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = q.question,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    if (!correct) {
                        Text(
                            text = "Your answer: $chosenText",
                            fontSize = 12.sp,
                            color = colors.error
                        )
                    }
                    Text(
                        text = "Correct: $correctText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.success
                    )
                    Text(
                        text = q.explanation,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

// ==================== SHARED FLASHCARD COMPONENTS ====================

@Composable
private fun FlashcardContent(
    card: Question,
    progress: CardProgress,
    state: FlashcardUiState,
    onTapOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextCard: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleMemorized: () -> Unit
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val isMulti = card.type == QuestionType.MULTIPLE
    val isBinary = card.type == QuestionType.TRUE_FALSE || card.type == QuestionType.YES_NO
    var dragOffsetX by remember(card.id) { mutableFloatStateOf(0f) }

    val typeLabel = when (card.type) {
        QuestionType.SINGLE -> "Single Choice"
        QuestionType.MULTIPLE -> "Select ${card.requiredSelections} Answers"
        QuestionType.TRUE_FALSE -> "True / False"
        QuestionType.YES_NO -> "Yes / No"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = if (colors.isDark) 0.dp else 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = dragOffsetX
                    rotationZ = (dragOffsetX / 42f).coerceIn(-8f, 8f)
                    alpha = (1f - (kotlin.math.abs(dragOffsetX) / 650f)).coerceIn(0.6f, 1f)
                }
                .pointerInput(card.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffsetX < -140f) {
                                HapticHelper.swipe(context)
                                onNextCard()
                            }
                            dragOffsetX = 0f
                        },
                        onDragCancel = { dragOffsetX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-260f, 60f)
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "${card.category} · $typeLabel",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until state.masteryTarget) {
                            val filled = i < progress.streak
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (filled) colors.success else colors.progressTrack),
                                contentAlignment = Alignment.Center
                            ) {
                                if (filled) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = card.question,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.sp,
                        color = colors.textPrimary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isMulti && !state.hasSubmitted) {
                                "Selected ${state.selectedShuffledIndices.size} of ${card.requiredSelections}"
                            } else {
                                card.source
                            },
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                        if (progress.favorite) {
                            Text(
                                text = "· ★ Pinned (repeats indefinitely)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.favorite
                            )
                        }
                    }
                }

                if (isBinary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.shuffledOptions.forEachIndexed { idx, opt ->
                            TactileOptionTile(
                                text = opt.text,
                                badgeLetter = null,
                                isSelected = idx in state.selectedShuffledIndices,
                                isCorrectOption = opt.originalIndex in card.correctIndices,
                                hasSubmitted = state.hasSubmitted,
                                centered = true,
                                modifier = Modifier.weight(1f),
                                onClick = { onTapOption(idx) }
                            )
                        }
                    }
                } else {
                    val letters = listOf("A", "B", "C", "D", "E", "F")
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        state.shuffledOptions.forEachIndexed { idx, opt ->
                            TactileOptionTile(
                                text = opt.text,
                                badgeLetter = letters.getOrElse(idx) { "${idx + 1}" },
                                isSelected = idx in state.selectedShuffledIndices,
                                isCorrectOption = opt.originalIndex in card.correctIndices,
                                hasSubmitted = state.hasSubmitted,
                                centered = false,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onTapOption(idx) }
                            )
                        }
                    }
                }

                if (state.hasSubmitted) {
                    val ok = state.lastAnswerCorrect == true
                    val bannerBg = if (ok) colors.successContainer else colors.errorContainer
                    val bannerAccent = if (ok) colors.success else colors.error
                    val statusLine = when {
                        ok && progress.favorite -> "Correct! ★ Pinned — will keep repeating."
                        ok && progress.mastered -> "Mastered (${state.masteryTarget}/${state.masteryTarget})! Retired from active deck."
                        ok -> "Correct! Streak ${progress.streak}/${state.masteryTarget}"
                        else -> "Incorrect — streak reset to 0/${state.masteryTarget}"
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bannerBg,
                        border = BorderStroke(1.dp, bannerAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = bannerAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = statusLine,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = bannerAccent
                                )
                            }
                            Text(
                                text = card.explanation,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = colors.textPrimary.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (progress.favorite) colors.favorite else colors.cardSurface,
                border = BorderStroke(1.dp, if (progress.favorite) colors.favorite else colors.cardBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleFavorite() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (progress.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Favorite",
                        tint = if (progress.favorite) Color(0xFF1E293B) else colors.favorite,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (progress.favorite) "Favorited" else "Favorite",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (progress.favorite) Color(0xFF1E293B) else colors.textPrimary
                    )
                }
            }

            val isRetired = progress.mastered && !progress.favorite
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isRetired) colors.successContainer else colors.cardSurface,
                border = BorderStroke(1.dp, if (isRetired) colors.success else colors.cardBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleMemorized() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Memorized",
                        tint = if (isRetired) colors.success else colors.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Memorized",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isRetired) colors.success else colors.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (!state.hasSubmitted && isMulti) {
                Button(
                    onClick = onCheckAnswer,
                    enabled = state.selectedShuffledIndices.size == card.requiredSelections,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.onPrimaryAccent
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = "Check (${state.selectedShuffledIndices.size}/${card.requiredSelections})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            } else if (state.hasSubmitted) {
                Button(
                    onClick = onNextCard,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.onPrimaryAccent
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = "Next →",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else {
                TextButton(onClick = onNextCard) {
                    Text("Skip →", color = colors.textSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun TactileOptionTile(
    text: String,
    badgeLetter: String?,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    hasSubmitted: Boolean,
    centered: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current

    val borderColor = when {
        hasSubmitted && isCorrectOption -> colors.success
        hasSubmitted && isSelected && !isCorrectOption -> colors.error
        !hasSubmitted && isSelected -> colors.primaryAccent
        else -> colors.optionBorder
    }

    val containerBg = when {
        hasSubmitted && isCorrectOption -> colors.successContainer
        hasSubmitted && isSelected && !isCorrectOption -> colors.errorContainer
        !hasSubmitted && isSelected -> colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f)
        else -> colors.optionSurface
    }

    val badgeBg = when {
        hasSubmitted && isCorrectOption -> colors.success
        hasSubmitted && isSelected && !isCorrectOption -> colors.error
        !hasSubmitted && isSelected -> colors.primaryAccent
        else -> colors.progressTrack
    }

    val badgeTextColor = when {
        hasSubmitted && (isCorrectOption || isSelected) -> Color.White
        !hasSubmitted && isSelected -> colors.onPrimaryAccent
        else -> colors.textSecondary
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(borderColor.copy(alpha = if (colors.isDark) 0.45f else 0.7f))
            .padding(bottom = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(containerBg)
                .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                .clickable(enabled = !hasSubmitted, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = if (centered) 16.dp else 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start
        ) {
            if (badgeLetter != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasSubmitted && isCorrectOption) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else if (hasSubmitted && isSelected) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text(
                            text = badgeLetter,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Text(
                text = text,
                fontSize = if (centered) 16.sp else 15.sp,
                fontWeight = if (centered || isSelected) FontWeight.Bold else FontWeight.Medium,
                color = colors.textPrimary,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                modifier = if (centered) Modifier else Modifier.weight(1f)
            )

            if (hasSubmitted && isCorrectOption && !centered) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Correct",
                    tint = colors.success,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyDeckCard(
    mode: StudyMode,
    onPracticeAll: () -> Unit,
    onOpenBank: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (mode == StudyMode.FAVORITES) "★" else "🎉",
                fontSize = 36.sp
            )
            Text(
                text = when (mode) {
                    StudyMode.FAVORITES -> "No favorites pinned yet"
                    StudyMode.MISSED -> "No missed cards left!"
                    else -> "All caught up!"
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = when (mode) {
                    StudyMode.FAVORITES -> "Tap ★ Favorite on any card to keep it repeating indefinitely."
                    else -> "You've mastered all cards in this filter. Switch to All Cards or manage cards in the Bank tab."
                },
                fontSize = 13.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPracticeAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.onPrimaryAccent
                    )
                ) {
                    Text("Practice All")
                }
                OutlinedButton(onClick = onOpenBank) {
                    Text("Card Bank")
                }
            }
        }
    }
}

// ==================== CARD BANK SCREEN ====================

@Composable
private fun CardBankScreen(
    state: FlashcardUiState,
    viewModel: FlashcardViewModel
) {
    val colors = LocalAppColors.current
    val filtered = remember(
        state.allQuestions,
        state.progressMap,
        state.bankSearch,
        state.bankStatusFilter,
        state.bankCategoryFilter
    ) {
        val query = state.bankSearch.trim().lowercase()
        state.allQuestions.filter { q ->
            if (state.bankCategoryFilter != "All" && q.category != state.bankCategoryFilter) return@filter false
            val p = state.progressMap[q.id] ?: CardProgress()
            val statusOk = when (state.bankStatusFilter) {
                BankStatusFilter.ALL -> true
                BankStatusFilter.ACTIVE -> p.isActive()
                BankStatusFilter.MASTERED -> p.mastered && !p.favorite
                BankStatusFilter.FAVORITES -> p.favorite
            }
            if (!statusOk) return@filter false
            if (query.isNotEmpty()) {
                val hay = "${q.question} ${q.options.joinToString(" ")} ${q.explanation}".lowercase()
                if (query !in hay) return@filter false
            }
            true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = state.bankSearch,
            onValueChange = { viewModel.setBankSearch(it) },
            placeholder = { Text("Search ${state.totalCount} questions or answers...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BankStatusFilter.entries.forEach { f ->
                val sel = state.bankStatusFilter == f
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (sel) colors.primaryAccent else colors.cardSurface,
                    border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.cardBorder),
                    modifier = Modifier.clickable { viewModel.setBankStatusFilter(f) }
                ) {
                    Text(
                        text = f.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (sel) colors.onPrimaryAccent else colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Text(
            text = "Showing ${filtered.size} of ${state.totalCount} questions",
            fontSize = 12.sp,
            color = colors.textSecondary
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.id }) { q ->
                val p = state.progressMap[q.id] ?: CardProgress()
                val isRetired = p.mastered && !p.favorite
                val answerText = q.correctIndices.sorted().joinToString(" • ") { q.options[it] }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${q.category} · ${q.source} · ${p.streak}/${state.masteryTarget}",
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (p.favorite) colors.favoriteContainer else Color.Transparent,
                                    border = BorderStroke(1.dp, if (p.favorite) colors.favorite else colors.cardBorder),
                                    modifier = Modifier.clickable { viewModel.toggleFavorite(q.id) }
                                ) {
                                    Text(
                                        text = if (p.favorite) "★ Fav" else "☆ Fav",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (p.favorite) colors.favorite else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isRetired) colors.successContainer else Color.Transparent,
                                    border = BorderStroke(1.dp, if (isRetired) colors.success else colors.cardBorder),
                                    modifier = Modifier.clickable { viewModel.toggleMemorized(q.id) }
                                ) {
                                    Text(
                                        text = if (isRetired) "Restore" else "✓ Memorized",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRetired) colors.success else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = q.question,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Answer: $answerText",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.success
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsAndUpdateDialog(
    state: FlashcardUiState,
    onDismiss: () -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onResetProgress: () -> Unit
) {
    val colors = LocalAppColors.current
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings & GitHub Updates", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Installed version: v${BuildConfig.VERSION_NAME}",
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )

                if (state.availableUpdate != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.successContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "New version v${state.availableUpdate.versionName} available",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.success
                            )
                            Button(
                                onClick = onInstallUpdate,
                                enabled = !state.isDownloadingUpdate,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (state.isDownloadingUpdate) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(if (state.isDownloadingUpdate) "Downloading..." else "Download & Install APK")
                            }
                            TextButton(
                                onClick = onOpenInBrowser,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Or download in Browser", fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onCheckUpdate,
                        enabled = !state.isCheckingUpdate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isCheckingUpdate) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(if (state.isCheckingUpdate) "Checking GitHub..." else "Check for Updates on GitHub")
                    }
                }

                if (state.updateStatusMessage != null) {
                    Text(
                        text = state.updateStatusMessage,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }

                if (!confirmReset) {
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, colors.error)
                    ) {
                        Text("Reset All Progress", color = colors.error)
                    }
                } else {
                    Button(
                        onClick = onResetProgress,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Confirm Reset (Clears Streaks & Favorites)", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

private fun formatTime(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return "%02d:%02d".format(mins, secs)
}
