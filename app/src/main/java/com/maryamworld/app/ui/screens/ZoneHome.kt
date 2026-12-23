package com.maryamworld.app.ui.screens

import androidx.compose.foundation.background
import com.maryamworld.app.ui.components.soft
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.Screen
import com.maryamworld.app.Zone
import com.maryamworld.app.content.Content
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.Child
import com.maryamworld.app.data.Progress
import com.maryamworld.app.games.QuizKind
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.components.squish
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.theme.C

data class Activity(val id: String, val title: String, val subtitle: String, val img: String, val screen: Screen, val lockedText: String? = null)

/** Lesson key recorded when a quiz lesson is finished (one per level). */
/** The progress record a finished activity writes, so its "done" badge can light up. */
fun doneSkillOf(a: Activity): String = when (val s = a.screen) {
    is Screen.Quiz -> lessonKey(s.kind, s.level)
    Screen.Memory -> "lesson:MEMORY"
    Screen.SpotDiff -> "lesson:SPOTDIFF"
    Screen.MovingLetters -> "lesson:MOVING_LETTERS"
    Screen.Draw -> "lesson:DRAW"
    Screen.Reading -> "lesson:READ_4"
    is Screen.TapOrder -> if (s.numbers) "lesson:ORDER_NUMBERS" else "lesson:SPELL"
    is Screen.Drag -> "help:${s.taskId}"
    is Screen.StoryPage -> "story:${s.storyId}"
    else -> "lesson:${a.id}"
}

fun lessonKey(kind: QuizKind, level: Int) = "lesson:${kind.name}" + if (level > 1) "_L$level" else ""

private val levelNames = listOf("", "سهل", "متوسط", "متقدم")

/**
 * Activities of an area, adapted to the child's age. Harder levels open only after
 * the easier level was finished twice (the parent can open everything).
 */
