package com.rubenmaudo.lifeintheuk.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.rubenmaudo.lifeintheuk.model.ThemeMode
import com.rubenmaudo.lifeintheuk.ui.theme.LocalAppColors
import com.rubenmaudo.lifeintheuk.updater.GitHubUpdater
import com.rubenmaudo.lifeintheuk.util.HapticHelper
import kotlinx.coroutines.launch
import kotlin.math.abs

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
            onSetThemeMode = { viewModel.setThemeMode(it) },
            onSetMasteryTarget = { viewModel.setMasteryTarget(it) },
            onCheckUpdate = { viewModel.checkForUpdateManually() },
            onInstallUpdate = { viewModel.downloadAndInstallUpdate(activityContext) },
            onOpenInBrowser = {
                state.availableUpdate?.downloadUrl?.let { url ->
                    GitHubUpdater.openDownloadInBrowser(activityContext, url)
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
                        text = "${state.masteredCount}/${state.totalCount} mastered · ${state.favoriteCount} ★ · ${state.masteryTarget}x",
                        fontSize = 12.sp,
                        color = colors.textSecondary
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
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Compact 4-tab segmented pill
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
    var showChapterMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Gamified Progress Header (horizontal padding applied here, NOT on the card stage)
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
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

        // Single Compact Row: Study Mode Chips (including Mastered) + Chapter Filter Icon Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudyMode.entries.forEach { mode ->
                    val selected = state.studyMode == mode
                    val label = when (mode) {
                        StudyMode.FAVORITES -> "★ ${mode.label}"
                        StudyMode.MASTERED -> "✓ ${mode.label}"
                        else -> mode.label
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) colors.primaryAccent else colors.cardSurface,
                        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.cardBorder),
                        modifier = Modifier.clickable { viewModel.setStudyMode(mode) }
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) colors.onPrimaryAccent else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Compact Chapter Filter Button with DropdownMenu (zero extra row!)
            Box {
                val hasCategoryFilter = state.selectedCategory != "All"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasCategoryFilter) colors.chipBackground else colors.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (hasCategoryFilter) colors.primaryAccent else colors.cardBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showChapterMenu = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FilterList,
                            contentDescription = "Filter by chapter",
                            tint = if (hasCategoryFilter) colors.primaryAccent else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        if (hasCategoryFilter) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryAccent)
                            )
                        }
                    }
                }

                DropdownMenu(
                    expanded = showChapterMenu,
                    onDismissRequest = { showChapterMenu = false }
                ) {
                    CATEGORIES.forEach { cat ->
                        val isSel = state.selectedCategory == cat
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (cat == "All") "All Chapters" else cat,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) colors.primaryAccent else colors.textPrimary,
                                    fontSize = 13.sp
                                )
                            },
                            trailingIcon = if (isSel) {
                                {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                viewModel.setSelectedCategory(cat)
                                showChapterMenu = false
                            }
                        )
                    }
                }
            }
        }

        // Flashcard Stage — full width with NO horizontal clipping so shadow stays completely intact on slide!
        val card = state.currentCard
        if (card == null) {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                EmptyDeckCard(
                    mode = state.studyMode,
                    onPracticeAll = { viewModel.setStudyMode(StudyMode.ALL) },
                    onOpenBank = onOpenBank
                )
            }
        } else {
            val progress = state.progressMap[card.id] ?: CardProgress()
            FlashcardDeckStage(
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

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// ==================== MAGNETIC FLASHCARD DECK STAGE ====================

@Composable
private fun FlashcardDeckStage(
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
    val scope = rememberCoroutineScope()

    val isMulti = card.type == QuestionType.MULTIPLE
    val isBinary = card.type == QuestionType.TRUE_FALSE || card.type == QuestionType.YES_NO
    val isRetired = progress.mastered && !progress.favorite

    val offsetX = remember(card.id) { Animatable(0f) }
    val enterScale = remember(card.id) { Animatable(0.93f) }
    val enterOffsetY = remember(card.id) { Animatable(24f) }
    val enterAlpha = remember(card.id) { Animatable(0f) }
    var isExiting by remember(card.id) { mutableStateOf(false) }

    // Smooth magnetic entrance animation whenever a new card enters
    LaunchedEffect(card.id) {
        launch {
            enterScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            enterOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            enterAlpha.animateTo(1f, animationSpec = tween(180))
        }
    }

    fun triggerSlideOutAndNext() {
        if (isExiting) return
        isExiting = true
        HapticHelper.swipe(context)
        scope.launch {
            offsetX.animateTo(
                targetValue = -1250f,
                animationSpec = tween(durationMillis = 230, easing = FastOutLinearInEasing)
            )
            onNextCard()
        }
    }

    val typeLabel = when (card.type) {
        QuestionType.SINGLE -> "Single Choice"
        QuestionType.MULTIPLE -> "Select ${card.requiredSelections}"
        QuestionType.TRUE_FALSE -> "True / False"
        QuestionType.YES_NO -> "Yes / No"
    }

    // How far the active card has been dragged left (0f..1f) — drives the peeking next card rising up!
    val dragProgress = (abs(offsetX.value.coerceAtMost(0f)) / 360f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card Stack Container — generous inner bleed room so elevation shadow is NEVER clipped during drag or tilt
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { clip = false }
        ) {
            // Subtle next-card peek underneath (rises magnetically as the top card slides away)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colors.cardSurface.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.65f)),
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .graphicsLayer {
                        clip = false
                        val s = 0.94f + (0.06f * dragProgress)
                        scaleX = s
                        scaleY = s
                        translationY = 22f * (1f - dragProgress)
                        alpha = 0.45f + (0.55f * dragProgress)
                    }
            ) {}

            // Active Interactive Card — padding is INSIDE the graphicsLayer so shadow bleed is never clipped!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        clip = false
                        translationX = offsetX.value
                        translationY = enterOffsetY.value
                        scaleX = enterScale.value
                        scaleY = enterScale.value
                        rotationZ = (offsetX.value / 48f).coerceIn(-12f, 4f)
                        // Keep alpha = 1f during interactive drag so Android doesn't allocate a clipped offscreen layer;
                        // only fade once the card is flying past 420px off-screen.
                        val exitFade = if (abs(offsetX.value) <= 420f) {
                            1f
                        } else {
                            (1f - ((abs(offsetX.value) - 420f) / 800f)).coerceIn(0f, 1f)
                        }
                        alpha = (enterAlpha.value * exitFade).coerceIn(0f, 1f)
                    }
                    .pointerInput(card.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (isExiting) return@detectHorizontalDragGestures
                                if (offsetX.value < -150f) {
                                    triggerSlideOutAndNext()
                                } else {
                                    // Magnetic spring snap-back to center
                                    scope.launch {
                                        offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                if (isExiting) return@detectHorizontalDragGestures
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                if (isExiting) return@detectHorizontalDragGestures
                                scope.launch {
                                    val current = offsetX.value
                                    // Magnetic rubber-band resistance if pulled right, smooth slide left
                                    val delta = if (current + dragAmount > 0f) dragAmount * 0.22f else dragAmount
                                    offsetX.snapTo((current + delta).coerceIn(-900f, 55f))
                                }
                            }
                        )
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shadowElevation = if (colors.isDark) 6.dp else 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Card Header: Category pill (left) + Streak Dots + Favorite & Memorized ICONS (right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = "${card.category} · $typeLabel",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primaryAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Streak Dots
                                for (i in 0 until state.masteryTarget) {
                                    val filled = i < progress.streak
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(if (filled) colors.success else colors.progressTrack),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (filled) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Top-card Favorite Icon
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (progress.favorite) colors.favoriteContainer else Color.Transparent)
                                        .clickable {
                                            HapticHelper.tap(context)
                                            onToggleFavorite()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (progress.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "Favorite",
                                        tint = if (progress.favorite) colors.favorite else colors.textSecondary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                // Top-card Memorized Icon
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isRetired) colors.successContainer else Color.Transparent)
                                        .clickable {
                                            HapticHelper.tap(context)
                                            onToggleMemorized()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isRetired) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                        contentDescription = "Mark as Memorized",
                                        tint = if (isRetired) colors.success else colors.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Question text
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
                                        text = "· ★ Pinned",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.favorite
                                    )
                                }
                            }
                        }

                        // Options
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

                        // Feedback Explanation Banner
                        if (state.hasSubmitted) {
                            val ok = state.lastAnswerCorrect == true
                            val bannerBg = if (ok) colors.successContainer else colors.errorContainer
                            val bannerAccent = if (ok) colors.success else colors.error
                            val statusLine = when {
                                ok && progress.favorite -> "Correct! ★ Pinned — repeats indefinitely."
                                ok && progress.mastered -> "Mastered (${state.masteryTarget}/${state.masteryTarget})! Retired."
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
            }
        }

        // Clean Bottom Action Area (no Skip button — swipe left skips; Next triggers the same slide transition!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!state.hasSubmitted && isMulti) {
                Button(
                    onClick = onCheckAnswer,
                    enabled = state.selectedShuffledIndices.size == card.requiredSelections,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.onPrimaryAccent
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Check Answer (${state.selectedShuffledIndices.size}/${card.requiredSelections})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else if (state.hasSubmitted) {
                Button(
                    onClick = { triggerSlideOutAndNext() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = colors.onPrimaryAccent
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Next Card →",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            } else {
                Text(
                    text = "← Swipe card left to skip",
                    fontSize = 12.sp,
                    color = colors.textSecondary.copy(alpha = 0.75f)
                )
            }
        }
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

// ==================== SHARED OPTION & EMPTY COMPONENTS ====================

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
                text = when (mode) {
                    StudyMode.FAVORITES -> "★"
                    StudyMode.MASTERED -> "✓"
                    else -> "🎉"
                },
                fontSize = 36.sp
            )
            Text(
                text = when (mode) {
                    StudyMode.FAVORITES -> "No favorites pinned yet"
                    StudyMode.MASTERED -> "No mastered cards yet"
                    StudyMode.MISSED -> "No missed cards left!"
                    else -> "All caught up!"
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = when (mode) {
                    StudyMode.FAVORITES -> "Tap the ☆ star icon on any card to keep it repeating indefinitely."
                    StudyMode.MASTERED -> "Answer cards correctly ${2}–${3} times in a row (or tap ✓) to build your mastered deck."
                    else -> "You've mastered all cards in this filter. Switch filters or open the Bank tab."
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

// ==================== SETTINGS & UPDATES DIALOG ====================

@Composable
private fun SettingsAndUpdateDialog(
    state: FlashcardUiState,
    onDismiss: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetMasteryTarget: (Int) -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onResetProgress: () -> Unit
) {
    val colors = LocalAppColors.current
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 3-position Theme Selector: Light / Dark / System
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Appearance",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary
                    )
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
                            listOf(
                                ThemeMode.LIGHT to "Light",
                                ThemeMode.DARK to "Dark",
                                ThemeMode.SYSTEM to "System"
                            ).forEach { (mode, label) ->
                                val selected = state.themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) colors.primaryAccent else Color.Transparent)
                                        .clickable { onSetThemeMode(mode) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) colors.onPrimaryAccent else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // 2x / 3x Mastery Streak Target
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Retire card after consecutive correct answers",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary
                    )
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
                            listOf(2 to "2x correct", 3 to "3x correct").forEach { (target, label) ->
                                val selected = state.masteryTarget == target
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) colors.primaryAccent else Color.Transparent)
                                        .clickable { onSetMasteryTarget(target) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) colors.onPrimaryAccent else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Updates section
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "App Version: v${BuildConfig.VERSION_NAME}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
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
                }

                // Reset Progress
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
