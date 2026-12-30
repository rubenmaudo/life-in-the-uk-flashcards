package com.rubenmaudo.lifeintheuk.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rubenmaudo.lifeintheuk.data.FlashcardRepository
import com.rubenmaudo.lifeintheuk.model.BankStatusFilter
import com.rubenmaudo.lifeintheuk.model.CardProgress
import com.rubenmaudo.lifeintheuk.model.ChapterStat
import com.rubenmaudo.lifeintheuk.model.ExamHistoryEntry
import com.rubenmaudo.lifeintheuk.model.MockExamState
import com.rubenmaudo.lifeintheuk.model.Question
import com.rubenmaudo.lifeintheuk.model.QuestionType
import com.rubenmaudo.lifeintheuk.model.ReleaseUpdate
import com.rubenmaudo.lifeintheuk.model.ShuffledOption
import com.rubenmaudo.lifeintheuk.model.StudyMode
import com.rubenmaudo.lifeintheuk.model.ThemeMode
import com.rubenmaudo.lifeintheuk.updater.GitHubUpdater
import com.rubenmaudo.lifeintheuk.util.HapticHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class FlashcardUiState(
    val allQuestions: List<Question> = emptyList(),
    val progressMap: Map<String, CardProgress> = emptyMap(),
    val masteryTarget: Int = 3,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dailyStreak: Int = 0,
    val studyMode: StudyMode = StudyMode.ACTIVE,
    val selectedCategory: String = "All",
    val currentCard: Question? = null,
    val shuffledOptions: List<ShuffledOption> = emptyList(),
    val selectedShuffledIndices: Set<Int> = emptySet(),
    val hasSubmitted: Boolean = false,
    val lastAnswerCorrect: Boolean? = null,
    val sessionAnswered: Int = 0,
    val sessionCorrect: Int = 0,
    val queueCount: Int = 0,
    val bankSearch: String = "",
    val bankStatusFilter: BankStatusFilter = BankStatusFilter.ALL,
    val bankCategoryFilter: String = "All",
    val availableUpdate: ReleaseUpdate? = null,
    val updateStatusMessage: String? = null,
    val isCheckingUpdate: Boolean = false,
    val isDownloadingUpdate: Boolean = false,
    val mockExam: MockExamState = MockExamState(),
    val examHistory: List<ExamHistoryEntry> = emptyList()
) {
    val totalCount: Int get() = allQuestions.size
    val masteredCount: Int
        get() = allQuestions.count { q ->
            val p = progressMap[q.id] ?: CardProgress()
            p.mastered && !p.favorite
        }
    val activeCount: Int
        get() = allQuestions.count { q ->
            (progressMap[q.id] ?: CardProgress()).isActive()
        }
    val favoriteCount: Int
        get() = allQuestions.count { q ->
            (progressMap[q.id] ?: CardProgress()).favorite
        }
    val masteredPercent: Int
        get() = if (totalCount == 0) 0 else ((masteredCount * 100f) / totalCount).toInt()

    val chapterStats: List<ChapterStat>
        get() {
            val orderedChapters = listOf(
                "Values & Principles",
                "What is the UK?",
                "UK History",
                "Modern Society",
                "Government & Law"
            )
            return orderedChapters.map { cat ->
                val qs = allQuestions.filter { it.category == cat }
                val mastered = qs.count { q ->
                    val p = progressMap[q.id] ?: CardProgress()
                    p.mastered && !p.favorite
                }
                val attempts = qs.sumOf { (progressMap[it.id] ?: CardProgress()).attempts }
                val correct = qs.sumOf { (progressMap[it.id] ?: CardProgress()).correct }
                ChapterStat(cat, qs.size, mastered, attempts, correct)
            }
        }
}

class FlashcardViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FlashcardRepository(application)
    private val recentIds = ArrayDeque<String>()
    private var examTimerJob: Job? = null

    private val _uiState = MutableStateFlow(FlashcardUiState())
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    init {
        val questions = repo.loadQuestions()
        val progress = repo.loadProgress()
        val target = repo.getMasteryTarget()
        val theme = repo.getThemeMode()
        val streak = repo.getDailyStreak()
        val history = repo.loadExamHistory()

        _uiState.value = FlashcardUiState(
            allQuestions = questions,
            progressMap = progress,
            masteryTarget = target,
            themeMode = theme,
            dailyStreak = streak,
            examHistory = history
        )
        pickNextCard()
        checkForUpdateSilently()
    }

    fun getProgress(id: String): CardProgress = _uiState.value.progressMap[id] ?: CardProgress()

    fun setThemeMode(mode: ThemeMode) {
        repo.setThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun cycleDarkLight(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun setMasteryTarget(target: Int) {
        val clean = if (target == 2) 2 else 3
        repo.setMasteryTarget(clean)
        val updated = _uiState.value.progressMap.toMutableMap()
        if (clean == 2) {
            _uiState.value.allQuestions.forEach { q ->
                val p = updated[q.id] ?: CardProgress()
                if (!p.favorite && p.streak >= 2 && !p.mastered) {
                    updated[q.id] = p.copy(mastered = true)
                }
            }
            repo.saveProgress(updated)
        }
        _uiState.update { it.copy(masteryTarget = clean, progressMap = updated) }
    }

    fun setStudyMode(mode: StudyMode) {
        _uiState.update { it.copy(studyMode = mode) }
        pickNextCard()
    }

    fun setSelectedCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        pickNextCard()
    }

    fun setBankSearch(query: String) {
        _uiState.update { it.copy(bankSearch = query) }
    }

    fun setBankStatusFilter(filter: BankStatusFilter) {
        _uiState.update { it.copy(bankStatusFilter = filter) }
    }

    fun setBankCategoryFilter(category: String) {
        _uiState.update { it.copy(bankCategoryFilter = category) }
    }

    private fun filteredQueue(state: FlashcardUiState = _uiState.value): List<Question> {
        return state.allQuestions.filter { q ->
            if (state.selectedCategory != "All" && q.category != state.selectedCategory) return@filter false
            val p = state.progressMap[q.id] ?: CardProgress()
            when (state.studyMode) {
                StudyMode.ACTIVE -> p.isActive()
                StudyMode.MASTERED -> p.mastered && !p.favorite
                StudyMode.FAVORITES -> p.favorite
                StudyMode.MISSED -> p.missedOnce && p.isActive()
                StudyMode.ALL -> true
            }
        }
    }

    fun pickNextCard() {
        val state = _uiState.value
        val queue = filteredQueue(state)
        if (queue.isEmpty()) {
            _uiState.update {
                it.copy(
                    currentCard = null,
                    shuffledOptions = emptyList(),
                    selectedShuffledIndices = emptySet(),
                    hasSubmitted = false,
                    lastAnswerCorrect = null,
                    queueCount = 0
                )
            }
            return
        }

        val maxRecent = minOf(8, queue.size / 2)
        val recentSlice = recentIds.takeLast(maxRecent).toSet()
        val candidates = queue.filterNot { it.id in recentSlice }.ifEmpty { queue }

        val picked = candidates.maxBy { q ->
            val p = state.progressMap[q.id] ?: CardProgress()
            var weight = 10.0
            if (p.missedOnce && p.streak == 0) weight += 12.0
            if (p.attempts == 0) weight += 6.0
            if (p.favorite) weight += 4.0
            if (p.streak > 0) weight += 3.0
            weight * (0.5 + Random.nextDouble())
        }

        recentIds.addLast(picked.id)
        while (recentIds.size > 30) recentIds.removeFirst()

        val indexed = picked.options.mapIndexed { idx, text -> ShuffledOption(text, idx) }
        val options = if (picked.type == QuestionType.TRUE_FALSE || picked.type == QuestionType.YES_NO) {
            indexed
        } else {
            indexed.shuffled()
        }

        _uiState.update {
            it.copy(
                currentCard = picked,
                shuffledOptions = options,
                selectedShuffledIndices = emptySet(),
                hasSubmitted = false,
                lastAnswerCorrect = null,
                queueCount = queue.size
            )
        }
    }

    fun onOptionTapped(shuffledIndex: Int) {
        val state = _uiState.value
        val card = state.currentCard ?: return
        if (state.hasSubmitted) return

        if (card.type == QuestionType.MULTIPLE) {
            val nextSet = state.selectedShuffledIndices.toMutableSet()
            if (shuffledIndex in nextSet) {
                nextSet.remove(shuffledIndex)
            } else if (nextSet.size < card.requiredSelections) {
                nextSet.add(shuffledIndex)
            }
            HapticHelper.tap(getApplication())
            _uiState.update { it.copy(selectedShuffledIndices = nextSet) }
        } else {
            _uiState.update { it.copy(selectedShuffledIndices = setOf(shuffledIndex)) }
            submitAnswer()
        }
    }

    fun submitAnswer() {
        val state = _uiState.value
        val card = state.currentCard ?: return
        if (state.hasSubmitted) return
        if (state.selectedShuffledIndices.size != card.requiredSelections) return

        val chosenOriginals = state.selectedShuffledIndices
            .map { state.shuffledOptions[it].originalIndex }
            .toSet()
        val isCorrect = chosenOriginals == card.correctIndices

        if (isCorrect) {
            HapticHelper.success(getApplication())
        } else {
            HapticHelper.error(getApplication())
        }

        val old = state.progressMap[card.id] ?: CardProgress()
        val updatedCardProgress = if (isCorrect) {
            val newStreak = old.streak + 1
            val shouldRetire = newStreak >= state.masteryTarget && !old.favorite
            old.copy(
                streak = newStreak,
                mastered = shouldRetire || old.mastered,
                attempts = old.attempts + 1,
                correct = old.correct + 1,
                lastSeen = System.currentTimeMillis()
            )
        } else {
            old.copy(
                streak = 0,
                mastered = false,
                missedOnce = true,
                attempts = old.attempts + 1,
                lastSeen = System.currentTimeMillis()
            )
        }

        val updatedMap = state.progressMap.toMutableMap().apply {
            put(card.id, updatedCardProgress)
        }
        repo.saveProgress(updatedMap)
        val newDailyStreak = repo.recordStudyActivityToday()

        _uiState.update {
            it.copy(
                progressMap = updatedMap,
                hasSubmitted = true,
                lastAnswerCorrect = isCorrect,
                sessionAnswered = it.sessionAnswered + 1,
                sessionCorrect = it.sessionCorrect + if (isCorrect) 1 else 0,
                dailyStreak = newDailyStreak
            )
        }
    }

    fun toggleFavorite(id: String) {
        val state = _uiState.value
        val old = state.progressMap[id] ?: CardProgress()
        val nowFav = !old.favorite
        val updated = if (nowFav) {
            old.copy(favorite = true, mastered = false)
        } else {
            old.copy(favorite = false, mastered = old.streak >= state.masteryTarget)
        }
        val map = state.progressMap.toMutableMap().apply { put(id, updated) }
        repo.saveProgress(map)
        _uiState.update { it.copy(progressMap = map) }
    }

    fun toggleMemorized(id: String, advanceIfCurrent: Boolean = false) {
        val state = _uiState.value
        val old = state.progressMap[id] ?: CardProgress()
        val currentlyRetired = old.mastered && !old.favorite
        val updated = if (currentlyRetired) {
            old.copy(mastered = false, streak = 0)
        } else {
            old.copy(mastered = true, favorite = false, streak = maxOf(old.streak, state.masteryTarget))
        }
        val map = state.progressMap.toMutableMap().apply { put(id, updated) }
        repo.saveProgress(map)
        _uiState.update { it.copy(progressMap = map) }

        if (advanceIfCurrent && !currentlyRetired && state.currentCard?.id == id && state.studyMode != StudyMode.ALL) {
            pickNextCard()
        }
    }

    fun resetAllProgress() {
        repo.resetAllProgress()
        recentIds.clear()
        _uiState.update {
            it.copy(
                progressMap = emptyMap(),
                dailyStreak = 0,
                sessionAnswered = 0,
                sessionCorrect = 0,
                examHistory = emptyList()
            )
        }
        pickNextCard()
    }

    private fun checkForUpdateSilently() {
        viewModelScope.launch {
            val update = GitHubUpdater.checkForUpdate()
            if (update != null) {
                _uiState.update { it.copy(availableUpdate = update) }
            }
        }
    }

    fun checkForUpdateManually() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUpdate = true, updateStatusMessage = null) }
            val update = GitHubUpdater.checkForUpdate()
            _uiState.update {
                it.copy(
                    isCheckingUpdate = false,
                    availableUpdate = update,
                    updateStatusMessage = if (update != null) {
                        "Version ${update.versionName} is ready to install!"
                    } else {
                        "You are on the latest version."
                    }
                )
            }
        }
    }

    fun downloadAndInstallUpdate(activityContext: android.content.Context) {
        val update = _uiState.value.availableUpdate ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingUpdate = true, updateStatusMessage = "Downloading APK (0%)...") }
            val msg = GitHubUpdater.downloadAndInstallApk(
                context = activityContext,
                downloadUrl = update.downloadUrl,
                onProgress = { pct ->
                    if (pct != null) {
                        _uiState.update { it.copy(updateStatusMessage = "Downloading APK ($pct%)...") }
                    }
                }
            )
            _uiState.update {
                it.copy(
                    isDownloadingUpdate = false,
                    updateStatusMessage = msg
                )
            }
        }
    }

    // ==================== MOCK EXAM MODE (24 random questions, 45 min) ====================

    fun startMockExam() {
        examTimerJob?.cancel()
        val pool = _uiState.value.allQuestions
        if (pool.isEmpty()) return

        val count = minOf(MockExamState.EXAM_QUESTION_COUNT, pool.size)
        val picked = pool.shuffled().take(count)
        val optionsMap = picked.associate { q ->
            val indexed = q.options.mapIndexed { idx, text -> ShuffledOption(text, idx) }
            val opts = if (q.type == QuestionType.TRUE_FALSE || q.type == QuestionType.YES_NO) {
                indexed
            } else {
                indexed.shuffled()
            }
            q.id to opts
        }

        _uiState.update {
            it.copy(
                mockExam = MockExamState(
                    isRunning = true,
                    isFinished = false,
                    questions = picked,
                    shuffledOptionsMap = optionsMap,
                    selectedAnswers = emptyMap(),
                    currentIndex = 0,
                    remainingSeconds = MockExamState.EXAM_DURATION_SECONDS,
                    elapsedSeconds = 0
                )
            )
        }

        examTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value.mockExam
                if (!current.isRunning || current.isFinished) break
                val nextRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
                val nextElapsed = current.elapsedSeconds + 1
                _uiState.update {
                    it.copy(
                        mockExam = it.mockExam.copy(
                            remainingSeconds = nextRemaining,
                            elapsedSeconds = nextElapsed
                        )
                    )
                }
                if (nextRemaining == 0) {
                    finishMockExam()
                    break
                }
            }
        }
    }

    fun onExamOptionTapped(shuffledIndex: Int) {
        val exam = _uiState.value.mockExam
        if (!exam.isRunning || exam.isFinished) return
        val q = exam.questions.getOrNull(exam.currentIndex) ?: return

        val currentSel = exam.selectedAnswers[q.id] ?: emptySet()
        val nextSel = if (q.type == QuestionType.MULTIPLE) {
            val m = currentSel.toMutableSet()
            if (shuffledIndex in m) {
                m.remove(shuffledIndex)
            } else if (m.size < q.requiredSelections) {
                m.add(shuffledIndex)
            }
            m
        } else {
            setOf(shuffledIndex)
        }

        val updatedAnswers = exam.selectedAnswers.toMutableMap().apply { put(q.id, nextSel) }
        _uiState.update { it.copy(mockExam = it.mockExam.copy(selectedAnswers = updatedAnswers)) }
    }

    fun examGoTo(index: Int) {
        val exam = _uiState.value.mockExam
        if (index in exam.questions.indices) {
            _uiState.update { it.copy(mockExam = it.mockExam.copy(currentIndex = index)) }
        }
    }

    fun examNext() {
        val exam = _uiState.value.mockExam
        if (exam.currentIndex < exam.questions.lastIndex) {
            examGoTo(exam.currentIndex + 1)
        }
    }

    fun examPrev() {
        val exam = _uiState.value.mockExam
        if (exam.currentIndex > 0) {
            examGoTo(exam.currentIndex - 1)
        }
    }

    fun finishMockExam() {
        examTimerJob?.cancel()
        val state = _uiState.value
        val exam = state.mockExam
        if (!exam.isRunning || exam.isFinished) return

        // Mark missed exam questions as missedOnce so they surface in Study mode
        val updatedMap = state.progressMap.toMutableMap()
        exam.questions.forEach { q ->
            if (!exam.isQuestionCorrect(q)) {
                val old = updatedMap[q.id] ?: CardProgress()
                updatedMap[q.id] = old.copy(missedOnce = true)
            }
        }
        repo.saveProgress(updatedMap)
        val newDailyStreak = repo.recordStudyActivityToday()

        val entry = ExamHistoryEntry(
            score = exam.score,
            total = exam.questions.size,
            passed = exam.passed,
            elapsedSeconds = exam.elapsedSeconds,
            timestampMillis = System.currentTimeMillis()
        )
        val newHistory = listOf(entry) + state.examHistory
        repo.saveExamHistory(newHistory)
        if (exam.passed) HapticHelper.success(getApplication()) else HapticHelper.error(getApplication())

        _uiState.update {
            it.copy(
                progressMap = updatedMap,
                dailyStreak = newDailyStreak,
                examHistory = newHistory,
                mockExam = it.mockExam.copy(isRunning = false, isFinished = true)
            )
        }
    }

    fun resetMockExam() {
        examTimerJob?.cancel()
        _uiState.update { it.copy(mockExam = MockExamState()) }
    }

    override fun onCleared() {
        super.onCleared()
        examTimerJob?.cancel()
    }
}
