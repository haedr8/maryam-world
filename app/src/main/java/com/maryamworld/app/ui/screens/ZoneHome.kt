package com.maryamworld.app.ui.screens

import androidx.compose.foundation.background
import com.maryamworld.app.ui.components.soft
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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

@Composable
fun ZoneHomeScreen(vm: AppViewModel, zone: Zone, child: Child, onOpen: (Screen) -> Unit, onLocked: (String) -> Unit) {
    val progress by vm.progress.collectAsState()
    val list = activitiesFor(zone, child, progress, vm.unlockAll)
    // the area's own colour continues inside it, so the child feels where they are
    Column(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(0f to zone.tint, .55f to C.Cream)).verticalScroll(rememberScrollState()).padding(14.dp).testTag("zone_home"), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        MaryamSays(if (child.isGirl) "ماذا تحبين أن نفعل في ${zone.title}؟" else "ماذا تحب أن نفعل في ${zone.title}؟", MaryamEvent.Explaining.mood)
        // phones: one card per row; phones on their side and tablets: two; big tablets: three
        val sw = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
        val cols = when { sw >= 1000 -> 3; sw >= 600 -> 2; else -> 1 }
        list.chunked(cols).forEach { pair -> Row(Modifier.widthIn(max = if (cols > 1) 1400.dp else 640.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) { pair.forEach { a ->
            val doneKey = doneSkillOf(a)
            val done = progress.any { it.skill == doneKey || it.skill == "lesson:${a.id}" || (a.screen !is Screen.Quiz && it.skill.startsWith("lesson:${a.id.substringBefore('_')}")) }
            val src = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            Row(
                Modifier.weight(1f).widthIn(max = 640.dp).squish(src).soft(RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(C.White, zone.tint))).alpha(if (a.lockedText != null) .55f else 1f)
                    .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current) { if (a.lockedText != null) onLocked(a.lockedText) else onOpen(a.screen) }
                    .testTag("act_${a.id}").padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(C.White), contentAlignment = Alignment.Center) { Pic(a.img, 50.dp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.title, style = MaterialTheme.typography.titleMedium)
                    val sub = a.lockedText ?: a.subtitle
                    if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall)
                }
                Text(if (a.lockedText != null) "🔒" else if (done) "★" else "", fontSize = 22.sp, color = C.Sun)
            }
        }; repeat(cols - pair.size) { Spacer(Modifier.weight(1f)) } } }
    }
}
