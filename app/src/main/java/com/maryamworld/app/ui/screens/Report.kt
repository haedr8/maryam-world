package com.maryamworld.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.content.Content
import com.maryamworld.app.data.Child
import com.maryamworld.app.data.DayStat
import com.maryamworld.app.data.Mastery
import com.maryamworld.app.data.Progress
import com.maryamworld.app.ui.components.Card
import com.maryamworld.app.ui.theme.C
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Numbers behind the parent report. Pure Kotlin – covered by unit tests. */
class ReportData(private val progress: List<Progress>, days: List<DayStat>, today: Calendar = Calendar.getInstance()) {
    private val by = progress.associateBy { it.skill }
    private fun p(k: String) = by[k]
    private fun learned(keys: List<String>) = keys.count { Mastery.learned(p(it)) }
    private fun accuracy(prefix: String): Int? {
        val rows = progress.filter { it.skill.startsWith(prefix) }
        val c = rows.sumOf { it.correct }; val w = rows.sumOf { it.wrong }
        return if (c + w == 0) null else c * 100 / (c + w)
    }

    data class Row(val label: String, val value: Int, val total: Int, val color: Color) {
        val pct get() = if (total == 0) 0 else value * 100 / total
    }

    val arLetters = Row("الحروف التي تعرّف عليها", learned(Content.arLetters.map { "ar:${it.char}" }), 28, C.Blue)
    val arMastered = Content.arLetters.count { Mastery.mastered(p("ar:${it.char}")) }
    val arNotYet = Content.arLetters.filter { !Mastery.mastered(p("ar:${it.char}")) }.map { it.char }
    val arWords = Row("كلمات عربية", progress.count { it.skill.startsWith("wordAr:") && it.correct > 0 }, Content.animals.all.size + Content.home.all.size + Content.plants.all.size, C.Coral)
    val arRecognition = accuracy("ar:")
    val arWriting = Row("حروف كتبها بإصبعه", Content.arLetters.count { (p("arWrite:${it.char}")?.correct ?: 0) > 0 }, 28, C.Plum)

    val enLetters = Row("Letters", learned(Content.enLetters.map { "en:${it.char}" }), 26, C.Sky)
    val enWords = Row("English words", progress.count { it.skill.startsWith("wordEn:") && it.correct > 0 }, Content.animals.all.size + Content.home.all.size + Content.plants.all.size, C.Sky)
    val enListening = accuracy("wordEn:")
    val enCase = accuracy("enCase:")

    val numbers = Row("الأرقام", (1..20).count { Mastery.learned(p("num:$it")) }, 20, C.Mint)
    val counting = accuracy("math:count")
    val adding = accuracy("math:add")
    val subtracting = accuracy("math:sub")
    val multiplying = accuracy("math:mul")
    val mathMistakes = listOf("math:count" to "العد", "math:add" to "الجمع", "math:sub" to "الطرح", "math:compare" to "المقارنة", "math:mul" to "الضرب", "math:order" to "ترتيب الأرقام")
        .filter { (k, _) -> p(k)?.let { Mastery.needsReview(it) } == true }.map { it.second }

    val animals = Row("الحيوانات", learned(Content.animals.all.map { "item:${it.id}" }), Content.animals.all.size, C.Sun)
    val objects = Row("الأشياء حولنا", learned(Content.home.all.map { "item:${it.id}" }), Content.home.all.size, C.Coral)
    val plants = Row("النباتات والألوان", learned(Content.plants.all.map { "item:${it.id}" }), Content.plants.all.size, C.Mint)
    val stories = Row("القصص المكتملة", Content.stories.count { p("story:${it.id}") != null }, Content.stories.size, C.Plum)

    val manners = Row("مواقف الآداب", Content.manners.indices.count { (p("manner:$it")?.correct ?: 0) > 0 }, Content.manners.size, C.Sun)
    val phrases = Row("كلمات جميلة", learned(Content.phrases.all.map { "item:${it.id}" }), Content.phrases.all.size, C.Coral)
    val help = Row("مهام ساعد ماما", Content.tasks.count { p("help:${it.id}") != null }, Content.tasks.size, C.Mint)
    val games = progress.filter { it.skill.startsWith("lesson:") }.sumOf { it.correct }

