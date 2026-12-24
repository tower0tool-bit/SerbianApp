package com.serbianapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.serbianapp.data.PhrasebookRepository
import com.serbianapp.data.DictionaryRepository
import com.serbianapp.data.SerbianAlphabet
import com.serbianapp.data.LearningProgressStore

private val Blue = Color(0xFF78CDBA)
private val Page = Color(0xFF101B17)
private val Surface = Color(0xFF1B2A24)
private val SurfaceRaised = Color(0xFF24372F)
private val Ink = Color(0xFFE7F0EA)
private val Muted = Color(0xFF9DB0A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestHighRefreshRate()
        setContent { SerbianApp() }
    }

    override fun onResume() {
        super.onResume()
        requestHighRefreshRate()
    }

    @Suppress("DEPRECATION")
    private fun requestHighRefreshRate() {
        val modes = if (android.os.Build.VERSION.SDK_INT >= 23) windowManager.defaultDisplay.supportedModes.toList() else emptyList()
        val preferred = modes.maxByOrNull { it.refreshRate } ?: return
        if (preferred.refreshRate >= 90f) {
            window.attributes = window.attributes.apply { preferredDisplayModeId = preferred.modeId }
        }
    }
}

@Composable
private fun SerbianApp() {
    var tab by remember { mutableIntStateOf(0) }
    var subPage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val settings = remember { context.getSharedPreferences("serbian_app", 0) }
    var language by remember { mutableStateOf(runCatching { UiLanguage.valueOf(settings.getString("language", "RUSSIAN") ?: "RUSSIAN") }.getOrDefault(UiLanguage.RUSSIAN)) }
    var cyrillicMode by remember { mutableStateOf(settings.getBoolean("cyrillic_mode", false)) }
    BackHandler {
        when {
            subPage != null -> subPage = null
            tab != 0 -> tab = 0
            else -> Unit
        }
    }
    val baseTypography = Typography()
    MaterialTheme(
        colorScheme = darkColorScheme(primary = Blue, background = Page, surface = Surface, onSurface = Ink, onBackground = Ink),
        typography = Typography(
            displayLarge = baseTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif),
            displayMedium = baseTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif),
            displaySmall = baseTypography.displaySmall.copy(fontFamily = FontFamily.SansSerif),
            headlineLarge = baseTypography.headlineLarge.copy(fontFamily = FontFamily.SansSerif),
            headlineMedium = baseTypography.headlineMedium.copy(fontFamily = FontFamily.SansSerif),
            headlineSmall = baseTypography.headlineSmall.copy(fontFamily = FontFamily.SansSerif),
            titleLarge = baseTypography.titleLarge.copy(fontFamily = FontFamily.SansSerif),
            titleMedium = baseTypography.titleMedium.copy(fontFamily = FontFamily.SansSerif),
            titleSmall = baseTypography.titleSmall.copy(fontFamily = FontFamily.SansSerif),
            bodyLarge = baseTypography.bodyLarge.copy(fontFamily = FontFamily.SansSerif),
            bodyMedium = baseTypography.bodyMedium.copy(fontFamily = FontFamily.SansSerif),
            bodySmall = baseTypography.bodySmall.copy(fontFamily = FontFamily.SansSerif),
            labelLarge = baseTypography.labelLarge.copy(fontFamily = FontFamily.SansSerif),
            labelMedium = baseTypography.labelMedium.copy(fontFamily = FontFamily.SansSerif),
            labelSmall = baseTypography.labelSmall.copy(fontFamily = FontFamily.SansSerif)
        )
    ) {
      CompositionLocalProvider(LocalUiLanguage provides language) {
        Scaffold(
            containerColor = Page,
            bottomBar = {
                Box(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val labels = listOf(tr("home"), tr("course"), tr("dictionary"), tr("phrasebook"), tr("profile"))
                    val icons = listOf(Icons.Default.Home, Icons.Default.PlayArrow, Icons.Default.Book, Icons.Default.Chat, Icons.Default.Person)
                    Row(
                        Modifier.fillMaxWidth(0.96f).widthIn(max = 520.dp)
                            .height(68.dp)
                            .shadow(12.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(Surface.copy(alpha = 0.96f))
                            .border(1.dp, Color(0xFF3A5148), RoundedCornerShape(24.dp))
                            .padding(horizontal = 5.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        labels.forEachIndexed { i, label ->
                            val selected = tab == i && subPage == null
                            Column(
                                Modifier.weight(1f).fillMaxHeight()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { tab = i; subPage = null }
                                    .padding(vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    Modifier.clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) Color(0xFF294B42) else Color.Transparent)
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icons[i], contentDescription = label,
                                        tint = if (selected) Blue else Muted,
                                        modifier = Modifier.size(21.dp))
                                }
                                Text(label, maxLines = 1, fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Blue else Muted)
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when {
                    subPage == "continue" -> ContinueLearningScreen(cyrillicMode = cyrillicMode) { subPage = null }
                    subPage == "alphabet" -> AlphabetScreen { subPage = null }
                    subPage == "lesson" -> LessonScreen { subPage = null }
                    subPage == "review" -> ReviewScreen { subPage = null }
                    tab == 0 -> HomeScreen(
                        cyrillicMode = cyrillicMode,
                        onScriptChange = { selected ->
                            cyrillicMode = selected
                            settings.edit().putBoolean("cyrillic_mode", selected).apply()
                        },
                        onStart = { tab = 1 },
                        onAlphabet = { subPage = "alphabet" },
                        onLessons = { tab = 1 },
                        onReview = { subPage = "review" }
                    )
                    tab == 1 -> ContinueLearningScreen(cyrillicMode = cyrillicMode) { tab = 0 }
                    tab == 2 -> DictionaryScreen(cyrillicMode = cyrillicMode)
                    tab == 3 -> PhrasebookScreen()
                    else -> ProfileScreen(language) { selected ->
                        language = selected
                        settings.edit().putString("language", selected.name).apply()
                    }
                }
            }
        }
      }
    }
}

@Composable
private fun PageHeader(title: String, subtitle: String, top: Int = 34) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = top.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 15.sp)
    }
}

