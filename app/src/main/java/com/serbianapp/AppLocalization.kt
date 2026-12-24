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
    "home_subtitle" to listOf("Короткие уроки и практика слов", "Кратке лекције и вежбање речи", "Short lessons and word practice", "Kurze Lektionen und Wortübungen", "短课与单词练习", "Courtes leçons et pratique des mots"),
    "alphabet_subtitle" to listOf("Сербская кириллица и латиница", "Српска ћирилица и латиница", "Serbian Cyrillic and Latin", "Serbische Kyrillisch und Lateinschrift", "塞尔维亚西里尔字母和拉丁字母", "Cyrillique et latin serbes"),
    "lessons_subtitle" to listOf("Слова, упражнения и короткие задания", "Речи, вежбе и кратки задаци", "Words, exercises and short tasks", "Wörter, Übungen und kurze Aufgaben", "单词、练习和简短任务", "Mots, exercices et petites tâches"),
    "review_subtitle" to listOf("Карточки и работа над ошибками", "Картице и рад на грешкама", "Flashcards and mistake review", "Karteikarten und Fehlertraining", "卡片与错题复习", "Cartes et révision des erreurs"),
    "clear" to listOf("Очистить", "Обриши", "Clear", "Löschen", "清除", "Effacer"),
    "pronounced" to listOf("ЧИТАЕТСЯ", "ИЗГОВАРА СЕ", "PRONOUNCED", "AUSSPRACHE", "读音", "PRONONCIATION"),
    "phrasebook_subtitle" to listOf("13 тем · диалоги и перевод", "13 тема · дијалози и превод", "13 topics · dialogues and translation", "13 Themen · Dialoge und Übersetzung", "13个主题 · 对话和翻译", "13 thèmes · dialogues et traduction"),
    "phrases_count" to listOf("фраз", "фраза", "phrases", "Redewendungen", "个短语", "phrases"),
    "empty_topic" to listOf("В этой теме пока нет распознанных диалогов.", "У овој теми још нема препознатих дијалога.", "No recognized dialogues in this topic yet.", "In diesem Thema gibt es noch keine erkannten Dialoge.", "此主题暂时没有识别到的对话。", "Aucun dialogue reconnu dans ce thème pour le moment."),
    "my_progress" to listOf("Мой прогресс", "Мој напредак", "My progress", "Mein Fortschritt", "我的进度", "Ma progression"),
    "progress_empty" to listOf("Начни заниматься, чтобы здесь появилась статистика.", "Почни да учиш да би се овде приказала статистика.", "Start learning to see your statistics here.", "Beginne zu lernen, damit hier Statistiken erscheinen.", "开始学习，统计数据就会显示在这里。", "Commencez à apprendre pour voir vos statistiques ici."),
    "words_learned" to listOf("Слов изучено", "Научених речи", "Words learned", "Gelernte Wörter", "已学单词", "Mots appris"),
    "days_streak" to listOf("Дней подряд", "Дана заредом", "Day streak", "Tage in Folge", "连续学习天数", "Jours consécutifs"),
    "alphabet_title" to listOf("Алфавит", "Азбука", "Alphabet", "Alphabet", "字母表", "Alphabet"),
    "alphabet_count" to listOf("30 букв · латиница и кириллица", "30 слова · латиница и ћирилица", "30 letters · Latin and Cyrillic", "30 Buchstaben · Latein und Kyrillisch", "30个字母 · 拉丁和西里尔字母", "30 lettres · latin et cyrillique"),
    "lessons_start" to listOf("Начните с базовых слов", "Почните од основних речи", "Start with basic words", "Beginne mit Grundwörtern", "从基础单词开始", "Commencez par les mots de base"),
    "first_words" to listOf("Первые слова", "Прве речи", "First words", "Erste Wörter", "第一个单词", "Premiers mots"),
    "lesson_intro" to listOf("Знакомство с простыми сербскими словами", "Упознавање са једноставним српским речима", "Get familiar with simple Serbian words", "Lerne einfache serbische Wörter kennen", "认识简单的塞尔维亚语单词", "Découvrir des mots serbes simples"),
    "lesson_soon" to listOf("Урок скоро станет доступен", "Лекција ће ускоро бити доступна", "Lesson coming soon", "Lektion bald verfügbar", "课程即将推出", "Leçon bientôt disponible"),
    "back" to listOf("Назад", "Назад", "Back", "Zurück", "返回", "Retour"),
    "review_title" to listOf("Повторение", "Понављање", "Review", "Wiederholung", "复习", "Révision"),
    "review_desc" to listOf("Закрепляйте изученные слова", "Учврстите научене речи", "Practice the words you've learned", "Festige gelernte Wörter", "巩固已学单词", "Consolidez les mots appris"),
    "nothing_review" to listOf("Пока нечего повторять", "За сада нема шта да се понавља", "Nothing to review yet", "Noch nichts zu wiederholen", "暂时没有需要复习的内容", "Rien à réviser pour le moment"),
    "review_empty" to listOf("Изученные слова появятся здесь автоматически.", "Научене речи ће се овде појавити аутоматски.", "Learned words will appear here automatically.", "Gelernte Wörter erscheinen hier automatisch.", "学过的单词会自动显示在这里。", "Les mots appris apparaîtront ici automatiquement."),
    "study_direction" to listOf("Направление обучения", "Смер учења", "Learning direction", "Lernrichtung", "学习方向", "Sens d’apprentissage"),
    "study_level" to listOf("Уровень обучения", "Ниво учења", "Learning level", "Lernniveau", "学习级别", "Niveau d’apprentissage"),
    "beginner" to listOf("Начинающий", "Почетни", "Beginner", "Anfänger", "初学者", "Débutant"),
    "basic" to listOf("Базовый", "Основни", "Basic", "Grundlagen", "基础", "Élémentaire"),
    "intermediate" to listOf("Средний", "Средњи", "Intermediate", "Mittelstufe", "中级", "Intermédiaire"),
    "advanced" to listOf("Продвинутый", "Напредни", "Advanced", "Fortgeschritten", "高级", "Avancé"),
    "pro" to listOf("Профи", "Профи", "Pro", "Profi", "专家", "Expert"),
    "level_desc_0" to listOf("10 вопросов · 4 варианта ответа", "10 питања · 4 одговора", "10 questions · 4 answer choices", "10 Fragen · 4 Antwortmöglichkeiten", "10道题 · 4个选项", "10 questions · 4 choix"),
    "level_desc_1" to listOf("Квиз и первые задания на написание", "Квиз и први задаци писања", "Quiz and first writing tasks", "Quiz und erste Schreibaufgaben", "测验和初级书写任务", "Quiz et premiers exercices d’écriture"),
    "level_desc_2" to listOf("Квиз и написание слов", "Квиз и писање речи", "Quiz and word writing", "Quiz und Wörter schreiben", "测验和单词拼写", "Quiz et écriture de mots"),
    "level_desc_3" to listOf("Написание и перевод", "Писање и превод", "Writing and translation", "Schreiben und Übersetzen", "书写和翻译", "Écriture et traduction"),
    "level_desc_4" to listOf("Смешанная проверка знаний", "Комбинована провера знања", "Mixed knowledge test", "Gemischter Wissenstest", "综合知识测试", "Test de connaissances mixte"),
    "level_warning_0" to listOf("Лёгкий уровень · для знакомства с языком", "Лак ниво · за упознавање са језиком", "Easy · for getting started", "Leicht · zum Einstieg", "简单 · 适合入门", "Facile · pour débuter"),
    "level_warning_1" to listOf("Сложность выше · понадобятся базовые слова", "Већа тежина · потребне су основне речи", "More difficult · basic vocabulary recommended", "Anspruchsvoller · Grundwortschatz empfohlen", "难度提高 · 建议掌握基础词汇", "Plus difficile · vocabulaire de base conseillé"),
    "level_warning_2" to listOf("Средняя сложность · потребуется уверенное знание слов", "Средња тежина · потребно је добро познавање речи", "Medium · solid vocabulary recommended", "Mittelschwer · sicherer Wortschatz empfohlen", "中等难度 · 需要较扎实的词汇", "Moyen · bonne maîtrise du vocabulaire conseillée"),
    "level_warning_3" to listOf("Высокая сложность · будут задания без вариантов ответа", "Висока тежина · биће задатака без понуђених одговора", "Hard · includes open-ended tasks", "Schwer · auch Aufgaben ohne Antwortoptionen", "高难度 · 包含无选项题目", "Difficile · avec des réponses à rédiger"),
    "level_warning_4" to listOf("Максимальная сложность · смешанные задания", "Највећа тежина · комбиновани задаци", "Expert · mixed task types", "Sehr schwer · gemischte Aufgaben", "最高难度 · 混合题型", "Expert · exercices variés"),
    "selected" to listOf("Выбрано", "Изабрано", "Selected", "Ausgewählt", "已选择", "Sélectionné"),
    "available" to listOf("Доступен", "Доступан", "Available", "Verfügbar", "可用", "Disponible"),
    "section" to listOf("Раздел", "Одељак", "Section", "Abschnitt", "章节", "Section"),
    "section_words" to listOf("слова", "речи", "words", "Wörter", "个单词", "mots"),
    "section_hint" to listOf("В каждом разделе до 100 слов. Тест состоит из 10 вопросов.", "У сваком одељку има до 100 речи. Тест има 10 питања.", "Each section has up to 100 words. The test has 10 questions.", "Jeder Abschnitt enthält bis zu 100 Wörter. Der Test hat 10 Fragen.", "每个章节最多100个单词。测试共10题。", "Chaque section contient jusqu’à 100 mots. Le test comporte 10 questions."),
    "start_test" to listOf("Начать тест · 10 вопросов", "Почни тест · 10 питања", "Start test · 10 questions", "Test starten · 10 Fragen", "开始测试 · 10题", "Commencer · 10 questions"),
    "test_done" to listOf("Тест завершён", "Тест је завршен", "Test completed", "Test abgeschlossen", "测试完成", "Test terminé"),
    "correct_out_of" to listOf("правильных", "тачних", "correct", "richtig", "道正确", "correctes"),
    "excellent" to listOf("Отлично! Следующий уровень открыт.", "Одлично! Следећи ниво је доступан.", "Great! The next level is available.", "Sehr gut! Die nächste Stufe ist freigeschaltet.", "太棒了！下一等级已开放。", "Bravo ! Le niveau suivant est disponible."),
    "need_score" to listOf("Нужно набрать 8 из 10, чтобы открыть следующий уровень.", "Потребно је 8 од 10 за следећи ниво.", "Score 8 out of 10 to unlock the next level.", "Erreiche 8 von 10, um die nächste Stufe freizuschalten.", "达到8/10即可解锁下一级。", "Obtenez 8 sur 10 pour débloquer le niveau suivant."),
    "errors" to listOf("Ошибок", "Грешака", "Mistakes", "Fehler", "错误", "Erreurs"),
    "to_levels" to listOf("К уровням", "На нивое", "Back to levels", "Zu den Stufen", "返回级别", "Retour aux niveaux"),
    "writing" to listOf("НАПИСАНИЕ", "ПИСАЊЕ", "WRITING", "SCHREIBEN", "书写", "ÉCRITURE"),
    "translation" to listOf("ПЕРЕВОД", "ПРЕВОД", "TRANSLATION", "ÜBERSETZUNG", "翻译", "TRADUCTION"),
    "type_serbian" to listOf("Введите по-сербски…", "Унесите на српском…", "Type in Serbian…", "Auf Serbisch eingeben…", "输入塞尔维亚语…", "Saisissez en serbe…"),
    "check" to listOf("Проверить", "Провери", "Check", "Prüfen", "检查", "Vérifier"),
    "correct" to listOf("Верно!", "Тачно!", "Correct!", "Richtig!", "正确！", "Correct !"),
    "correct_answer" to listOf("Правильный ответ", "Тачан одговор", "Correct answer", "Richtige Antwort", "正确答案", "Bonne réponse"),
    "finish_test" to listOf("Завершить тест", "Заврши тест", "Finish test", "Test beenden", "完成测试", "Terminer le test"),
    "next_question" to listOf("Следующий вопрос", "Следеће питање", "Next question", "Nächste Frage", "下一题", "Question suivante")
)

@Composable
fun tr(key: String): String {
    val index = LocalUiLanguage.current.ordinal
    return translations[key]?.getOrNull(index) ?: translations[key]?.firstOrNull() ?: key
}
