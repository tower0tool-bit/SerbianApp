package com.serbianapp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.time.LocalDate

data class LearningWord(
    val id: Int,
    val latin: String,
    val cyrillic: String,
    val russian: String
) {
    fun acceptedSerbian(): Set<String> = setOf(latin, cyrillic).map { it.trim() }.filter { it.isNotBlank() }.toSet()
}

object DictionaryRepository {
    @Volatile private var cache: List<LearningWord>? = null

    fun load(context: Context): List<LearningWord> {
        cache?.let { return it }
        val parsed = runCatching {
            context.assets.open("serbian_dictionary.csv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.drop(1).mapIndexedNotNull { index, line ->
                    val cols = parseCsvLine(line)
                    if (cols.size < 3) return@mapIndexedNotNull null
                    val cyr = cols[1].trim()
                    val latin = cols[0].trim().ifBlank { transliterate(cyr) }
                    val ru = cols[2].trim()
                    if (cyr.isBlank() || ru.isBlank()) null else LearningWord(index + 1, latin, cyr, ru)
                }.toList()
            }
        }.getOrDefault(emptyList())
        cache = parsed
        return parsed
    }

    private fun parseCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && quoted && i + 1 < line.length && line[i + 1] == '"' -> { cell.append('"'); i++ }
                c == '"' -> quoted = !quoted
                c == ',' && !quoted -> { out += cell.toString(); cell.clear() }
                else -> cell.append(c)
            }
            i++
        }
        out += cell.toString()
        return out
    }

    private fun transliterate(value: String): String {
        val map = mapOf(
            'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d", 'ђ' to "đ",
            'е' to "e", 'ж' to "ž", 'з' to "z", 'и' to "i", 'ј' to "j", 'к' to "k",
            'л' to "l", 'љ' to "lj", 'м' to "m", 'н' to "n", 'њ' to "nj", 'о' to "o",
            'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t", 'ћ' to "ć", 'у' to "u",
            'ф' to "f", 'х' to "h", 'ц' to "c", 'ч' to "č", 'џ' to "dž", 'ш' to "š"
        )
        return buildString {
            value.forEach { ch ->
                val lower = map[ch.lowercaseChar()]
                append(if (lower == null) ch else if (ch.isUpperCase()) lower.replaceFirstChar { it.uppercase() } else lower)
            }
        }
    }
}

data class TestQuestion(
    val prompt: String,
    val answer: String,
    val accepted: Set<String>,
    val options: List<String>,
    val writing: Boolean
)

