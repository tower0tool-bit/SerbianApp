package com.serbianapp

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serbianapp.data.DictionaryRepository
import com.serbianapp.data.LearningProgressStore
import com.serbianapp.data.LearningTestFactory
import com.serbianapp.data.TestQuestion

private val TestBlue = Color(0xFF78CDBA)
private val TestGreen = Color(0xFF65D6A5)
private val TestRed = Color(0xFFFF8585)

@Composable
fun ContinueLearningScreen(cyrillicMode: Boolean = false, onBack: () -> Unit) {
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

    val levels = listOf(tr("beginner"), tr("basic"), tr("intermediate"), tr("advanced"), tr("pro"))
    val descriptions = (0..4).map { tr("level_desc_$it") }
    val warnings = (0..4).map { tr("level_warning_$it") }

    fun startTest() {
        questions = LearningTestFactory.create(words, section, level, learningRussian, cyrillicMode)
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
            LearningProgressStore.saveResult(context, level, score, wrong.map { it.prompt }, questions.map { "${it.prompt}|||${it.answer}" })
            finished = true
        } else {
            index++; selected = null; chosenWrong = null; typed = ""
        }
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF101B17)).then(
        if (!started && !finished) Modifier.verticalScroll(rememberScrollState()) else Modifier
    )) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, top = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = tr("back")) }
            Column {
                Text(tr("continue"), color = Color(0xFFE7F0EA), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(tr("progress"), color = Color(0xFF9DB0A5), fontSize = 13.sp)
            }
        }

        if (words.isEmpty()) {
            Card(Modifier.padding(20.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2A24))) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("dictionary") + " · " + tr("no_results"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("dictionary_missing"))
                    Text(tr("words_in_memory"), color = TestBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        } else if (finished) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("test_done"), fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("$score/10 ${tr("correct_out_of")}", fontSize = 22.sp, color = TestBlue)
                Text(if (score >= 8) tr("excellent") else tr("need_score"))
                if (wrong.isNotEmpty()) Text("${tr("errors")}: ${wrong.size}", color = TestRed)
                Button(onClick = { finished = false; started = false; level = LearningProgressStore.unlockedLevel(context) }) {
                    Text(tr("to_levels"))
                }
            }
        } else if (!started) {
            if (!finished) {
                Button(
                    onClick = { startTest() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TestBlue, contentColor = Color(0xFF102019)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(tr("start_test"), fontWeight = FontWeight.Bold)
                }
                Text(tr("study_direction"), modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color(0xFF9DB0A5), fontSize = 13.sp)
                Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !learningRussian, onClick = { learningRussian = false },
                        label = { Text("🇷🇸 " + tr("learn_serbian_mode").substringAfter(" ")) })
                    FilterChip(selected = learningRussian, onClick = { learningRussian = true },
                        label = { Text("🇷🇺 " + tr("learn_russian_mode").substringAfter(" ")) })
                }
                Text(tr("study_level"), modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color(0xFF9DB0A5), fontSize = 13.sp)
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    levels.forEachIndexed { i, title ->
                        val unlocked = i <= LearningProgressStore.unlockedLevel(context)
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = unlocked) { level = i },
                            colors = CardDefaults.cardColors(containerColor = if (level == i) Color(0xFF294B42) else Color(0xFF1B2A24)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(title, color = if (unlocked) Color(0xFFE7F0EA) else Color(0xFF8B9B92),
                                        fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                    Text(descriptions[i], color = Color(0xFF9DB0A5), fontSize = 13.sp)
                                    Text(warnings[i], color = if (i == 0) TestGreen else TestBlue, fontSize = 11.sp)
                                }
                                Text(if (level == i) tr("selected") else tr("available"),
                                    color = if (unlocked) TestBlue else Color(0xFF8B9B92), fontSize = 12.sp)
                            }
                        }
                    }
                    Text(tr("dictionary"), color = Color(0xFF9DB0A5), fontSize = 13.sp)
                    Box {
                        OutlinedButton(onClick = { sectionExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("${tr("section")} $section / ${(words.size + 99) / 100}")
                        }
                        DropdownMenu(expanded = sectionExpanded, onDismissRequest = { sectionExpanded = false }) {
                            (1..((words.size + 99) / 100)).forEach { n ->
                                DropdownMenuItem(
                                    text = { Text("${tr("section")} $n · ${tr("section_words")} ${(n - 1) * 100 + 1}–${minOf(n * 100, words.size)}") },
                                    onClick = { section = n; sectionExpanded = false }
                                )
                            }
                        }
                    }
                    Text(tr("section_hint"), color = Color(0xFF9DB0A5), fontSize = 12.sp)
                }
            }
        } else {
            val q = questions[index]
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${levels[level]} · ${tr("section")} $section", color = Color(0xFF9DB0A5), fontSize = 13.sp)
                    Text("${index + 1}/10", color = TestBlue, fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(progress = { (index + 1) / 10f }, modifier = Modifier.fillMaxWidth(),
                    color = TestBlue, trackColor = Color(0xFF34483F))
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2A24)),
                    shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (q.writing) tr("writing") else tr("translation"), color = TestBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(q.prompt, color = Color(0xFFE7F0EA), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (q.writing) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2A24)), shape = RoundedCornerShape(16.dp)) {
                        BasicTextField(value = typed, onValueChange = { if (selected == null) typed = it },
                            modifier = Modifier.fillMaxWidth().padding(18.dp), singleLine = true,
                            textStyle = LocalTextStyle.current.copy(color = Color(0xFFE7F0EA), fontSize = 18.sp),
                            decorationBox = { inner -> if (typed.isEmpty()) Text(tr("type_serbian"), color = Color(0xFF8B9B92)); inner() })
                    }
                    Button(onClick = {
                        val normalized = normalizeSerbianAnswer(typed)
                        val accepted = q.accepted.map(::normalizeSerbianAnswer)
                        submit(normalized in accepted)
                    }, enabled = typed.isNotBlank() && selected == null, modifier = Modifier.fillMaxWidth()) {
                        Text(tr("check"))
                    }
                } else {
                    q.options.forEach { option ->
                        val targetColor = when {
                            selected != null && option == q.answer -> Color(0xFF28664D)
                            selected == "wrong" && option == chosenWrong -> Color(0xFF4B2C2C)
                            else -> Color(0xFF1B2A24)
                        }
                        val animatedColor by animateColorAsState(targetColor, label = "answer-color")
                        val isChosenWrong = selected == "wrong" && option == chosenWrong
                        val isCorrectAnswer = selected != null && option == q.answer
                        val shatterProgress by animateFloatAsState(
                            targetValue = if (isChosenWrong) 1f else 0f,
                            animationSpec = androidx.compose.animation.core.tween(1050),
                            label = "answer-glass-shatter"
                        )
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = selected == null) {
                                if (option == q.answer) submit(true) else { chosenWrong = option; selected = "wrong"; wrong.add(q) }
                            },
                            colors = CardDefaults.cardColors(containerColor = animatedColor),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 17.dp)
                                        .alpha(if (isChosenWrong && shatterProgress > 0.12f) 0f else 1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        option,
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFFE7F0EA),
                                        fontSize = 16.sp,
                                        fontWeight = if (isCorrectAnswer) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isCorrectAnswer) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = tr("correct"),
                                            tint = Color(0xFF8AF0B8),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                if (isChosenWrong) {
                                    GlassShatterOverlay(progress = shatterProgress)
                                }
                            }
                        }
                    }
                }
                if (selected != null) {
                    Text(if (selected == "correct") tr("correct") else "${tr("correct_answer")}: ${q.answer}",
                        color = if (selected == "correct") TestGreen else TestRed, fontWeight = FontWeight.Bold)
                    Button(onClick = { next() }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (index == 9) tr("finish_test") else tr("next_question"))
                    }
                }
                Spacer(Modifier.weight(1f))
            }
        }
    }
}