    val sections = listOf(arLetters, enLetters, numbers, animals, objects, plants, manners, stories)
    val overall = sections.sumOf { it.pct } / sections.size
    val totalCorrect = progress.sumOf { it.correct }
    val totalWrong = progress.sumOf { it.wrong }
    val lessons = days.sumOf { it.lessons }

    /** Skills to review: wrong at least twice and not more right than wrong. */
    val review: List<String> = progress.filter { Mastery.needsReview(it) }.map { readable(it.skill) }.distinct().take(10)

    /** Correct answers for each of the last 7 days (oldest first). */
    val last7: List<Pair<String, Int>>
    val thisWeek: Int
    val lastWeek: Int
    init {
        val f = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val byDay = days.associateBy { it.day }
        fun dayOffset(n: Int) = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -n) }
        val names = listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
        last7 = (6 downTo 0).map { n -> val c = dayOffset(n); names[c.get(Calendar.DAY_OF_WEEK) - 1] to (byDay[f.format(c.time)]?.correct ?: 0) }
        thisWeek = (0..6).sumOf { byDay[f.format(dayOffset(it).time)]?.correct ?: 0 }
        lastWeek = (7..13).sumOf { byDay[f.format(dayOffset(it).time)]?.correct ?: 0 }
    }

    /** One plain sentence for the parent: what goes well, what needs practice. */
    fun suggestion(child: Child): String {
        val started = sections.filter { it.value > 0 }
        if (started.isEmpty()) return "لم يبدأ ${child.name} التعلّم بعد في هذا الملف. ابدأوا بحديقة الحيوانات، فهي الأسهل."
        val best = sections.maxBy { it.pct }
        val weak = sections.filter { it != best }.minBy { it.pct }
        val g = child.isGirl
        val base = "${child.name} ${if (g) "أصبحت جيدة" else "أصبح جيداً"} في «${best.label}»، ${if (g) "وتحتاج" else "ويحتاج"} إلى مزيد من التدريب على «${weak.label}»."
        return if (mathMistakes.isNotEmpty()) "$base وفي الرياضيات: راجعوا ${mathMistakes.joinToString("، ")}." else base
    }

    companion object {
        fun readable(skill: String): String {
            val (k, v) = skill.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
            val item = (Content.animals.all + Content.home.all + Content.plants.all).firstOrNull { it.id == v }?.ar
            return when (k) {
                "ar" -> "حرف $v"; "en" -> "Letter $v"; "arWrite" -> "كتابة $v"; "enWrite" -> "كتابة $v"; "enCase" -> "$v / ${v.lowercase()}"
                "wordAr", "wordEn", "item" -> item ?: v
                "math" -> mapOf("count" to "العد", "add" to "الجمع", "sub" to "الطرح", "compare" to "المقارنة", "mul" to "الضرب", "order" to "ترتيب الأرقام")[v] ?: v
                "manner" -> "موقف: " + (Content.manners.getOrNull(v.toIntOrNull() ?: -1)?.right ?: v)
                "shape" -> "الأشكال"
                "spell" -> "تهجئة $v"
                else -> v
            }
        }
    }
}

@Composable
private fun Bar(r: ReportData.Row) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(r.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(150.dp))
        Box(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF1EBE0))) {
            Box(Modifier.fillMaxWidth(r.pct / 100f).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(r.color))
        }
        Text("${r.value}/${r.total}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Level(label: String, pct: Int?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(
            when { pct == null -> "لم يُجرَّب بعد"; pct >= 80 -> "ممتاز ($pct٪)"; pct >= 60 -> "جيد ($pct٪)"; else -> "يحتاج تدريباً ($pct٪)" },
            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
            color = when { pct == null -> C.Soft; pct >= 80 -> C.Mint; pct >= 60 -> C.Blue; else -> C.Peach },
        )
    }
}

