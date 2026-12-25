package com.serbianapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class GrammarExample(val latin: String, val cyrillic: String, val russian: String)
private data class GrammarQuestion(val prompt: String, val options: List<String>, val answer: String, val note: String)
private data class GrammarLesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val rule: String,
    val examples: List<GrammarExample>,
    val question: GrammarQuestion
)

private val grammarLessons = listOf(
    GrammarLesson("alphabet", "1. Алфавит и чтение", "30 букв · две равноправные письменности",
        "В сербском 30 букв. Латиница и кириллица соответствуют друг другу почти один к одному. Каждая буква обычно передаёт один звук. Особые буквы: č — ч, ć — мягкое ч, š — ш, ž — ж, dž — дж, đ — мягкий звук, близкий к «дж». Буквы lj и nj обозначают по одному звуку. Ударение не нужно угадывать по русским правилам.",
        listOf(GrammarExample("čaj", "чај", "чай"), GrammarExample("škola", "школа", "школа"), GrammarExample("ljubav", "љубав", "любовь")),
        GrammarQuestion("Как читается слово «škola»?", listOf("скола", "школа", "щкола", "схола"), "школа", "Буква š передаёт звук «ш».")),
    GrammarLesson("vowels", "2. Гласные и произношение", "A, E, I, O, U · без русского аканья",
        "В сербском пять гласных: a, e, i, o, u. Они произносятся чётко и в безударном положении: a не превращается в «ы/а», а конечные звонкие согласные не оглушаются автоматически. Не добавляй русские редуцированные гласные и старайся произносить каждую написанную гласную.",
        listOf(GrammarExample("dan", "дан", "день"), GrammarExample("voda", "вода", "вода"), GrammarExample("grad", "град", "город")),
        GrammarQuestion("Сколько основных гласных в сербском?", listOf("5", "6", "7", "10"), "5", "Это a, e, i, o, u.")),
    GrammarLesson("pronouns", "3. Местоимения и глагол biti", "Кто я, кто ты и что это",
        "Личные местоимения: ja — я, ti — ты, on/ona/ono — он/она/оно, mi — мы, vi — вы, oni/one/ona — они. В настоящем времени глагол biti («быть») имеет формы sam, si, je, smo, ste, su. В разговоре местоимение часто опускают, потому что окончание уже показывает лицо. Отрицание: nisam, nisi, nije, nismo, niste, nisu.",
        listOf(GrammarExample("Ja sam iz Rusije.", "Ја сам из Русије.", "Я из России."), GrammarExample("Ona je ovde.", "Она је овде.", "Она здесь."), GrammarExample("Mi nismo kod kuće.", "Ми нисмо код куће.", "Мы не дома.")),
        GrammarQuestion("Выбери правильное: «Мы дома».", listOf("Mi je kod kuće.", "Mi smo kod kuće.", "Mi sam kod kuće.", "Mi su kod kuće."), "Mi smo kod kuće.", "С местоимением mi используется форма smo.")),
    GrammarLesson("gender", "4. Род и прилагательные", "Мужской, женский и средний род",
        "У существительных три рода. Часто слова на согласный — мужского рода, на -a — женского, на -o/-e — среднего, но есть исключения, поэтому род лучше учить вместе со словом. Прилагательное согласуется с существительным в роде и числе: dobar dan, dobra knjiga, dobro jutro. Это полезная закономерность, а не правило без исключений.",
        listOf(GrammarExample("dobar prijatelj", "добар пријатељ", "хороший друг"), GrammarExample("dobra kafa", "добра кафа", "хороший кофе"), GrammarExample("dobro jutro", "добро јутро", "доброе утро")),
        GrammarQuestion("Как правильно сказать «доброе утро»?", listOf("dobar jutro", "dobra jutro", "dobro jutro", "dobri jutro"), "dobro jutro", "Jutro — среднего рода, поэтому dobro.")),
    GrammarLesson("present", "5. Настоящее время", "Как изменяются обычные глаголы",
        "Глагол меняется по лицам и числам. Например, raditi — работать: ja radim, ti radiš, on/ona radi, mi radimo, vi radite, oni rade. Учить глагол удобно вместе с формой «я»: raditi — radim. У глаголов разных типов окончания отличаются; не подставляй одно окончание ко всем словам.",
        listOf(GrammarExample("Radim danas.", "Радим данас.", "Я сегодня работаю."), GrammarExample("Šta radiš?", "Шта радиш?", "Что ты делаешь?"), GrammarExample("Oni rade ovde.", "Они раде овде.", "Они работают здесь.")),
        GrammarQuestion("Выбери форму «ты работаешь».", listOf("radim", "radiš", "radi", "radimo"), "radiš", "Для ti используется окончание -š в форме radiš.")),
    GrammarLesson("have", "6. Глагол imati и винительный падеж", "Иметь что-то и называть объект",
        "Imati означает «иметь». Формы: imam, imaš, ima, imamo, imate, imaju. Для прямого объекта обычно используется винительный падеж (аккузатив). У многих неодушевлённых существительных мужского рода форма совпадает с именительным, а у одушевлённых мужского рода часто появляется -a: imam telefon, imam brata. Формы женского рода на -a обычно меняются на -u: imam knjigu.",
        listOf(GrammarExample("Imam telefon.", "Имам телефон.", "У меня есть телефон."), GrammarExample("Imam knjigu.", "Имам књигу.", "У меня есть книга."), GrammarExample("Imam brata.", "Имам брата.", "У меня есть брат.")),
        GrammarQuestion("Как будет «У меня есть книга»?", listOf("Imam knjiga.", "Imam knjigu.", "Imam knjige.", "Imam knjigo."), "Imam knjigu.", "Винительный падеж слова knjiga — knjigu.")),
    GrammarLesson("genitive", "7. Родительный падеж и числа", "Нет кого/чего, количество и принадлежность",
        "Родительный падеж (генитив) часто используется после nema («нет»), после некоторых предлогов и для обозначения количества. Примеры: nema vode — нет воды; čaša vode — стакан воды. После числительных правила зависят от числа и формы существительного: один обычно согласуется с существительным, а два, три и четыре требуют особых форм. Числа лучше учить вместе с примерами.",
        listOf(GrammarExample("Nema vode.", "Нема воде.", "Нет воды."), GrammarExample("Čaša vode.", "Чаша воде.", "Стакан воды."), GrammarExample("Imam dva brata.", "Имам два брата.", "У меня два брата.")),
        GrammarQuestion("Как сказать «нет воды»?", listOf("nema voda", "nema vode", "nema vodu", "nema vodi"), "nema vode", "После nema здесь употребляется родительный падеж: vode.")),
    GrammarLesson("pronoun-cases", "8. Местоимения в падежах", "Меня, мне, тебя и тебе",
        "Личные местоимения меняются по падежам. Винительный: mene/me — меня, tebe/te — тебя, njega/ga — его, nju/je — её. Дательный: meni/mi — мне, tebi/ti — тебе, njemu/mu — ему, njoj/joj — ей. Краткие формы me, te, ga, je, mi, ti часто стоят рядом с глаголом: Vidiš me? — Ты меня видишь? Daj mi — дай мне.",
        listOf(GrammarExample("Vidiš me.", "Видиш ме.", "Ты меня видишь."), GrammarExample("Daj mi vodu.", "Дај ми воду.", "Дай мне воды."), GrammarExample("Zovem ga.", "Зовем га.", "Я ему звоню / зову его.")),
        GrammarQuestion("Как сказать «Дай мне»?", listOf("Daj me", "Daj mi", "Daj ja", "Daj moj"), "Daj mi", "Краткая дательная форма «мне» — mi.")),
    GrammarLesson("da-time", "9. Конструкция da + глагол", "Хочу, чтобы… · могу, чтобы…",
        "После многих глаголов желания, просьбы, необходимости и возможности используется da + форма настоящего времени: želim da učim — хочу учиться; mogu da dođem — могу прийти; treba da radim — нужно работать. Вопрос о времени: Koliko je sati? — Который час? U koliko sati? — Во сколько?",
        listOf(GrammarExample("Želim da učim.", "Желим да учим.", "Я хочу учиться."), GrammarExample("Mogu da dođem.", "Могу да дођем.", "Я могу прийти."), GrammarExample("Treba da radim.", "Треба да радим.", "Мне нужно работать.")),
        GrammarQuestion("Что обычно ставят после želim в значении «хочу сделать»?", listOf("da + настоящее время", "инфинитив на -ть", "только прошедшее время", "родительный падеж"), "da + настоящее время", "Типичная конструкция: želim da + настоящее время.")),
    GrammarLesson("past-future", "10. Прошедшее, будущее и вид", "Что произошло и что произойдёт",
        "Прошедшее время обычно строится с формой глагола biti и причастной формой на -o/-la/-lo: radio sam — я работал, radila je — она работала. Форма зависит от рода говорящего/подлежащего. Будущее часто образуется с ću, ćeš, će… и инфинитивом или конструкцией da: radiću / ću raditi — буду работать. У многих глаголов есть видовая пара: делать процесс/повторять и сделать результат. Вид помогает показать, завершено ли действие.",
        listOf(GrammarExample("Radio sam juče.", "Радио сам јуче.", "Я работал вчера."), GrammarExample("Ona je učila.", "Она је учила.", "Она училась."), GrammarExample("Sutra ću raditi.", "Сутра ћу радити.", "Завтра я буду работать.")),
        GrammarQuestion("Как сказать «Я работал вчера» (говорит мужчина)?", listOf("Radila sam juče.", "Radio sam juče.", "Radiću juče.", "Radim juče."), "Radio sam juče.", "Для мужского рода используется форма radio sam.")),
)