@Composable
private fun HolidayGarland() {
    val today = java.time.LocalDate.now()
    if (today.monthValue != 12 && !(today.monthValue == 1 && today.dayOfMonth <= 14)) return
    val lights = listOf(Color(0xFFE85D75), Color(0xFFF3C969), Color(0xFF5EAD8B), Color(0xFF78A9E8))
    Row(
        Modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            lights.forEach { light ->
                Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(light))
            }
            Text("✦", color = Color(0xFFD9A441), fontSize = 13.sp)
            lights.reversed().forEach { light ->
                Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(light))
            }
        }
        Text("❄  ✧  ❄", color = Blue, fontSize = 15.sp)
    }
}

@Composable
private fun HomeScreen(
    cyrillicMode: Boolean,
    onScriptChange: (Boolean) -> Unit,
    onStart: () -> Unit,
    onAlphabet: () -> Unit,
    onLessons: () -> Unit,
    onReview: () -> Unit
) {
    val context = LocalContext.current
    val words = remember { DictionaryRepository.load(context) }
    val streak = LearningProgressStore.streakDays(context)
    val tests = LearningProgressStore.totalTests(context)
    val dailyWord = remember(words) {
        if (words.isEmpty()) null else words[java.time.LocalDate.now().dayOfYear % words.size]
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            HolidayGarland()
            Text("Serbian", color = Blue, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text(tr("learn_serbian"), color = Muted, fontSize = 15.sp)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeMetricCard(streak.toString(), tr("days_streak"), Modifier.weight(1f))
                HomeMetricCard(tests.toString(), tr("tests_completed"), Modifier.weight(1f))
            }
        }
        item {
            dailyWord?.let { word ->
                DailyWordCard(
                    latin = word.latin,
                    cyrillic = word.cyrillic,
                    russian = word.russian.substringBefore(';').trim(),
                    cyrillicMode = cyrillicMode
                )
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("study_script"), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !cyrillicMode,
                            onClick = { onScriptChange(false) },
                            label = { Text("🇷🇸 " + tr("latin_script")) }
                        )
                        FilterChip(
                            selected = cyrillicMode,
                            onClick = { onScriptChange(true) },
                            label = { Text("🇷🇸 " + tr("cyrillic_script")) }
                        )
                    }
                    Text(tr("study_script_hint"), color = Muted, fontSize = 12.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Blue),
                modifier = Modifier.fillMaxWidth().clickable { onStart() }) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text(tr("continue"), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(tr("home_subtitle"), color = Color.White.copy(alpha = .92f), fontSize = 15.sp)
                    Button(onClick = onStart, colors = ButtonDefaults.buttonColors(containerColor = SurfaceRaised, contentColor = Ink)) {
                        Text(tr("start"))
                    }
                }
            }
        }
        item { HomeCard(tr("alphabet"), tr("alphabet_subtitle"), onAlphabet) }
        item { HomeCard(tr("lessons"), tr("lessons_subtitle"), onLessons) }
        item { HomeCard(tr("review"), tr("review_subtitle"), onReview) }
    }
}