fun activitiesFor(zone: Zone, child: Child, progress: List<Progress>, unlockAll: Boolean): List<Activity> {
    val age = child.age
    val small = age == AgeGroup.A2_3
    fun done(key: String) = progress.firstOrNull { it.skill == key }?.correct ?: 0
    fun quiz(kind: QuizKind, img: String, sub: String = "") = Activity(kind.name, kind.title, sub, img, Screen.Quiz(kind))
    fun levels(kind: QuizKind, img: String, max: Int): List<Activity> = (1..max).map { lv ->
        val open = unlockAll || lv == 1 || done(lessonKey(kind, lv - 1)) >= 2
        Activity("${kind.name}_$lv", "${kind.title} – ${levelNames[lv]}", if (open) "المستوى ${levelNames[lv]}" else "", img,
            Screen.Quiz(kind, lv), if (open) null else "أكمل مستوى «${levelNames[lv - 1]}» مرتين أولاً")
    }
    return when (zone.id) {
        "kinder" -> com.maryamworld.app.content.Kinder.run {
            fun part(id: String, sub: String, img: String) = Activity("kg_$id", titles.getValue(id), sub, img, Screen.Kinder(id))
            listOf(
                part("morning", "نرتّب خطوات الصبح", "sunrise"), part("bag", "شنو ناخذ ويانا؟", "kg_bag"), part("count", "نعدّ الأيام لأول يوم", "kg_calendar"),
                part("door", "نودّع أهلنا وندخل", "kg_house"), part("circle", "ست نور، اليوم، والجو", NOUR), part("corners", "رسم، قصص، حروف وألعاب", "blocks"),
                part("meal", "نغسل إيدينا وناكل", "kg_lunch"), part("self", "شنو نسوي إذا…؟", "kg_bandage"),
                part("slide", "نصعد ونعدّ وننزل", "kg_slide"), part("bubbles", "طگ الفقاعات", "kg_bubble"), part("freeze", "نرگص ونصير تماثيل", "kg_drum"),
                Activity("song_kinder", "أنشودة الروضة", "أهلي يرجعون 🎵", "highfive", Screen.Song("kinder")),
                part("home", "رجعوا أهلنا!", "hug_heart"),
            )
        }
        "animals" -> listOfNotNull(
            Activity("book", "كتاب الحيوانات", "صور وأسماء وأصوات", "lion", Screen.BookGrid("animals")),
            quiz(QuizKind.WHERE_ANIMAL, "monkey", "اسمع واختر الحيوان"),
            if (!small) quiz(QuizKind.LISTEN_EN_ANIMAL, "elephant", "Listen and choose") else null,
            quiz(QuizKind.SHADOW, "giraffe", "لمن هذا الظل؟"),
            quiz(QuizKind.ANIMAL_SOUND, "lion", "اسمع الصوت واختر الحيوان"),
            if (!small) quiz(QuizKind.HABITAT, "fish", "البحر، المزرعة، الغابة، الصحراء") else null,
            Activity("memory", "لعبة الذاكرة", "ابحث عن الحيوانين المتشابهين", "rabbit", Screen.Memory),
        )
        "letters" -> listOfNotNull(
            Activity("ar", "الحروف العربية", "أ ب ت … مع الكتابة بالإصبع", "envelope", Screen.Letters("ar")),
            if (!small) Activity("reading", "طريق القراءة", "مقاطع ← كلمات ← جمل ← قصص أقرأها", "books", Screen.Reading) else null,
            if (!small) Activity("en", "English Letters", "A B C … Capital & small", "apple", Screen.Letters("en")) else null,
            quiz(QuizKind.PICK_AR_LETTER, "pencil", "اسمع واختر الحرف"),
            quiz(QuizKind.LETTER_SOUND, "bird", "بَ تَ ثَ … اسمع الصوت"),
            if (!small) quiz(QuizKind.HARAKA, "star", "بَ بِ بُ … فتحة كسرة ضمة") else null,
            if (!small) quiz(QuizKind.PICK_EN_LETTER, "books") else null,
            if (!small) quiz(QuizKind.MISSING_LETTER, "puzzle", "بأي حرف تبدأ الكلمة؟") else null,
            if (!small) quiz(QuizKind.CAPITAL_SMALL, "box", "A ↔ a") else null,
            if (!small) Activity("spell", "رتّب الحروف", "اكتب الكلمة بالحروف", "door", Screen.TapOrder(false)) else null,
            Activity("moving", "الحروف المتحركة", "اضغط على الحرف الصحيح", "balloon", Screen.MovingLetters),
        )
        "numbers" -> buildList {
            add(Activity("nums", "الأرقام", "١ ٢ ٣ … 1 2 3", "star", Screen.Numbers))
            add(quiz(QuizKind.COUNT, "apple", "كم تفاحة؟"))
            add(Activity("order", "رتّب الأرقام", "من الأصغر إلى الأكبر", "yoyo", Screen.TapOrder(true)))
            add(quiz(QuizKind.COMPARE, "orange", "أيهما أكبر؟"))
            if (!small) add(quiz(QuizKind.NUMBER_PATTERN, "yoyo", "٢، ٤، ٦، … ماذا بعد؟"))
            addAll(levels(QuizKind.ADD, "apple", if (small) 1 else 3))
            if (!small) addAll(levels(QuizKind.SUB, "banana", 3))
            if (age >= AgeGroup.A6_8) addAll(levels(QuizKind.MULTIPLY, "star", if (age == AgeGroup.A9_10) 3 else 2))
            if (age == AgeGroup.A9_10) addAll(levels(QuizKind.DIVIDE, "orange", 2))
        }
        "home" -> listOf(
            Activity("book", "أشياء حولنا", "البيت، المطبخ، المدرسة، الشارع، جسمي…", "door", Screen.BookGrid("home")),
            quiz(QuizKind.PICK_PICTURE, "key", "اختر الصورة الصحيحة"),
            quiz(QuizKind.SENSES, "eye", "نرى، نسمع، نشمّ، نتذوّق، نلمس"),
        )
        "plants" -> listOfNotNull(
            Activity("book", "حديقة النباتات", "فواكه، خضروات، زهور وألوان", "sunflower", Screen.BookGrid("plants")),
            quiz(QuizKind.COLORS, "crayon", "أين اللون؟"),
            quiz(QuizKind.SHAPES, "kite", "دائرة، مربع، مثلث…"),
        )
        "words" -> listOfNotNull(
            quiz(QuizKind.LISTEN_AR_WORD, "ear", "اسمع الكلمة واختر صورتها"),
            if (!small) quiz(QuizKind.LISTEN_EN_WORD, "bus", "Listen in English") else null,
            quiz(QuizKind.MATCH_NAME, "grapes", "ما اسم هذه الصورة؟"),
            if (!small) Activity("spell", "رتّب الحروف", "اكتب الكلمة", "cat", Screen.TapOrder(false)) else null,
        )
        "manners" -> listOf(
            Activity("phrases", "كلمات جميلة", "بسم الله، الحمد لله، شكراً…", "heart", Screen.BookGrid("phrases")),
            quiz(QuizKind.MANNERS, "soap", "ماذا نفعل؟"),
            Activity("stories", "قصص الأخلاق", "الصدق، التعاون، النظافة", "books", Screen.Stories),
        )
        "games" -> listOfNotNull(
            Activity("draw", "ارسم ولوّن", "لوحة رسم وصور للتلوين", "crayon", Screen.Draw),
            Activity("memory", "لعبة الذاكرة", "", "rabbit", Screen.Memory),
            Activity("spot", "اكتشف الاختلاف", "", "giraffe", Screen.SpotDiff),
            quiz(QuizKind.WHERE_ANIMAL, "monkey"),
            quiz(QuizKind.PICK_PICTURE, "key"),
            quiz(QuizKind.LISTEN_AR_WORD, "ear"),
            if (!small) quiz(QuizKind.LISTEN_EN_WORD, "bus") else null,
            quiz(QuizKind.MATCH_NAME, "grapes"),
            if (!small) quiz(QuizKind.MISSING_LETTER, "puzzle") else null,
            if (!small) Activity("spell", "رتّب الحروف", "", "door", Screen.TapOrder(false)) else null,
            Activity("order", "رتّب الأرقام", "", "yoyo", Screen.TapOrder(true)),
            quiz(QuizKind.COLORS, "crayon"),
            quiz(QuizKind.SHAPES, "kite"),
            quiz(QuizKind.ADD, "apple"),
            Activity("room", "رتّب غرفتك", "", "teddy", Screen.Drag("toys")),
            quiz(QuizKind.MANNERS, "soap"),
            Activity("moving", "الحروف المتحركة", "", "balloon", Screen.MovingLetters),
            quiz(QuizKind.SHADOW, "elephant"),
            quiz(QuizKind.ANIMAL_SOUND, "cow"),
            quiz(QuizKind.ODD_ONE_OUT, "banana"),
            quiz(QuizKind.PATTERN, "crayon"),
            if (!small) quiz(QuizKind.NUMBER_PATTERN, "yoyo") else null,
            if (!small) quiz(QuizKind.HABITAT, "fish") else null,
            quiz(QuizKind.SENSES, "ear"),
        )
        "aunt" -> buildList {
            addAll(com.maryamworld.app.content.Family.coopThemes.map { (id, title, _) -> Activity("coop_$id", "العبوا سوا: $title", "اثنين على نفس التلفون", "highfive", Screen.Coop(id)) })
            addAll(com.maryamworld.app.content.Family.stories.map { Activity("choice_${it.id}", it.title, "قصة انت تختار نهايتها", it.cover, Screen.Choice(it.id)) })
            add(Activity("hunt", "صيد الكنز", "دوّر بالبيت ويا أبو الحسن وليان", "chest", Screen.Hunt))
        }
        "feelings" -> listOf(
            Activity("feel_book", "وجوه مريم", "سعيدة، حزينة، غاضبة…", "hug_heart", Screen.Feelings),
            Activity("feel_quiz", "كيف تشعر مريم؟", "اختر الوجه المناسب", "puzzle", Screen.FeelQuiz),
            Activity("breathe", "تنفّس مع مريم", "نهدأ بنفس عميق", "breeze", Screen.Breathe),
        )
        "ramadan" -> listOf(
            Activity("ram_days", "أيام رمضان", "كم بقي على رمضان؟", "crescent", Screen.RamadanDays),
            Activity("ram_book", "رمضان والعيد", "فانوس، تمر، كليجة، عيدية…", "lantern", Screen.BookGrid("ramadan")),
            Activity("ram_story", "مريم تصوم", "قصة رمضان", "lantern", Screen.StoryPage("ramadan")),
            Activity("eid_story", "العيد السعيد", "قصة العيد", "gift", Screen.StoryPage("eid")),
            Activity("ram_quiz", "أسئلة رمضان والعيد", "ماذا نقول؟ ماذا نفعل؟", "mosque", Screen.RamadanQuiz),
            Activity("song_ramadan", "أنشودة رمضان", "أهلاً يا رمضان 🎵", "lantern", Screen.Song("ramadan")),
            Activity("song_eid", "أنشودة العيد", "جاء العيد 🎵", "gift", Screen.Song("eid")),
        )
        "helpmama" -> Content.tasks.map { Activity(it.id, it.title, "اسحب الأشياء إلى ${it.targetName}", it.items.first(), Screen.Drag(it.id)) }
        else -> emptyList()
    }
}

