package com.rubenmaudo.lifeintheuk.data

import android.content.Context
import com.rubenmaudo.lifeintheuk.model.CardProgress
import com.rubenmaudo.lifeintheuk.model.Question
import com.rubenmaudo.lifeintheuk.model.QuestionType
import com.rubenmaudo.lifeintheuk.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class FlashcardRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("lituk_flashcards_prefs", Context.MODE_PRIVATE)

    fun loadQuestions(): List<Question> {
        val jsonStr = context.assets.open("questions.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonStr)
        val result = ArrayList<Question>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val optsArr = obj.getJSONArray("options")
            val options = List(optsArr.length()) { idx -> optsArr.getString(idx) }
            val corrArr = obj.getJSONArray("correctIndices")
            val correct = HashSet<Int>(corrArr.length())
            for (c in 0 until corrArr.length()) {
                correct.add(corrArr.getInt(c))
            }
            result.add(
                Question(
                    id = obj.getString("id"),
                    question = obj.getString("question"),
                    type = QuestionType.fromRaw(obj.getString("type")),
                    requiredSelections = obj.getInt("requiredSelections"),
                    options = options,
                    correctIndices = correct,
                    explanation = obj.getString("explanation"),
                    category = obj.getString("category"),
                    source = obj.getString("source")
                )
            )
        }
        return result
    }

    fun loadProgress(): Map<String, CardProgress> {
        val raw = prefs.getString("cards_json", null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val map = HashMap<String, CardProgress>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val o = root.getJSONObject(id)
                map[id] = CardProgress(
                    streak = o.optInt("s", 0),
                    mastered = o.optBoolean("m", false),
                    favorite = o.optBoolean("f", false),
                    attempts = o.optInt("a", 0),
                    correct = o.optInt("c", 0),
                    missedOnce = o.optBoolean("x", false),
                    lastSeen = o.optLong("t", 0L)
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveProgress(progressMap: Map<String, CardProgress>) {
        val root = JSONObject()
        progressMap.forEach { (id, p) ->
            val o = JSONObject()
            o.put("s", p.streak)
            o.put("m", p.mastered)
            o.put("f", p.favorite)
            o.put("a", p.attempts)
            o.put("c", p.correct)
            o.put("x", p.missedOnce)
            o.put("t", p.lastSeen)
            root.put(id, o)
        }
        prefs.edit().putString("cards_json", root.toString()).apply()
    }

    fun getMasteryTarget(): Int = prefs.getInt("mastery_target", 3).let { if (it == 2) 2 else 3 }

    fun setMasteryTarget(target: Int) {
        prefs.edit().putInt("mastery_target", if (target == 2) 2 else 3).apply()
    }

    fun getThemeMode(): ThemeMode = ThemeMode.fromRaw(prefs.getString("theme_mode", "system"))

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.raw).apply()
    }

    fun getDailyStreak(): Int {
        val lastDateStr = prefs.getString("last_study_date", null) ?: return 0
        val storedStreak = prefs.getInt("daily_streak", 0)
        return try {
            val last = LocalDate.parse(lastDateStr)
            val today = LocalDate.now()
            if (last == today || last == today.minusDays(1)) storedStreak else 0
        } catch (_: Exception) {
            0
        }
    }

    fun recordStudyActivityToday(): Int {
        val today = LocalDate.now()
        val lastDateStr = prefs.getString("last_study_date", null)
        val currentStreak = prefs.getInt("daily_streak", 0)
        val newStreak = try {
            if (lastDateStr == null) {
                1
            } else {
                val last = LocalDate.parse(lastDateStr)
                when {
                    last == today -> maxOf(1, currentStreak)
                    last == today.minusDays(1) -> currentStreak + 1
                    else -> 1
                }
            }
        } catch (_: Exception) {
            1
        }
        prefs.edit()
            .putString("last_study_date", today.toString())
            .putInt("daily_streak", newStreak)
            .apply()
        return newStreak
    }

    fun loadExamHistory(): List<com.rubenmaudo.lifeintheuk.model.ExamHistoryEntry> {
        val raw = prefs.getString("exam_history_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                com.rubenmaudo.lifeintheuk.model.ExamHistoryEntry(
                    score = o.getInt("score"),
                    total = o.getInt("total"),
                    passed = o.getBoolean("passed"),
                    elapsedSeconds = o.getInt("elapsed"),
                    timestampMillis = o.getLong("ts")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveExamHistory(history: List<com.rubenmaudo.lifeintheuk.model.ExamHistoryEntry>) {
        val arr = JSONArray()
        history.take(30).forEach { e ->
            val o = JSONObject()
            o.put("score", e.score)
            o.put("total", e.total)
            o.put("passed", e.passed)
            o.put("elapsed", e.elapsedSeconds)
            o.put("ts", e.timestampMillis)
            arr.put(o)
        }
        prefs.edit().putString("exam_history_json", arr.toString()).apply()
    }

    fun resetAllProgress() {
        prefs.edit()
            .remove("cards_json")
            .remove("daily_streak")
            .remove("last_study_date")
            .remove("exam_history_json")
            .apply()
    }
}
