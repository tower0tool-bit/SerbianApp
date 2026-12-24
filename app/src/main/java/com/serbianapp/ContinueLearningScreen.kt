package com.serbianapp

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serbianapp.data.DictionaryRepository
import com.serbianapp.data.LearningProgressStore
import com.serbianapp.data.LearningTestFactory
import com.serbianapp.data.TestQuestion

private val TestBlue = Color(0xFF1877F2)
private val TestGreen = Color(0xFF20A464)
private val TestRed = Color(0xFFE34B4B)

@Composable
fun ContinueLearningScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val words = remember { DictionaryRepository.load(context) }
    var level by remember { mutableIntStateOf(LearningProgressStore.unlockedLevel(context)) }
    var learningRussian by remember { mutableStateOf(false) }
    var section by remember { mutableIntStateOf(1) }
    var sectionExpanded by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf(emptyList<TestQuestion>()) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableStateOf(mutableListOf<TestQuestion>()) }
    var selected by remember { mutableStateOf<String?>(null) }
    var chosenWrong by remember { mutableStateOf<String?>(null) }
    var typed by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }
    var started by remember { mutableStateOf(false) }

    val levels = listOf("Начинающий", "Базовый", "Средний", "Продвинутый", "Профи")
    val descriptions = listOf(
        "10 вопросов · 4 варианта ответа",
        "Квиз и первые задания на написание",
        "Квиз и написание слов",
        "Написание и перевод",
        "Смешанная проверка знаний"
    )

    fun startTest() {
        questions = LearningTestFactory.create(words, section, level, learningRussian)
        index = 0; score = 0; wrong = mutableListOf(); selected = null; chosenWrong = null; typed = ""; finished = false
        started = questions.isNotEmpty()
    }

    fun submit(correct: Boolean) {
        if (selected != null || finished) return
        selected = if (correct) "correct" else "wrong"
        if (correct) score++ else wrong.add(questions[index])
    }

    fun next() {
        if (index >= questions.lastIndex) {
            LearningProgressStore.saveResult(context, level, score, wrong.map { it.prompt })
            finished = true
        } else {
            index++; selected = null; chosenWrong = null; typed = ""
        }
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFF0F2F5))) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, top = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Column {
                Text("Продолжить обучение", color = Color(0xFF1C1E21), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Твой следующий шаг", color = Color(0xFF65676B), fontSize = 13.sp)
            }
        }

        if (words.isEmpty()) {
            Card(Modifier.padding(20.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Словарь ещё не подключён", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Тесты готовы работать с полным словарём. Сейчас в приложении не найден файл serbian_dictionary.csv.")
                    Text("Слов в памяти приложения: 0", color = TestBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        } else if (finished) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Тест завершён", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("$score из 10 правильных", fontSize = 22.sp, color = TestBlue)
                Text(if (score >= 8) "Отлично! Следующий уровень открыт." else "Нужно набрать 8 из 10, чтобы открыть следующий уровень.")
                if (wrong.isNotEmpty()) Text("Ошибок: ${wrong.size}. Они будут доступны для повторения.", color = TestRed)
                Button(onClick = { finished = false; started = false; level = LearningProgressStore.unlockedLevel(context) }) {
                    Text("К уровням")
                }
            }
        } else if (!started) {
            if (!finished) {
                Text("Направление обучения", modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color(0xFF65676B), fontSize = 13.sp)
                Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !learningRussian, onClick = { learningRussian = false },
                        label = { Text("🇷🇸 Сербский") })
                    FilterChip(selected = learningRussian, onClick = { learningRussian = true },
                        label = { Text("🇷🇺 Русский") })
                }
                Text("Уровень обучения", modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color(0xFF65676B), fontSize = 13.sp)
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    levels.forEachIndexed { i, title ->
                        val unlocked = i <= level
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = unlocked) { level = i },
                            colors = CardDefaults.cardColors(containerColor = if (level == i) Color(0xFFE7F3FF) else Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(title, color = if (unlocked) Color(0xFF1C1E21) else Color(0xFF9A9A9A),
                                        fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                    Text(descriptions[i], color = Color(0xFF65676B), fontSize = 13.sp)
                                }
                                Text(if (unlocked) if (level == i) "Выбрано" else "Доступен" else "🔒",
                                    color = if (unlocked) TestBlue else Color(0xFF9A9A9A), fontSize = 12.sp)
                            }
                        }
                    }
                    Text("Раздел словаря", color = Color(0xFF65676B), fontSize = 13.sp)
                    Box {
                        OutlinedButton(onClick = { sectionExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Раздел $section из ${(words.size + 99) / 100}")
                        }
                        DropdownMenu(expanded = sectionExpanded, onDismissRequest = { sectionExpanded = false }) {
                            (1..((words.size + 99) / 100)).forEach { n ->
                                DropdownMenuItem(
                                    text = { Text("Раздел $n · слова ${(n - 1) * 100 + 1}–${minOf(n * 100, words.size)}") },
                                    onClick = { section = n; sectionExpanded = false }
                                )
                            }
                        }
                    }
                    Text("В каждом разделе до 100 слов. Тест состоит из 10 вопросов.", color = Color(0xFF65676B), fontSize = 12.sp)
                    Button(onClick = { startTest() }, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = TestBlue)) {
                        Text("Начать тест · 10 вопросов")
                    }
                }
            }
        } else {
            val q = questions[index]
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${levels[level]} · Раздел $section", color = Color(0xFF65676B), fontSize = 13.sp)
                    Text("${index + 1}/10", color = TestBlue, fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(progress = { (index + 1) / 10f }, modifier = Modifier.fillMaxWidth(),
                    color = TestBlue, trackColor = Color(0xFFDDE3EA))
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (q.writing) "НАПИСАНИЕ" else "ПЕРЕВОД", color = TestBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(q.prompt, color = Color(0xFF1C1E21), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (q.writing) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        BasicTextField(value = typed, onValueChange = { if (selected == null) typed = it },
                            modifier = Modifier.fillMaxWidth().padding(18.dp), singleLine = true,
                            textStyle = LocalTextStyle.current.copy(color = Color(0xFF1C1E21), fontSize = 18.sp),
                            decorationBox = { inner -> if (typed.isEmpty()) Text("Введите по-сербски…", color = Color(0xFF9A9A9A)); inner() })
                    }
                    Button(onClick = {
                        val normalized = typed.trim().lowercase()
                        val accepted = q.accepted.map { it.trim().lowercase() }
                        submit(normalized in accepted)
                    }, enabled = typed.isNotBlank() && selected == null, modifier = Modifier.fillMaxWidth()) {
                        Text("Проверить")
                    }
                } else {
                    q.options.forEach { option ->
                        val targetColor = when {
                            selected != null && option == q.answer -> Color(0xFFE4F6EC)
                            selected == "wrong" && option == chosenWrong -> Color(0xFFFFE8E8)
                            else -> Color.White
                        }
                        val animatedColor by animateColorAsState(targetColor, label = "answer-color")
                        val scale by animateFloatAsState(if (selected == "wrong" && option == chosenWrong) .82f else 1f, label = "answer-scale")
                        val opacity by animateFloatAsState(if (selected == "wrong" && option == chosenWrong) .18f else 1f, label = "answer-opacity")
                        Card(
                            modifier = Modifier.fillMaxWidth().scale(scale).alpha(opacity).clickable(enabled = selected == null) {
                                if (option == q.answer) submit(true) else { chosenWrong = option; selected = "wrong"; wrong.add(q) }
                            },
                            colors = CardDefaults.cardColors(containerColor = animatedColor),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Text(option, modifier = Modifier.fillMaxWidth().padding(17.dp),
                                color = Color(0xFF1C1E21), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                if (selected != null) {
                    Text(if (selected == "correct") "Верно!" else "Правильный ответ: ${q.answer}",
                        color = if (selected == "correct") TestGreen else TestRed, fontWeight = FontWeight.Bold)
                    Button(onClick = { next() }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (index == 9) "Завершить тест" else "Следующий вопрос")
                    }
                }
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

