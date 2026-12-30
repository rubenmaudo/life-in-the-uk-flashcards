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