/** Shelves inside an area, in this order. Activities that no shelf names go to the last one. */
private val shelves: Map<String, List<Pair<String, List<String>>>> = mapOf(
    "kinder" to listOf(
        "🎒 گبل الروضة" to listOf("kg_morning", "kg_bag", "kg_count"),
        "🏫 يومي بالروضة" to listOf("kg_door", "kg_circle", "kg_corners", "kg_meal", "kg_self"),
        "🛝 الساحة" to listOf("kg_slide", "kg_bubbles", "kg_freeze", "song_kinder"), "💗 وقت الرجعة" to emptyList()),
    "letters" to listOf("📖 نتعلّم" to listOf("ar", "en", "reading"), "🎈 نلعب بالحروف" to emptyList()),
    "numbers" to listOf("📖 نتعلّم" to listOf("nums", "COUNT", "order", "COMPARE", "NUMBER_PATTERN"), "🏆 نحسب" to emptyList()),
    "animals" to listOf("📖 نتعلّم" to listOf("book"), "🎈 نلعب" to emptyList()),
    "home" to listOf("📖 نتعلّم" to listOf("book"), "🎈 نلعب" to emptyList()),
    "plants" to listOf("📖 نتعلّم" to listOf("book"), "🎈 نلعب" to emptyList()),
    "aunt" to listOf("👫 نلعب سوا" to listOf("coop_animals", "coop_fruits", "coop_home", "hunt"), "📖 قصص نختار نهايتها" to emptyList()),
    "ramadan" to listOf("🌙 نتعلّم" to listOf("ram_days", "ram_book", "ram_quiz"), "📖 قصص وأناشيد" to emptyList()),
    "games" to listOf(
        "🎨 رسم وتسلية" to listOf("draw", "memory", "spot", "room", "moving"),
        "👂 نسمع ونختار" to listOf("WHERE_ANIMAL", "PICK_PICTURE", "LISTEN_AR_WORD", "LISTEN_EN_WORD", "ANIMAL_SOUND", "MATCH_NAME"),
        "🔤 حروف وأرقام" to listOf("MISSING_LETTER", "spell", "order", "ADD", "NUMBER_PATTERN"), "💡 نفكّر" to emptyList()),
)

