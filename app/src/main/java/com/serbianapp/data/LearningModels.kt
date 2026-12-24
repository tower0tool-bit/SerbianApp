package com.serbianapp.data

/**
 * Базовые модели учебного контента SerbianApp.
 * Контент хранится отдельно от UI, чтобы позже подключить CSV/JSON и Room без переписывания экранов.
 */
data class DictionaryWord(
    val id: Long,
    val latin: String,
    val cyrillic: String,
    val russian: String,
    val topic: String? = null
)

data class Phrase(
    val id: Long,
    val latin: String,
    val cyrillic: String,
    val russian: String,
    val topic: String
)

data class Lesson(
    val id: String,
    val title: String,
    val description: String,
    val level: String,
    val exercises: List<Exercise>
)

sealed interface Exercise {
    val id: String
    val prompt: String

    data class ChooseAnswer(
        override val id: String,
        override val prompt: String,
        val options: List<String>,
        val correctAnswer: String
    ) : Exercise

    data class Translate(
        override val id: String,
        override val prompt: String,
        val expectedAnswers: List<String>
    ) : Exercise

    data class FillGap(
        override val id: String,
        override val prompt: String,
        val answer: String
    ) : Exercise

    data class BuildSentence(
        override val id: String,
        override val prompt: String,
        val words: List<String>,
        val expectedSentence: String
    ) : Exercise
}

data class LearningProgress(
    val learnedWordIds: Set<Long> = emptySet(),
    val completedLessonIds: Set<String> = emptySet(),
    val reviewWordIds: Set<Long> = emptySet(),
    val currentStreak: Int = 0,
    val totalStudyMinutes: Int = 0
)

interface LearningRepository {
    suspend fun searchWords(query: String): List<DictionaryWord>
    suspend fun getPhrases(topic: String? = null): List<Phrase>
    suspend fun getLessons(): List<Lesson>
    suspend fun getProgress(): LearningProgress
    suspend fun saveProgress(progress: LearningProgress)
}