@Composable
private fun HomeMetricCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, color = Blue, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 12.sp, maxLines = 1)
        }
    }
}

@Composable
private fun DailyWordCard(latin: String, cyrillic: String, russian: String, cyrillicMode: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(tr("daily_word"), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(if (cyrillicMode) cyrillic else latin, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(russian, color = Blue, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun HomeCard(title: String, subtitle: String, action: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { action() }, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text(subtitle, color = Muted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun DictionaryScreen(cyrillicMode: Boolean) {
    var query by remember { mutableStateOf("") }
    var learningRussian by remember { mutableStateOf(false) }
    var showingReview by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val words = remember { DictionaryRepository.load(context).map { Triple(it.latin, it.cyrillic, it.russian) } }
    val reviewWords = remember { LearningProgressStore.reviewedWords(context).mapNotNull { entry ->
        val parts = entry.split("|||", limit = 2)
        if (parts.size == 2) parts[0] to parts[1] else null
    } }
    var selectedCategory by remember { mutableStateOf("all") }
    val dictionaryCategories = listOf("all", "numbers", "questions", "greetings", "daily", "family", "food", "travel", "time", "work")
    val filtered = words.filter { (latin, cyr, ru) ->
        val matchesQuery = query.isBlank() || latin.contains(query, true) || cyr.contains(query, true) || ru.contains(query, true)
        val matchesCategory = selectedCategory == "all" || dictionaryCategory(ru) == selectedCategory
        matchesQuery && matchesCategory
    }
    val filteredReview = reviewWords.filter { (prompt, answer) ->
        query.isBlank() || prompt.contains(query, true) || answer.contains(query, true)
    }
    Column(Modifier.fillMaxSize()) {
        PageHeader(tr("dictionary"), "${words.size} ${tr("words")} · ${tr("two_directions")}", top = 18)
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !showingReview, onClick = { showingReview = false }, label = { Text(tr("all_words")) })
            FilterChip(selected = showingReview, onClick = { showingReview = true }, label = { Text("${tr("review")} (${reviewWords.size})") })
        }
        if (!showingReview) Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dictionaryCategories.forEach { category ->
                FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category },
                    label = { Text(tr("cat_$category"), maxLines = 1) })
            }
        }
        if (!showingReview) Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = !learningRussian, onClick = { learningRussian = false }, label = { Text(tr("learn_serbian_mode")) })
            FilterChip(selected = learningRussian, onClick = { learningRussian = true }, label = { Text(tr("learn_russian_mode")) })
        }
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth()
                .background(Surface, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = Muted)
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 16.sp),
                decorationBox = { inner ->
                    if (query.isEmpty()) Text(tr("search"), color = Muted, fontSize = 16.sp)
                    inner()
                }
            )
            if (query.isNotEmpty()) Text(tr("clear"), color = Blue, modifier = Modifier.clickable { query = "" })
        }
        if (!showingReview) Text(
            if (learningRussian) tr("russian_to_serbian") else tr("serbian_to_russian"),
            color = Muted, fontSize = 14.sp,
            modifier = Modifier.padding(start = 22.dp, top = 12.dp, bottom = 8.dp)
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (showingReview) {
                items(filteredReview) { (prompt, answer) ->
                    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(prompt, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(answer, color = Blue, fontSize = 15.sp)
                        }
                    }
                }
            } else items(filtered) { (latin, cyr, ru) ->
                val pronunciation = serbianPronunciation(latin)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            if (learningRussian) {
                                Text("🇷🇺  ${ru.substringBefore(';').trim()}", color = Ink,
                                    fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
                                Text("🇷🇸  ${if (cyrillicMode) cyr else latin}", color = Ink, fontSize = 17.sp)
                            } else {
                                Text("🇷🇸  ${if (cyrillicMode) cyr else latin}", color = Ink,
                                    fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                                Text("🇷🇺  ${ru.substringBefore(';').trim()}", color = Ink, fontSize = 17.sp)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(tr("pronounced"), color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("[$pronunciation]", color = Blue, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            if (if (showingReview) filteredReview.isEmpty() else filtered.isEmpty()) item {
                Text(if (showingReview) tr("review_empty") else tr("no_results"), color = Muted, modifier = Modifier.padding(20.dp))
            }
        }
    }
}

private fun dictionaryCategory(value: String): String {
    val v = value.lowercase()
    return when {
        Regex("""\b(ноль|один|одна|одно|два|две|три|четыре|пять|шесть|семь|восемь|девять|десять|сто|тысяча|первый|второй|третий)\b""").containsMatchIn(v) -> "numbers"
        Regex("""\b(кто|что|где|куда|откуда|когда|почему|зачем|как|сколько|какой|какая|какое|которые|ли)\b""").containsMatchIn(v) || v.contains("?") -> "questions"
        Regex("""\b(привет|здравств|добрый день|доброе утро|спасибо|пожалуйста|извините|простите|поздрав|до свидания|пока|здравствуйте)\b""").containsMatchIn(v) -> "greetings"
        Regex("""\b(мама|папа|мать|отец|сын|дочь|брат|сестра|семья|муж|жена|бабуш|дедуш)\b""").containsMatchIn(v) -> "family"
        Regex("""\b(хлеб|вода|молоко|кофе|чай|мясо|рыба|сыр|суп|еда|пить|есть|завтрак|обед|ужин|ресторан|вкусн)\b""").containsMatchIn(v) -> "food"
        Regex("""\b(автобус|поезд|машин|автомобил|улиц|дорог|билет|вокзал|аэропорт|ехать|ехать|такси|транспорт)\b""").containsMatchIn(v) -> "travel"
        Regex("""\b(час|минута|секунд|день|недел|месяц|год|сегодня|завтра|вчера|утро|вечер|ночь|время)\b""").containsMatchIn(v) -> "time"
        Regex("""\b(работ|офис|професс|зарплат|деньг|цена|купить|продать|магазин|оплат|стоим)\b""").containsMatchIn(v) -> "work"
        else -> "daily"
    }
}

private fun phraseGroup(title: String): String {
    val t = title.lowercase()
    return when {
        t.contains("знаком") -> "communication"
        t.contains("семь") -> "family"
        t.contains("дом") || t.contains("квартир") -> "home"
        t.contains("город") || t.contains("транспорт") -> "city"
        t.contains("покуп") || t.contains("услуг") || t.contains("сервис") -> "shopping"
        t.contains("досуг") -> "leisure"
        t.contains("ед") || t.contains("пищ") -> "food"
        t.contains("путеше") -> "travel"
        t.contains("здоров") -> "health"
        t.contains("ден") || t.contains("офис") -> "work"
        else -> "culture"
    }
}

private fun serbianPronunciation(value: String): String {
    val rules = listOf(
        "dž" to "дж", "lj" to "ль", "nj" to "нь",
        "č" to "ч", "ć" to "чь", "š" to "ш", "ž" to "ж",
        "đ" to "дж", "c" to "ц", "j" to "й", "h" to "х"
    )
    var result = value.lowercase()
    rules.forEach { (from, to) -> result = result.replace(from, to) }
    val basic = mapOf(
        'a' to 'а', 'b' to 'б', 'v' to 'в', 'g' to 'г', 'd' to 'д',
        'e' to 'э', 'z' to 'з', 'i' to 'и', 'k' to 'к', 'l' to 'л',
        'm' to 'м', 'n' to 'н', 'o' to 'о', 'p' to 'п', 'r' to 'р',
        's' to 'с', 't' to 'т', 'u' to 'у', 'f' to 'ф'
    )
    return buildString {
        result.forEach { append(basic[it] ?: it) }
    }
}

@Composable
private fun PhrasebookScreen() {
    val context = LocalContext.current
    var topics by remember { mutableStateOf(emptyList<com.serbianapp.data.PhraseTopic>()) }
    var expanded by remember { mutableIntStateOf(-1) }
    var selectedCategory by remember { mutableStateOf("all") }
    val phraseCategories = listOf("all", "communication", "family", "home", "city", "shopping", "leisure", "food", "travel", "health", "work", "culture")
    val visibleTopics = topics.filter { selectedCategory == "all" || phraseGroup(it.title) == selectedCategory }
    LaunchedEffect(Unit) { topics = PhrasebookRepository.load(context) }
    Column(Modifier.fillMaxSize()) {
        PageHeader(tr("phrasebook"), tr("phrasebook_subtitle"), top = 38)
        if (topics.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            phraseCategories.forEach { category ->
                FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category },
                    label = { Text(tr("phrase_$category"), maxLines = 1) })
            }
        }
        if (topics.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Blue)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(visibleTopics.size) { index ->
                    val topic = visibleTopics[index]
                    Card(colors = CardDefaults.cardColors(containerColor = Surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().clickable { expanded = if (expanded == index) -1 else index }) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(topic.title, color = Ink, fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp, modifier = Modifier.weight(1f))
                                Text("${topic.entries.size} ${tr("phrases_count")}", color = Muted, fontSize = 12.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(if (expanded == index) "−" else "+", color = Blue, fontSize = 22.sp)
                            }
                            if (expanded == index) {
                                topic.entries.forEach { phrase ->
                                    HorizontalDivider(color = Page)
                                    Text(phrase.serbian, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    Text(phrase.latin, color = Blue, fontSize = 14.sp)
                                    Text(phrase.russian, color = Muted, fontSize = 14.sp)
                                }
                                if (topic.entries.isEmpty()) Text(tr("empty_topic"), color = Muted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(selectedLanguage: UiLanguage, onLanguageChange: (UiLanguage) -> Unit) {
    var languageMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val totalTests = LearningProgressStore.totalTests(context)
    val correct = LearningProgressStore.totalCorrect(context)
    val wrong = LearningProgressStore.totalWrong(context)
    val answered = correct + wrong
    val accuracy = if (answered == 0) 0 else correct * 100 / answered
    val reviewed = LearningProgressStore.reviewedWords(context).size
    val streak = LearningProgressStore.streakDays(context)
    val level = LearningProgressStore.unlockedLevel(context)
    val lastScore = LearningProgressStore.lastScore(context)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageHeader(tr("profile"), tr("progress"), top = 46) }
        item {
            Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("language"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Box {
                        OutlinedButton(onClick = { languageMenu = true }) { Text("${selectedLanguage.flag}  ${selectedLanguage.nativeName}") }
                        DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                            UiLanguage.values().forEach { option ->
                                DropdownMenuItem(text = { Text("${option.flag}  ${option.nativeName}") }, onClick = { onLanguageChange(option); languageMenu = false })
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr("my_progress"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(if (totalTests == 0) tr("progress_empty") else tr("stats_keep_going"), color = Muted)
                }
            }
        }
        item { Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(totalTests.toString(), tr("tests_completed"), Modifier.weight(1f))
            StatCard("$accuracy%", tr("accuracy"), Modifier.weight(1f))
        } }
        item { Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(correct.toString(), tr("correct_answers"), Modifier.weight(1f))
            StatCard(wrong.toString(), tr("mistakes"), Modifier.weight(1f))
        } }
        item { Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(reviewed.toString(), tr("reviewed_words"), Modifier.weight(1f))
            StatCard(streak.toString(), tr("days_streak"), Modifier.weight(1f))
        } }
        item {
            Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("learning_details"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("${tr("current_level")}: ${listOf(tr("beginner"), tr("basic"), tr("intermediate"), tr("advanced"), tr("pro"))[level.coerceIn(0, 4)]}", color = Muted)
                    Text("${tr("last_result")}: $lastScore/10", color = Muted)
                    LinearProgressIndicator(progress = { accuracy / 100f }, modifier = Modifier.fillMaxWidth(), color = Blue, trackColor = Page)
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(value, color = Blue, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun AlphabetScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 24.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = tr("back")) }
            Column {
                Text(tr("alphabet_title"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(tr("alphabet_count"), color = Muted, fontSize = 13.sp)
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SerbianAlphabet.letters) { letter ->
                Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(letter.latin, color = Blue, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(54.dp))
                        Text(letter.cyrillic, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(54.dp))
                        Column(Modifier.weight(1f)) {
                            Text(letter.exampleLatin + " · " + letter.exampleCyrillic, color = Ink, fontWeight = FontWeight.Medium)
                            Text(letter.exampleRussian + " · " + letter.pronunciationRu, color = Muted, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageHeader(tr("lessons"), tr("lessons_start"), top = 38)
        Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth().clickable { }, colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("first_words"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(tr("lesson_intro"), color = Muted)
                Text(tr("lesson_soon"), color = Blue, fontWeight = FontWeight.SemiBold)
            }
        }
        TextButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp)) { Text(tr("back")) }
    }
}

@Composable
private fun ReviewScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val reviewItems = LearningProgressStore.reviewedWords(context).mapNotNull { entry ->
        val parts = entry.split("|||", limit = 2)
        if (parts.size == 2) parts[0] to parts[1] else null
    }
    val wrongItems = LearningProgressStore.wrongQuestions(context)
    var showMistakes by remember { mutableStateOf(false) }
    val visibleItems = if (showMistakes) reviewItems.filter { it.first in wrongItems } else reviewItems
    Column(Modifier.fillMaxSize()) {
        PageHeader(tr("review_title"), "${reviewItems.size} ${tr("reviewed_words")}", top = 24)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = !showMistakes, onClick = { showMistakes = false }, label = { Text(tr("all_words")) })
            FilterChip(selected = showMistakes, onClick = { showMistakes = true }, label = { Text("${tr("mistakes")} (${wrongItems.size})") })
        }
        if (visibleItems.isEmpty()) {
            Card(
                Modifier.padding(20.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("nothing_review"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("review_empty"), color = Muted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(visibleItems) { (prompt, answer) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(prompt, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(answer, color = Blue, fontSize = 15.sp)
                            if (prompt in wrongItems) Text(tr("mistakes"), color = Color(0xFFE34B4B), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        TextButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp)) { Text(tr("back")) }
    }
}
