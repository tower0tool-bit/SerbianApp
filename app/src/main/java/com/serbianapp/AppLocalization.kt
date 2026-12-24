package com.serbianapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

enum class UiLanguage(val nativeName: String, val flag: String) {
    RUSSIAN("Русский", "🇷🇺"),
    SERBIAN("Српски", "🇷🇸"),
    ENGLISH("English", "🇬🇧"),
    GERMAN("Deutsch", "🇩🇪"),
    CHINESE("中文", "🇨🇳"),
    FRENCH("Français", "🇫🇷")
}

val LocalUiLanguage = staticCompositionLocalOf { UiLanguage.RUSSIAN }

private val translations = mapOf(
    "home" to listOf("Главная", "Почетна", "Home", "Startseite", "首页", "Accueil"),
    "dictionary" to listOf("Словарь", "Речник", "Dictionary", "Wörterbuch", "词典", "Dictionnaire"),
    "phrasebook" to listOf("Разговорник", "Разговорник", "Phrasebook", "Sprachführer", "短语手册", "Guide de conversation"),
    "profile" to listOf("Профиль", "Профил", "Profile", "Profil", "个人资料", "Profil"),
    "learn_serbian" to listOf("Учите сербский каждый день", "Учите српски сваког дана", "Learn Serbian every day", "Lerne jeden Tag Serbisch", "每天学习塞尔维亚语", "Apprenez le serbe chaque jour"),
    "continue" to listOf("Продолжить обучение", "Настави учење", "Continue learning", "Weiterlernen", "继续学习", "Continuer l’apprentissage"),
    "start" to listOf("Начать", "Почни", "Start", "Starten", "开始", "Commencer"),
    "lessons" to listOf("Уроки", "Лекције", "Lessons", "Lektionen", "课程", "Leçons"),
    "review" to listOf("Повторение", "Понављање", "Review", "Wiederholen", "复习", "Révision"),
    "alphabet" to listOf("Алфавит", "Азбука", "Alphabet", "Alphabet", "字母表", "Alphabet"),
    "search" to listOf("Поиск слова или перевода", "Претрага речи или превода", "Search words or translations", "Wörter oder Übersetzungen suchen", "搜索单词或翻译", "Rechercher un mot ou une traduction"),
    "learn_serbian_mode" to listOf("🇷🇸 Учу сербский", "🇷🇸 Учим српски", "🇷🇸 Learn Serbian", "🇷🇸 Serbisch lernen", "🇷🇸 学塞尔维亚语", "🇷🇸 Apprendre le serbe"),
    "learn_russian_mode" to listOf("🇷🇺 Учу русский", "🇷🇺 Учим руски", "🇷🇺 Learn Russian", "🇷🇺 Russisch lernen", "🇷🇺 学俄语", "🇷🇺 Apprendre le russe"),
    "serbian_to_russian" to listOf("Сербский → русский", "Српски → руски", "Serbian → Russian", "Serbisch → Russisch", "塞尔维亚语 → 俄语", "Serbe → russe"),
    "russian_to_serbian" to listOf("Русский → сербский", "Руски → српски", "Russian → Serbian", "Russisch → Serbisch", "俄语 → 塞尔维亚语", "Russe → serbe"),
    "language" to listOf("Язык приложения", "Језик апликације", "App language", "App-Sprache", "应用语言", "Langue de l’application"),
    "progress" to listOf("Твой прогресс обучения", "Твој напредак у учењу", "Your learning progress", "Dein Lernfortschritt", "你的学习进度", "Votre progression"),
    "words" to listOf("слов", "речи", "words", "Wörter", "个词", "mots"),
    "phrases" to listOf("фраз", "фраза", "phrases", "Redewendungen", "个短语", "phrases"),
    "no_results" to listOf("Ничего не найдено", "Ништа није пронађено", "No results found", "Keine Ergebnisse gefunden", "未找到结果", "Aucun résultat")
)

@Composable
fun tr(key: String): String {
    val index = LocalUiLanguage.current.ordinal
    return translations[key]?.getOrNull(index) ?: translations[key]?.firstOrNull() ?: key
}