@Composable
private fun Section(title: String, modifier: Modifier, content: @Composable () -> Unit) {
    Card(modifier) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, style = MaterialTheme.typography.titleLarge); content() } }
}

/** The parent's progress report for one child. */
@Composable
fun ProgressReport(child: Child, progress: List<Progress>, days: List<DayStat>, modifier: Modifier) {
    val r = ReportData(progress, days)
    Section("📈 تقرير تطوّر ${child.name}", modifier.testTag("report")) {
        Text("التقدم الإجمالي: ${r.overall}٪  ·  ★ ${child.stars}", style = MaterialTheme.typography.titleMedium, color = C.Blue)
        Text("دروس مكتملة: ${r.lessons}  ·  إجابات صحيحة: ${r.totalCorrect}  ·  تحتاج تكراراً: ${r.totalWrong}", style = MaterialTheme.typography.bodyMedium)
        r.sections.forEach { Bar(it) }
        Text(r.suggestion(child), style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(C.Mint.copy(alpha = .15f)).padding(12.dp).testTag("suggestion"))
    }
    Section("🔤 اللغة العربية", modifier) {
        Bar(r.arLetters); Bar(r.arWriting); Bar(r.arWords)
        Level("تمييز الحروف", r.arRecognition)
        Text("أتقن ${r.arMastered} من 28 حرفاً." + if (r.arNotYet.isNotEmpty() && r.arMastered > 0) " لم يتقن بعد: ${r.arNotYet.take(12).joinToString(" ")}" else "", style = MaterialTheme.typography.bodyMedium)
    }
    Section("🔠 English", modifier) {
        Bar(r.enLetters); Bar(r.enWords)
        Level("الاستماع والنطق", r.enListening)
        Level("الحرف الكبير والصغير", r.enCase)
    }
    Section("🔢 الأرقام والرياضيات", modifier) {
        Bar(r.numbers)
        Level("العد", r.counting); Level("الجمع", r.adding); Level("الطرح", r.subtracting); Level("جدول الضرب", r.multiplying)
        if (r.mathMistakes.isNotEmpty()) Text("أخطاء متكررة: ${r.mathMistakes.joinToString("، ")}", color = C.Peach, style = MaterialTheme.typography.bodyMedium)
    }
    Section("🌍 المعلومات العامة", modifier) { Bar(r.animals); Bar(r.objects); Bar(r.plants); Bar(r.stories) }
    Section("🤝 السلوكيات والعادات", modifier) {
        Bar(r.manners); Bar(r.phrases); Bar(r.help)
        Text("ألعاب ودروس أنجزها: ${r.games}", style = MaterialTheme.typography.bodyMedium)
    }
    Section("📅 آخر 7 أيام (إجابات صحيحة)", modifier) {
        val max = (r.last7.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
        Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
            r.last7.forEach { (d, v) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.fillMaxHeight()) {
                    Text("$v", fontSize = 12.sp, color = C.Soft)
                    Box(Modifier.width(22.dp).height((90f * v / max).dp.coerceAtLeast(3.dp)).clip(RoundedCornerShape(6.dp)).background(C.Blue))
                    Text(d, fontSize = 11.sp)
                }
            }
        }
        val diff = r.thisWeek - r.lastWeek
        Text(
            "هذا الأسبوع: ${r.thisWeek} · الأسبوع الماضي: ${r.lastWeek}" + when { r.lastWeek == 0 && r.thisWeek == 0 -> ""; diff > 0 -> " — تحسّن 👍"; diff < 0 -> " — أقل من قبل"; else -> " — مستقر" },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    if (r.review.isNotEmpty()) Section("🔁 يحتاج مراجعة", modifier) { Text(r.review.joinToString("، "), style = MaterialTheme.typography.bodyMedium) }
    Text("كثرة استخدام التطبيق لا تعني نجاحاً أكثر، ولا نقارن الطفل بغيره.", style = MaterialTheme.typography.bodySmall, modifier = modifier)
}
