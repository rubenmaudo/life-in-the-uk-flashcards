package com.rubenmaudo.lifeintheuk.model

enum class QuestionType(val raw: String) {
    SINGLE("single"),
    MULTIPLE("multiple"),
    TRUE_FALSE("true_false"),
    YES_NO("yes_no");

    companion object {
        fun fromRaw(value: String): QuestionType =
            entries.firstOrNull { it.raw == value } ?: SINGLE
    }
}

data class Question(
    val id: String,
    val question: String,
    val type: QuestionType,
    val requiredSelections: Int,
    val options: List<String>,
    val correctIndices: Set<Int>,
    val explanation: String,
    val category: String,
    val source: String
)

data class CardProgress(
    val streak: Int = 0,
    val mastered: Boolean = false,
    val favorite: Boolean = false,
    val attempts: Int = 0,
    val correct: Int = 0,
    val missedOnce: Boolean = false,
    val lastSeen: Long = 0L
) {
    fun isActive(): Boolean = favorite || !mastered
}

data class ShuffledOption(
    val text: String,
    val originalIndex: Int
)

enum class StudyMode(val label: String) {
    ACTIVE("Active Deck"),
    MASTERED("Mastered"),
    FAVORITES("Favorites"),
    MISSED("Missed"),
    ALL("All Cards")
}

enum class ThemeMode(val raw: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromRaw(value: String?): ThemeMode =
            entries.firstOrNull { it.raw == value } ?: SYSTEM
    }
}

enum class BankStatusFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    MASTERED("Mastered"),
    FAVORITES("Favorites")
}

data class ReleaseUpdate(
    val tagName: String,
    val versionName: String,
    val downloadUrl: String,
    val releaseNotes: String
)

enum class AppTab(val label: String) {
    STUDY("Study"),
    EXAM("Exam"),
    GUIDE("Guide"),
    BANK("Bank")
}

data class ExamHistoryEntry(
    val score: Int,
    val total: Int,
    val passed: Boolean,
    val elapsedSeconds: Int,
    val timestampMillis: Long
)

data class ChapterStat(
    val category: String,
    val total: Int,
    val mastered: Int,
    val attempts: Int,
    val correct: Int
) {
    val masteredPercent: Int get() = if (total == 0) 0 else ((mastered * 100f) / total).toInt()
    val accuracyPercent: Int? get() = if (attempts == 0) null else ((correct * 100f) / attempts).toInt()
}

data class MockExamState(
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val questions: List<Question> = emptyList(),
    val shuffledOptionsMap: Map<String, List<ShuffledOption>> = emptyMap(),
    val selectedAnswers: Map<String, Set<Int>> = emptyMap(), // questionId -> set of shuffled indices
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 45 * 60,
    val elapsedSeconds: Int = 0
) {
    companion object {
        const val EXAM_QUESTION_COUNT = 24
        const val EXAM_PASS_MARK = 18
        const val EXAM_DURATION_SECONDS = 45 * 60
    }

    fun isQuestionCorrect(q: Question): Boolean {
        val chosenShuffled = selectedAnswers[q.id] ?: return false
        val opts = shuffledOptionsMap[q.id] ?: return false
        if (chosenShuffled.size != q.requiredSelections) return false
        val chosenOriginal = chosenShuffled.mapNotNull { opts.getOrNull(it)?.originalIndex }.toSet()
        return chosenOriginal == q.correctIndices
    }

    val score: Int get() = questions.count { isQuestionCorrect(it) }
    val passed: Boolean get() = score >= EXAM_PASS_MARK
    val answeredCount: Int
        get() = questions.count { q ->
            (selectedAnswers[q.id]?.size ?: 0) == q.requiredSelections
        }
}