private fun normalizeSerbianAnswer(value: String): String =
    value.trim().lowercase().replace(Regex("\\s+"), " ")


@Composable
private fun GlassShatterOverlay(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val crackPhase = (progress / 0.38f).coerceIn(0f, 1f)
        val fall = ((progress - 0.30f) / 0.70f).coerceIn(0f, 1f)
        val w = size.width
        val h = size.height

        // Неровные основные трещины и ответвления — рисунок стабилен между кадрами.
        val cracks = listOf(
            listOf(0.00f to 0.58f, 0.08f to 0.43f, 0.15f to 0.51f, 0.22f to 0.29f, 0.31f to 0.39f, 0.40f to 0.17f, 0.49f to 0.33f, 0.58f to 0.21f, 0.68f to 0.42f, 0.77f to 0.24f, 0.87f to 0.39f, 0.95f to 0.20f, 1.00f to 0.30f),
            listOf(0.04f to  1.00f, 0.12f to 0.78f, 0.20f to 0.91f, 0.29f to 0.65f, 0.38f to 0.77f, 0.47f to 0.54f, 0.57f to 0.70f, 0.67f to 0.49f, 0.77f to 0.65f, 0.88f to 0.43f, 0.97f to 0.56f),
            listOf(0.20f to 0.91f, 0.17f to 0.68f, 0.22f to 0.51f, 0.17f to 0.31f, 0.24f to 0.12f),
            listOf(0.39f to 0.77f, 0.36f to 0.55f, 0.42f to 0.40f, 0.37f to 0.19f, 0.43f to 0.00f),
            listOf(0.57f to 0.70f, 0.62f to 0.88f, 0.70f to 0.98f, 0.75f to 0.78f, 0.82f to 0.65f, 0.91f to 0.78f),
            listOf(0.77f to 0.65f, 0.74f to 0.45f, 0.80f to 0.29f, 0.76f to 0.08f),
            listOf(0.47f to 0.54f, 0.51f to 0.38f, 0.48f to 0.20f, 0.54f to 0.04f),
            listOf(0.08f to 0.43f, 0.04f to 0.24f, 0.10f to 0.08f),
            listOf(0.87f to 0.39f, 0.91f to 0.20f, 0.98f to 0.04f)
        )

        if (progress < 0.48f) {
            cracks.forEachIndexed { index, points ->
                val path = Path().apply {
                    points.forEachIndexed { pointIndex, point ->
                        val x = point.first * w
                        val y = point.second * h
                        if (pointIndex == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color(0xFF050907).copy(alpha = crackPhase * 0.96f),
                    style = Stroke(width = if (index < 2) 4.2.dp.toPx() else 3.1.dp.toPx())
                )
                drawPath(
                    path = path,
                    color = Color(0xFFB7C9C0).copy(alpha = crackPhase * 0.32f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        if (progress >= 0.30f) {
            val columns = 5
            val rows = 2
            val cellW = w / columns
            val cellH = h / rows
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val left = column * cellW
                    val top = row * cellH
                    val seed = (row * 7 + column * 13).toFloat()
                    val a = Offset(left, top + cellH * (0.12f + (column % 2) * 0.12f))
                    val b = Offset(left + cellW * (0.78f + (row % 2) * 0.16f), top)
                    val c = Offset(left + cellW, top + cellH * (0.72f + (column % 2) * 0.12f))
                    val d = Offset(left + cellW * (0.18f + (row % 2) * 0.12f), top + cellH)
                    val center = Offset(left + cellW * (0.43f + (column % 2) * 0.12f), top + cellH * 0.48f)
                    val pieces = listOf(
                        listOf(a, b, center), listOf(b, c, center),
                        listOf(c, d, center), listOf(d, a, center)
                    )
                    pieces.forEachIndexed { pieceIndex, points ->
                        val drift = ((column - 2) * 0.42f + (pieceIndex - 1.5f) * 0.10f)
                        val dx = drift * w * 0.20f * fall
                        val dy = (h * (0.85f + (pieceIndex % 2) * 0.28f) + seed) * fall
                        val path = Path().apply {
                            moveTo(points[0].x + dx, points[0].y + dy)
                            lineTo(points[1].x + dx, points[1].y + dy)
                            lineTo(points[2].x + dx, points[2].y + dy)
                            close()
                        }
                        drawPath(path, Color(0xFF4B2C2C).copy(alpha = 1f - fall))
                        drawPath(
                            path,
                            Color(0xFF050907).copy(alpha = (1f - fall) * 0.85f),
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}