object LearningTestFactory {
    fun create(
        words: List<LearningWord>,
        section: Int,
        level: Int,
        learningRussian: Boolean = false,
        preferCyrillic: Boolean = false
    ): List<TestQuestion> {
        if (words.size < 4) return emptyList()
        val start = ((section - 1).coerceAtLeast(0) * 100).coerceAtMost((words.size - 1).coerceAtLeast(0))
        val pool = words.drop(start).take(100).ifEmpty { words.take(100) }
        val selected = pool.shuffled().take(10)
        val result = selected.mapIndexed { index, word ->
            val writing = when (level) {
                0 -> false
                1 -> index % 4 == 3
                2 -> index % 2 == 1
                3 -> true
                else -> index % 3 != 0
            }
            if (writing && learningRussian) {
                TestQuestion(
                    prompt = "Напишите по-русски: ${word.latin} · ${word.cyrillic}",
                    answer = word.russian.substringBefore(';').trim(),
                    accepted = setOf(word.russian.substringBefore(';').trim()),
                    options = emptyList(),
                    writing = true
                )
            } else if (writing) {
                TestQuestion(
                    prompt = "Напишите на сербском: ${word.russian.substringBefore(';').trim()}",
                    answer = if (preferCyrillic) word.cyrillic else word.latin,
                    accepted = word.acceptedSerbian(),
                    options = emptyList(),
                    writing = true
                )
            } else if (learningRussian) {
                val correct = if (preferCyrillic) word.cyrillic else word.latin
                val distractors = pool.filter { it.id != word.id }
                    .map { if (preferCyrillic) it.cyrillic else it.latin }
                    .filter { it.isNotBlank() && !it.equals(correct, true) }.distinct().shuffled().take(3)
                TestQuestion(
                    prompt = word.russian.substringBefore(';').trim(),
                    answer = correct,
                    accepted = word.acceptedSerbian(),
                    options = (distractors + correct).distinct().shuffled().take(4),
                    writing = false
                )
            } else {
                val correct = word.russian.substringBefore(';').trim()
                val distractors = pool.filter { it.id != word.id }
                    .map { it.russian.substringBefore(';').trim() }
                    .filter { it.isNotBlank() && !it.equals(correct, true) }
                    .distinct().shuffled().take(3)
                TestQuestion(
                    prompt = if (preferCyrillic) word.cyrillic else word.latin,
                    answer = correct,
                    accepted = setOf(correct),
                    options = (distractors + correct).distinct().shuffled().take(4),
                    writing = false
                )
            }
        }.toMutableList()
        if (level >= 1 && result.size > 3) {
            result[3] = TestQuestion(
                prompt = "Напишите на сербском: Мой папа",
                answer = if (preferCyrillic) "Мој тата" else "Moj tata",
                accepted = setOf("Moj tata", "Мој тата"),
                options = emptyList(),
                writing = true
            )
        }

        // В каждом тесте есть отдельное задание на распознавание сербских букв.
        if (result.isNotEmpty()) {
            val letter = SerbianAlphabet.letters.random()
            val correct = if (preferCyrillic) letter.cyrillic else letter.latin
            val options = SerbianAlphabet.letters
                .filter { it != letter }
                .shuffled()
                .take(3)
                .map { if (preferCyrillic) it.cyrillic else it.latin } + correct
            result[0] = TestQuestion(
                prompt = "Выберите букву для звука «${letter.pronunciationRu}»",
                answer = correct,
                accepted = setOf(letter.latin, letter.cyrillic),
                options = options.shuffled(),
                writing = false
            )
        }
        return result
    }
}

object LearningProgressStore {
    private const val PREFS = "learning_progress"
    fun unlockedLevel(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("unlocked_level", 0)

    fun saveResult(context: Context, level: Int, score: Int, wrongQuestions: List<String>, reviewed: List<String> = emptyList()) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getInt("unlocked_level", 0)
        val passed = score >= 8
        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()
        val previousDay = prefs.getString("last_study_day", null)
        val streak = when (previousDay) {
            today -> prefs.getInt("streak_days", 0)
            yesterday -> prefs.getInt("streak_days", 0) + 1
            else -> 1
        }
        val allReviewed = (prefs.getStringSet("reviewed_words", emptySet()) ?: emptySet()).toMutableSet()
        allReviewed.addAll(reviewed)
        prefs.edit()
            .putInt("last_score", score)
            .putInt("last_level", level)
            .putInt("total_tests", prefs.getInt("total_tests", 0) + 1)
            .putInt("total_correct", prefs.getInt("total_correct", 0) + score)
            .putInt("total_wrong", prefs.getInt("total_wrong", 0) + (10 - score))
            .putInt("unlocked_level", if (passed) maxOf(current, (level + 1).coerceAtMost(4)) else current)
            .putStringSet("wrong_questions", wrongQuestions.toSet())
            .putStringSet("reviewed_words", allReviewed)
            .putString("last_study_day", today)
            .putInt("streak_days", streak)
            .apply()
    }

    fun wrongQuestions(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet("wrong_questions", emptySet()) ?: emptySet()

    fun reviewedWords(context: Context): List<String> =
        (context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet("reviewed_words", emptySet()) ?: emptySet()).toList()

    fun totalTests(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("total_tests", 0)
    fun totalCorrect(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("total_correct", 0)
    fun totalWrong(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("total_wrong", 0)
    fun streakDays(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("streak_days", 0)
    fun lastScore(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("last_score", 0)
}