@Composable
fun GrammarCourseScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("grammar_course", 0) }
    var completed by remember { mutableStateOf(prefs.getStringSet("completed", emptySet()) ?: emptySet()) }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var chosen by remember { mutableStateOf<String?>(null) }
    var checked by remember { mutableStateOf(false) }
    val doneCount = completed.size.coerceAtMost(grammarLessons.size)

    Column(Modifier.fillMaxSize().background(Color(0xFF101B17))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("Грамматика сербского", color = Color(0xFFE7F0EA), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Короткие уроки с примерами и практикой", color = Color(0xFF9DB0A5), fontSize = 13.sp)
            }
            TextButton(onClick = onBack) { Text("Назад", color = Color(0xFF78CDBA)) }
        }
        Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Пройдено уроков", color = Color(0xFF9DB0A5), fontSize = 12.sp)
                Text("$doneCount / ${grammarLessons.size}", color = Color(0xFF78CDBA), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            LinearProgressIndicator(progress = { doneCount.toFloat() / grammarLessons.size }, modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF78CDBA), trackColor = Color(0xFF34483F))
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(grammarLessons, key = { it.id }) { lesson ->
                val isOpen = expandedId == lesson.id
                Card(
                    Modifier.fillMaxWidth().clickable {
                        expandedId = if (isOpen) null else lesson.id
                        chosen = null
                        checked = false
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isOpen) Color(0xFF24372F) else Color(0xFF1B2A24))
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(lesson.title, color = Color(0xFFE7F0EA), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(lesson.subtitle, color = Color(0xFF9DB0A5), fontSize = 12.sp)
                            }
                            if (lesson.id in completed) Text("✓", color = Color(0xFF65D6A5), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        if (isOpen) {
                            HorizontalDivider(color = Color(0xFF3A5148))
                            Text("ПРАВИЛО", color = Color(0xFF78CDBA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(lesson.rule, color = Color(0xFFE7F0EA), fontSize = 14.sp, lineHeight = 21.sp)
                            Text("ПРИМЕРЫ", color = Color(0xFF78CDBA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            lesson.examples.forEach { example ->
                                Column(Modifier.fillMaxWidth().background(Color(0xFF18251F), RoundedCornerShape(12.dp)).padding(12.dp)) {
                                    Text(example.latin, color = Color(0xFFE7F0EA), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    Text(example.cyrillic, color = Color(0xFF78CDBA), fontSize = 13.sp)
                                    Text(example.russian, color = Color(0xFFB8C8BE), fontSize = 13.sp)
                                }
                            }
                            Text("ПРОВЕРЬ СЕБЯ", color = Color(0xFF78CDBA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(lesson.question.prompt, color = Color(0xFFE7F0EA), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            lesson.question.options.forEach { option ->
                                val bg = when {
                                    checked && option == lesson.question.answer -> Color(0xFF1F4337)
                                    checked && option == chosen -> Color(0xFF4B2C2C)
                                    chosen == option -> Color(0xFF294B42)
                                    else -> Color(0xFF18251F)
                                }
                                Surface(
                                    Modifier.fillMaxWidth().clickable(enabled = !checked) { chosen = option },
                                    color = bg, shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(option, Modifier.padding(13.dp), color = Color(0xFFE7F0EA), fontSize = 14.sp)
                                }
                            }
                            if (checked) {
                                if (chosen != lesson.question.answer) {
                                    Text("Правильный ответ: ${lesson.question.answer}", color = Color(0xFF65D6A5), fontSize = 12.sp)
                                }
                                Text(lesson.question.note, color = if (chosen == lesson.question.answer) Color(0xFF65D6A5) else Color(0xFFFF8585), fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    checked = true
                                    if (chosen == lesson.question.answer) {
                                        completed = completed + lesson.id
                                        prefs.edit().putStringSet("completed", completed).apply()
                                    }
                                },
                                enabled = chosen != null && !checked,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF78CDBA), contentColor = Color(0xFF102019))
                            ) { Text("Проверить ответ", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }
}