/** The activities of an area on their shelves: (title or null, activities). */
fun shelvesOf(zoneId: String, list: List<Activity>): List<Pair<String?, List<Activity>>> {
    val sh = shelves[zoneId] ?: return listOf(null to list)
    val named = sh.flatMap { it.second }.toSet()
    return sh.map { (title, ids) -> title to if (ids.isEmpty()) list.filter { it.id !in named } else ids.mapNotNull { id -> list.firstOrNull { it.id == id } } }
        .filter { it.second.isNotEmpty() }
}

/** What the 🔊 of a tile says («الجمع – سهل» is said as two recordings). */
fun spokenTitle(a: Activity): String = a.title.replace(" – ", " ")

@Composable
fun ZoneHomeScreen(vm: AppViewModel, zone: Zone, child: Child, onOpen: (Screen) -> Unit, onLocked: (String) -> Unit) {
    val progress by vm.progress.collectAsState()
    val list = activitiesFor(zone, child, progress, vm.unlockAll)
    val hello = if (child.isGirl) "ماذا تحبين أن نفعل في ${zone.title}؟" else "ماذا تحب أن نفعل في ${zone.title}؟"
    androidx.compose.runtime.LaunchedEffect(zone.id) { kotlinx.coroutines.delay(350); vm.speaker.say(hello) }
    // the area's own colour continues inside it, so the child feels where they are
    Column(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(0f to zone.tint, .55f to C.Cream)).verticalScroll(rememberScrollState()).padding(14.dp).testTag("zone_home"), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        MaryamSays(hello, MaryamEvent.Explaining.mood)
        // pictures first: small children choose by the picture, and the 🔊 reads the name
        val sw = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
        val cols = when { sw >= 1000 -> 5; sw >= 600 -> 4; else -> 2 }
        shelvesOf(zone.id, list).forEach { (title, acts) ->
            if (title != null) Text(title, style = MaterialTheme.typography.titleLarge, color = C.Head, modifier = Modifier.fillMaxWidth().widthIn(max = 1400.dp).padding(top = 6.dp, start = 4.dp))
            acts.chunked(cols).forEach { row ->
                Row(Modifier.widthIn(max = 1400.dp).height(androidx.compose.foundation.layout.IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // on phones a lone last tile stands in the middle; wider screens keep the columns
                    val gap = if (cols == 2) (cols - row.size) / 2f else 0f
                    if (gap > 0) Spacer(Modifier.weight(gap))
                    row.forEach { a ->
                        val done = progress.any { it.skill == doneSkillOf(a) || it.skill == "lesson:${a.id}" }
                        ActivityTile(a, zone, done, Modifier.weight(1f).fillMaxHeight(), onSay = { vm.speaker.say(spokenTitle(a), if (a.id == "en") "en" else "ar") }) {
                            if (a.lockedText != null) onLocked(a.lockedText) else onOpen(a.screen)
                        }
                    }
                    if (gap > 0) Spacer(Modifier.weight(gap)) else repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** One activity: a big picture, its name, a star when it was finished, and a 🔊 that reads the name. */
@Composable
private fun ActivityTile(a: Activity, zone: Zone, done: Boolean, modifier: Modifier, onSay: () -> Unit, onClick: () -> Unit) {
    val src = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val shape = RoundedCornerShape(26.dp)
    Box(modifier) {
        Column(
            Modifier.fillMaxSize().squish(src).soft(shape).clip(shape)
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(C.White, zone.tint))).alpha(if (a.lockedText != null) .55f else 1f)
                .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
                .testTag("act_${a.id}").padding(start = 8.dp, end = 8.dp, top = 14.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Pic(a.img, 92.dp)
            Text(a.title, style = MaterialTheme.typography.titleMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            val sub = a.lockedText?.let { "🔒 $it" } ?: a.subtitle
            if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color(0xFF6F6C8C), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        if (done) Text("⭐", fontSize = 24.sp, modifier = Modifier.align(Alignment.TopStart).padding(10.dp).testTag("done_${a.id}"))
        Box(
            Modifier.align(Alignment.TopEnd).size(48.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .clickable(onClickLabel = "اسمع: ${a.title}", onClick = onSay).testTag("say_${a.id}"),
            contentAlignment = Alignment.Center,
        ) { Text("🔊", fontSize = 20.sp) }
    }
}
