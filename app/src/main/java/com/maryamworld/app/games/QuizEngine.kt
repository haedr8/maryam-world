package com.maryamworld.app.games

import com.maryamworld.app.content.Content
import com.maryamworld.app.content.Item
import com.maryamworld.app.data.AgeGroup
import kotlin.random.Random

/** Every multiple-choice game in the app. */
enum class QuizKind(val title: String) {
    WHERE_ANIMAL("أين الحيوان؟"),
    LISTEN_EN_ANIMAL("اسمع بالإنجليزية واختر"),
    PICK_PICTURE("اختر الصورة الصحيحة"),
    LISTEN_AR_WORD("اسمع واختر الكلمة"),
    LISTEN_EN_WORD("اسمع الكلمة بالإنجليزية"),
    MATCH_NAME("طابق الصورة مع الاسم"),
    PICK_AR_LETTER("اختر الحرف العربي"),
    PICK_EN_LETTER("اختر الحرف الإنجليزي"),
    MISSING_LETTER("أكمل الحرف الناقص"),
    CAPITAL_SMALL("الحرف الكبير والصغير"),
    COLORS("الألوان"),
    SHAPES("الأشكال"),
    COUNT("العد"),
    ADD("الجمع"),
    SUB("الطرح"),
    COMPARE("أكبر وأصغر"),
    MULTIPLY("جدول الضرب"),
    MANNERS("اختر التصرف الصحيح"),
    ODD_ONE_OUT("أيهم مختلف؟"),
    SHADOW("لمن هذا الظل؟"),
    PATTERN("ماذا يأتي بعد؟"),
    ANIMAL_SOUND("من صاحب هذا الصوت؟"),
    LETTER_SOUND("اسمع الصوت واختر الحرف"),
    HARAKA("الحركات"),
    NUMBER_PATTERN("أكمل الأرقام"),
    DIVIDE("القسمة"),
    HABITAT("أين يعيش؟"),
    SENSES("الحواس الخمس"),
    /** A short mixed lesson chosen for the child: new items, reviews and easy wins. */
    DAILY("العب مع مريم"),
}

enum class ShapeKind(val ar: String) { CIRCLE("دائرة"), SQUARE("مربع"), TRIANGLE("مثلث"), STAR("نجمة"), HEART("قلب"), RECT("مستطيل") }

sealed interface Visual {
    data object None : Visual
    data class Pic(val img: String) : Visual
    data class Scene(val img: String) : Visual
    data class Big(val text: String, val ltr: Boolean = false) : Visual
    data class PicText(val img: String, val text: String, val ltr: Boolean = false) : Visual
    /** Apples to count: [a] then [op] '+' or '-' with [b]. */
    data class Apples(val a: Int, val op: Char? = null, val b: Int = 0, val img: String = "apple") : Visual
    data class TwoGroups(val a: Int, val b: Int, val img: String = "apple") : Visual
    data class Groups(val groups: Int, val each: Int, val img: String = "star") : Visual
    /** The picture drawn as a black shadow. */
    data class Shadow(val img: String) : Visual
    /** A row of colours or shapes with a question mark at the end. */
    data class Pattern(val seq: List<Opt>) : Visual
}

data class Opt(
    val id: String,
    val text: String? = null,
    val img: String? = null,
    val color: Long? = null,
    val shape: ShapeKind? = null,
    val ltr: Boolean = false,
)

data class Question(
    val prompt: String,
    val say: String,
    val sayLang: String,
    val visual: Visual,
    val options: List<Opt>,
    val answer: String,
    /** Progress key recorded for this answer. */
    val skill: String,
    /** Optional sentence Maryam says after the right answer (e.g. the manners rule). */
    val after: String? = null,
    /** An animal sound (assets/sounds/<id>.mp3) played after the question. */
    val sound: String? = null,
    /** A sound said right after [say], by its exact text (a letter with its haraka: بَ). */
    val then: String? = null,
)

/** Builds questions. Pure Kotlin (no Android), so it is covered by unit tests. */
class QuizEngine(
    private val age: AgeGroup,
    private val level: Int = 1,
    private val rnd: Random = Random.Default,
    stats: Map<String, SkillStat> = emptyMap(),
    now: Long = 0L,
) {
    /** Chooses which item to ask (review / learning / mastered) from the child's own history. */
    private val adaptive = Adaptive(stats, now, rnd)
    /** -1/0/+1 choices for the kind being asked, from how well the child does in it. */
    private var shift = 0
    val rounds = 5
    private val nOpts get() = ((if (age == AgeGroup.A2_3) 2 else if (age == AgeGroup.A9_10) 4 else 3) + shift).coerceIn(2, 4)
    private var mannerIndex = rnd.nextInt(Content.manners.size)

    private fun <T> pick(pool: List<T>, answer: T, n: Int = nOpts): List<T> =
        (listOf(answer) + pool.filter { it != answer }.shuffled(rnd).take(n - 1)).shuffled(rnd)

    private val animals get() = Content.animals.all
    private val words: List<Item> get() =
        Content.animals.all + Content.home.all + Content.plants.categories.filter { it.id != "colors" }.flatMap { it.items }

    /** The last questions asked, so the same one does not come back straight away. */
    private val recent = ArrayDeque<String>()

    fun next(kind: QuizKind): Question {
        val k = if (kind == QuizKind.DAILY) dailyKind() else kind
        shift = adaptive.optionShift(prefixOf(k))
        var q = make(k)
        var tries = 0
        while ((q.say + "|" + q.answer) in recent && tries++ < 12) q = make(k)
        recent.addLast(q.say + "|" + q.answer)
        while (recent.size > 3) recent.removeFirst()
        return q
    }

    /** Kinds offered in the daily lesson for this age. */
    fun dailyKinds(): List<QuizKind> {
        val small = listOf(QuizKind.WHERE_ANIMAL, QuizKind.COLORS, QuizKind.SHAPES, QuizKind.COUNT, QuizKind.ANIMAL_SOUND, QuizKind.PICK_PICTURE, QuizKind.SENSES)
        val mid = small + listOf(QuizKind.PICK_AR_LETTER, QuizKind.LETTER_SOUND, QuizKind.LISTEN_AR_WORD, QuizKind.COMPARE, QuizKind.ODD_ONE_OUT, QuizKind.PATTERN, QuizKind.SHADOW, QuizKind.MANNERS, QuizKind.HABITAT, QuizKind.NUMBER_PATTERN)
        val big = mid + listOf(QuizKind.HARAKA, QuizKind.MISSING_LETTER, QuizKind.ADD, QuizKind.SUB, QuizKind.LISTEN_EN_WORD, QuizKind.PICK_EN_LETTER, QuizKind.MATCH_NAME)
        return when (age) {
            AgeGroup.A2_3 -> small
            AgeGroup.A4_5 -> mid
            AgeGroup.A6_8 -> big
            AgeGroup.A9_10 -> big + listOf(QuizKind.MULTIPLY, QuizKind.DIVIDE, QuizKind.CAPITAL_SMALL)
        }
    }

    private var lastDaily: QuizKind? = null

    /** The daily lesson moves between kinds, and prefers a kind with items waiting for review. */
    private fun dailyKind(): QuizKind {
        val kinds = dailyKinds().filter { it != lastDaily }
        val withReview = kinds.filter { k -> adaptive.dueReviews(reviewSkills(k)) > 0 }
        val k = if (withReview.isNotEmpty() && rnd.nextInt(100) < 60) withReview.random(rnd) else kinds.random(rnd)
        lastDaily = k
        return k
    }

    private fun reviewSkills(k: QuizKind): List<String> = when (k) {
        QuizKind.WHERE_ANIMAL, QuizKind.ANIMAL_SOUND -> animals.map { "item:${it.id}" }
        QuizKind.PICK_PICTURE -> Content.home.all.map { "item:${it.id}" }
        QuizKind.LISTEN_AR_WORD, QuizKind.MATCH_NAME -> words.map { "wordAr:${it.id}" }
        QuizKind.LISTEN_EN_WORD -> words.map { "wordEn:${it.id}" }
        QuizKind.PICK_AR_LETTER, QuizKind.MISSING_LETTER -> Content.arLetters.map { "ar:${it.char}" }
        QuizKind.PICK_EN_LETTER -> Content.enLetters.map { "en:${it.char}" }
        QuizKind.LETTER_SOUND -> Content.arLetters.map { "sound:${it.char}" }
        QuizKind.HARAKA -> Content.arLetters.map { "haraka:${it.char}" }
        QuizKind.CAPITAL_SMALL -> Content.enLetters.map { "enCase:${it.char}" }
        QuizKind.COLORS -> Content.plants.categories.first { it.id == "colors" }.items.map { "wordAr:${it.id}" }
        QuizKind.SHAPES -> ShapeKind.entries.map { "shape:${it.name}" }
        QuizKind.HABITAT -> Content.habitats.keys.map { "habitat:$it" }
        QuizKind.SENSES -> Content.senses.map { "sense:${it.img}" }
        else -> emptyList()
    }

    private fun prefixOf(k: QuizKind): String = when (k) {
        QuizKind.WHERE_ANIMAL, QuizKind.PICK_PICTURE, QuizKind.ANIMAL_SOUND -> "item:"
        QuizKind.LISTEN_AR_WORD, QuizKind.COLORS, QuizKind.MATCH_NAME -> "wordAr:"
        QuizKind.LISTEN_EN_WORD, QuizKind.LISTEN_EN_ANIMAL -> "wordEn:"
        QuizKind.PICK_AR_LETTER, QuizKind.MISSING_LETTER -> "ar:"
        QuizKind.PICK_EN_LETTER -> "en:"
        QuizKind.LETTER_SOUND -> "sound:"
        QuizKind.HARAKA -> "haraka:"
        QuizKind.CAPITAL_SMALL -> "enCase:"
        QuizKind.SHAPES -> "shape:"
        QuizKind.HABITAT -> "habitat:"
        QuizKind.SENSES -> "sense:"
        QuizKind.DIVIDE, QuizKind.NUMBER_PATTERN -> "math:"
        QuizKind.COUNT, QuizKind.ADD, QuizKind.SUB, QuizKind.COMPARE, QuizKind.MULTIPLY -> "math:"
        QuizKind.MANNERS -> "manner:"
        else -> "logic:"
    }

    private fun make(kind: QuizKind): Question = when (kind) {
        QuizKind.WHERE_ANIMAL -> pictureQuestion(animals, "أين ال", true, "item")
        QuizKind.LISTEN_EN_ANIMAL -> listenEn(animals)
        QuizKind.PICK_PICTURE -> pictureQuestion(Content.home.all, "اختر صورة ", false, "item")
        QuizKind.LISTEN_AR_WORD -> pictureQuestion(words, "", false, "wordAr", listenOnly = true)
        QuizKind.LISTEN_EN_WORD -> listenEn(words)
        QuizKind.MATCH_NAME -> matchName()
        QuizKind.PICK_AR_LETTER -> pickLetter(true)
        QuizKind.PICK_EN_LETTER -> pickLetter(false)
        QuizKind.MISSING_LETTER -> missingLetter()
        QuizKind.CAPITAL_SMALL -> capitalSmall()
        QuizKind.COLORS -> colors()
        QuizKind.SHAPES -> shapes()
        QuizKind.COUNT -> count()
        QuizKind.ADD -> add()
        QuizKind.SUB -> sub()
        QuizKind.COMPARE -> compare()
        QuizKind.MULTIPLY -> multiply()
        QuizKind.MANNERS -> manners()
        QuizKind.ODD_ONE_OUT -> oddOneOut()
        QuizKind.SHADOW -> shadow()
        QuizKind.PATTERN -> pattern()
        QuizKind.ANIMAL_SOUND -> animalSound()
        QuizKind.LETTER_SOUND -> letterSound()
        QuizKind.HARAKA -> haraka()
        QuizKind.NUMBER_PATTERN -> numberPattern()
        QuizKind.DIVIDE -> divide()
        QuizKind.HABITAT -> habitat()
        QuizKind.SENSES -> senses()
        QuizKind.DAILY -> make(dailyKind())
    }

    private fun itemOpt(i: Item) = Opt(i.id, img = i.img)

    private fun pictureQuestion(pool: List<Item>, prefix: String, definite: Boolean, skillPrefix: String, listenOnly: Boolean = false): Question {
        val a = adaptive.pick(pool) { "$skillPrefix:${it.id}" }
        val prompt = when {
            listenOnly -> "اسمع واختر الصورة الصحيحة"
            definite -> "أين ${a.ar}؟"
            else -> "اختر صورة: ${a.ar}"
        }
        val say = if (listenOnly) a.ar else prompt
        return Question(prompt, say, "ar", Visual.None, pick(pool, a).map(::itemOpt), a.id, "$skillPrefix:${a.id}")
    }

    private fun listenEn(pool: List<Item>): Question {
        val a = adaptive.pick(pool) { "wordEn:${it.id}" }
        return Question("اسمع الكلمة بالإنجليزية واختر صورتها", a.en, "en", Visual.None, pick(pool, a).map(::itemOpt), a.id, "wordEn:${a.id}")
    }

    private fun matchName(): Question {
        val pool = animals + Content.plants.categories.first { it.id == "fruits" }.items
        val a = adaptive.pick(pool) { "wordAr:${it.id}" }
        val en = age >= AgeGroup.A6_8 && rnd.nextBoolean()
        val opts = pick(pool, a).map { Opt(it.id, text = if (en) it.en else it.ar, ltr = en) }
        return Question("ما اسم هذه الصورة؟", "ما اسم هذه الصورة؟", "ar", Visual.Pic(a.img), opts, a.id, if (en) "wordEn:${a.id}" else "wordAr:${a.id}")
    }

    private fun pickLetter(ar: Boolean): Question {
        val pool = if (ar) Content.arLetters else Content.enLetters
        val a = adaptive.pick(pool) { (if (ar) "ar:" else "en:") + it.char }
        val opts = pick(pool, a).map { Opt(it.char, text = it.char, ltr = !ar) }
        return if (ar) Question("أين حرف ${a.name}؟", "أين حرف ${a.name}؟", "ar", Visual.None, opts, a.char, "ar:${a.char}")
        else Question("Where is the letter ${a.char}?", "Where is the letter ${a.char}?", "en", Visual.None, opts, a.char, "en:${a.char}")
    }

    /** Hear a letter's sound (بَ) and pick it among other letters with the same haraka. */
    private fun letterSound(): Question {
        val idx = Content.arLetters.indices.toList()
        val a = adaptive.pick(idx) { "sound:${Content.arLetters[it].char}" }
        // young children hear only the fatha; older ones all three
        val h = if (age <= AgeGroup.A4_5) Content.Haraka.FATHA else Content.Haraka.entries.random(rnd)
        val opts = pick(idx, a).map { Opt("$it", text = Content.syllable(it, h)) }
        val s = Content.syllable(a, h)
        return Question("اسمع الصوت واختر الحرف", "اسمع الصوت واختر الحرف", "ar", Visual.None, opts, "$a",
            "sound:${Content.arLetters[a].char}", then = s)
    }

    /** Hear بُ and pick it among بَ بِ بُ. */
    private fun haraka(): Question {
        val idx = Content.arLetters.indices.toList()
        val a = adaptive.pick(idx) { "haraka:${Content.arLetters[it].char}" }
        val h = Content.Haraka.entries.random(rnd)
        val opts = Content.Haraka.entries.shuffled(rnd).map { Opt(it.code, text = Content.syllable(a, it)) }
        return Question("اسمع واختر الحركة الصحيحة", "اسمع واختر الحركة الصحيحة", "ar", Visual.None, opts, h.code,
            "haraka:${Content.arLetters[a].char}", after = h.ar, then = Content.syllable(a, h))
    }

    private fun missingLetter(): Question {
        val ar = age < AgeGroup.A9_10 || rnd.nextBoolean()
        val pool = if (ar) Content.arLetters else Content.enLetters
        val a = adaptive.pick(pool) { (if (ar) "ar:" else "en:") + it.char }
        val rest = if (ar) a.word.drop(1) else a.word.drop(1).lowercase()
        val shown = if (ar) "ـ$rest" else "_$rest"
        val opts = pick(pool, a).map { Opt(it.char, text = it.char, ltr = !ar) }
        return Question(
            "بأي حرف تبدأ كلمة «${a.word}»؟", if (ar) "بأي حرف تبدأ كلمة ${a.word}؟" else a.word, if (ar) "ar" else "en",
            Visual.PicText(a.img, shown, ltr = !ar), opts, a.char, if (ar) "ar:${a.char}" else "en:${a.char}",
        )
    }

    private fun capitalSmall(): Question {
        val a = adaptive.pick(Content.enLetters) { "enCase:${it.char}" }
        val opts = pick(Content.enLetters, a).map { Opt(it.char, text = it.char.lowercase(), ltr = true) }
        return Question("ما الحرف الصغير للحرف ${a.char}؟", "${a.char}", "en", Visual.Big(a.char, ltr = true), opts, a.char, "enCase:${a.char}")
    }

    private fun colors(): Question {
        val all = Content.plants.categories.first { it.id == "colors" }.items
        // the ten main colours first; the shades (gray, sky blue, navy, gold, silver, turquoise) from age 4
        val pool = if (age == AgeGroup.A2_3) all.take(10) else all
        val a = adaptive.pick(pool) { "wordAr:${it.id}" }
        val en = age >= AgeGroup.A6_8 && rnd.nextBoolean()
        // never put two colours a child could mix up side by side (yellow/gold, blue/sky/navy, gray/silver...)
        fun alike(x: Item, y: Item) = Content.similarColors.any { x.id in it && y.id in it }
        val chosen = mutableListOf(a)
        for (c in pool.shuffled(rnd)) if (chosen.size < nOpts && chosen.none { it == c || alike(it, c) }) chosen += c
        for (c in pool.shuffled(rnd)) if (chosen.size < nOpts && c !in chosen && !alike(a, c)) chosen += c
        val opts = chosen.shuffled(rnd).map { Opt(it.id, color = it.color) }
        val prompt = if (en) "Which one is ${a.en}?" else "أين اللون ال${a.ar}؟"
        return Question(prompt, if (en) "Which one is ${a.en}?" else "أين اللون ${a.ar}؟", if (en) "en" else "ar", Visual.None, opts, a.id, if (en) "wordEn:${a.id}" else "wordAr:${a.id}")
    }

    private fun shapes(): Question {
        val pool = ShapeKind.entries.toList().let { if (age == AgeGroup.A2_3) it.take(4) else it }
        val a = adaptive.pick(pool) { "shape:${it.name}" }
        val opts = pick(pool, a).map { Opt(it.name, shape = it) }
        return Question("أين ال${a.ar}؟", "أين ال${a.ar}؟", "ar", Visual.None, opts, a.name, "shape:${a.name}")
    }

    /** Number range grows with age and level. */
    private val maxN get() = when (age) {
        AgeGroup.A2_3 -> 3 + level * 1
        AgeGroup.A4_5 -> 4 + level * 3
        AgeGroup.A6_8 -> 6 + level * 5
        AgeGroup.A9_10 -> 10 + level * 5
    }.coerceAtMost(20)

    private fun numberOpts(answer: Int, lo: Int = 0, hi: Int = 20): List<Opt> {
        val set = linkedSetOf(answer)
        var tries = 0
        while (set.size < nOpts && tries++ < 100) {
            val d = answer + rnd.nextInt(-3, 4)
            if (d in lo..hi) set += d
        }
        var x = lo
        while (set.size < nOpts) { set += x++ }
        return set.shuffled(rnd).map { Opt(it.toString(), text = it.toString()) }
    }

    private fun count(): Question {
        val n = rnd.nextInt(1, maxN.coerceAtMost(10) + 1)
        val img = listOf("apple", "orange", "star", "duck", "balloon").random(rnd)
        return Question("كم واحدة ترى؟ لنعدّ معاً", "كم واحدة ترى؟ لنعدّ معاً", "ar", Visual.Apples(n, img = img), numberOpts(n, 1, 10), "$n", "math:count")
    }

    private fun add(): Question {
        val max = maxN.coerceAtLeast(2)
        val a = rnd.nextInt(1, max)
        val b = rnd.nextInt(1, (max - a).coerceAtLeast(1) + 1)
        return Question("$a + $b = ؟", "عندنا $a، ثم أضفنا $b. كم أصبح لدينا؟", "ar", Visual.Apples(a, '+', b), numberOpts(a + b, 0, 40), "${a + b}", "math:add")
    }

    private fun sub(): Question {
        val max = maxN.coerceAtLeast(3)
        val a = rnd.nextInt(2, max + 1)
        val b = rnd.nextInt(1, a)
        return Question("$a − $b = ؟", "عندنا $a، ثم ذهبت $b. كم بقي؟", "ar", Visual.Apples(a, '-', b), numberOpts(a - b, 0, 20), "${a - b}", "math:sub")
    }

    private fun compare(): Question {
        val max = maxN.coerceAtLeast(3)
        var a = rnd.nextInt(1, max + 1); var b = rnd.nextInt(1, max + 1)
        while (a == b) b = rnd.nextInt(1, max + 1)
        val bigger = rnd.nextBoolean() || age == AgeGroup.A2_3
        val ans = if (bigger) maxOf(a, b) else minOf(a, b)
        val prompt = if (bigger) "أيهما أكبر؟" else "أيهما أصغر؟"
        return Question(prompt, prompt, "ar", Visual.TwoGroups(a, b), listOf(Opt("$a", text = "$a"), Opt("$b", text = "$b")), "$ans", "math:compare")
    }

    private fun multiply(): Question {
        val top = when { level <= 1 -> 5; level == 2 -> 10; else -> 12 }
        val a = rnd.nextInt(1, top + 1); val b = rnd.nextInt(1, top + 1)
        val vis = if (a * b <= 25) Visual.Groups(a, b) else Visual.Big("$a × $b", ltr = true)
        return Question("$a × $b = ؟", "$a ضرب $b", "ar", vis, numberOpts(a * b, 0, 150), "${a * b}", "math:mul")
    }

    /** 12 ÷ 3 = ? – the answer is always a whole number. */
    private fun divide(): Question {
        val top = if (level <= 1) 5 else 10
        val b = rnd.nextInt(2, top + 1); val ans = rnd.nextInt(1, top + 1)
        val a = b * ans
        return Question("$a ÷ $b = ؟", "كم الناتج؟", "ar", Visual.Big("$a ÷ $b", ltr = true), numberOpts(ans, 1, 12), "$ans", "math:div")
    }

    /** 2, 4, 6, ? – counting on in steps (and back, for the oldest). */
    private fun numberPattern(): Question {
        val step = when (age) { AgeGroup.A2_3, AgeGroup.A4_5 -> 1; AgeGroup.A6_8 -> listOf(1, 2, 5, 10).random(rnd); AgeGroup.A9_10 -> listOf(2, 3, 4, 5, 10, -2, -5).random(rnd) }
        val n = 4
        val start = if (step > 0) rnd.nextInt(0, 6) * (if (kotlin.math.abs(step) >= 5) step else 1) else rnd.nextInt(30, 60)
        val seq = List(n) { start + it * step }
        val ans = start + n * step
        val shown = (seq.joinToString("، ") + "، ؟").map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")
        return Question(shown, "ماذا يأتي بعد؟", "ar", Visual.Big(shown), numberOpts(ans, 0, 200), "$ans", "math:numpattern")
    }

    /** Where does this animal live? */
    private fun habitat(): Question {
        val pool = animals.filter { it.id in Content.habitats.values.flatten() }
        val a = adaptive.pick(pool) { "habitat:${Content.habitatOf(it.id)}" }
        val home = Content.habitatOf(a.id)!!
        val keys = Content.habitats.keys.toList()
        val opts = (listOf(home) + keys.filter { it != home }.shuffled(rnd).take((nOpts - 1).coerceAtLeast(2))).shuffled(rnd)
            .map { Opt(it, text = Content.habitatNames.getValue(it)) }
        return Question("أين يعيش هذا الحيوان؟", "أين يعيش هذا الحيوان؟", "ar", Visual.Pic(a.img), opts, home,
            "habitat:$home", after = Content.habitatSay.getValue(home))
    }

    /** With what do we see / hear / smell…? */
    private fun senses(): Question {
        val s = adaptive.pick(Content.senses) { "sense:${it.img}" }
        val opts = (listOf(s) + Content.senses.filter { it != s }.shuffled(rnd).take((nOpts - 1).coerceAtLeast(1))).shuffled(rnd)
            .map { Opt(it.img, img = it.img) }
        return Question(s.question, s.question, "ar", Visual.None, opts, s.img, "sense:${s.img}")
    }

    /** Groups that small children can tell apart easily. */
    private val oddGroups: List<List<Item>> get() = listOf(
        Content.animals.all,
        Content.plants.categories.first { it.id == "fruits" }.items,
        Content.home.categories.first { it.id == "street" }.items,
        Content.home.categories.first { it.id == "body" }.items,
        Content.home.categories.first { it.id == "school" }.items,
    ).map { g -> g.distinctBy { it.img } }

    private fun oddOneOut(): Question {
        val n = if (age == AgeGroup.A2_3) 3 else 4
        val groups = oddGroups.filter { it.size >= n - 1 }.shuffled(rnd)
        val same = groups[0].shuffled(rnd).take(n - 1)
        val odd = groups[1].random(rnd)
        val opts = (same + odd).shuffled(rnd).map(::itemOpt)
        return Question("أيهم مختلف؟", "أيهم مختلف؟", "ar", Visual.None, opts, odd.id, "logic:odd")
    }

    private fun shadow(): Question {
        val pool = (animals + Content.plants.categories.first { it.id == "fruits" }.items + Content.home.categories.first { it.id == "street" }.items)
            .distinctBy { it.img }
        val a = adaptive.pick(pool) { "logic:shadow" }
        return Question("لمن هذا الظل؟", "لمن هذا الظل؟", "ar", Visual.Shadow(a.img), pick(pool, a).map(::itemOpt), a.id, "logic:shadow")
    }

    private fun pattern(): Question {
        val useShapes = rnd.nextBoolean()
        val colors = Content.plants.categories.first { it.id == "colors" }.items.take(10) // the main, clearly different colours
        val tokens: List<Opt> = if (useShapes) ShapeKind.entries.shuffled(rnd).map { Opt(it.name, shape = it) }
            else colors.shuffled(rnd).map { Opt(it.id, color = it.color) }
        // AB AB… for the youngest, then ABB / AAB / ABC
        val unit = when (age) {
            AgeGroup.A2_3 -> listOf(0, 1)
            AgeGroup.A4_5 -> listOf(listOf(0, 1), listOf(0, 0, 1), listOf(0, 1, 1)).random(rnd)
            else -> listOf(listOf(0, 1, 2), listOf(0, 0, 1), listOf(0, 1, 1), listOf(0, 1, 2, 1)).random(rnd)
        }
        val shown = if (age == AgeGroup.A2_3) 4 else 5 + rnd.nextInt(2)
        val seq = List(shown) { tokens[unit[it % unit.size]] }
        val answer = tokens[unit[shown % unit.size]]
        val used = unit.distinct().map { tokens[it] }
        val optsPool = (used + tokens.filter { it !in used }).distinctBy { it.id }
        val opts = (listOf(answer) + optsPool.filter { it.id != answer.id }.take(nOpts.coerceAtLeast(3) - 1)).shuffled(rnd)
        return Question("ماذا يأتي بعد؟", "ماذا يأتي بعد؟", "ar", Visual.Pattern(seq), opts, answer.id, "logic:pattern")
    }

    private fun animalSound(): Question {
        val pool = animals.filter { it.id in Content.animalSounds }
        val a = adaptive.pick(pool) { "item:${it.id}" }
        return Question("من صاحب هذا الصوت؟", "من صاحب هذا الصوت؟", "ar", Visual.None, pick(pool, a).map(::itemOpt), a.id, "item:${a.id}", sound = a.id)
    }

    private fun manners(): Question {
        val i = mannerIndex; mannerIndex = (mannerIndex + 1) % Content.manners.size
        val m = Content.manners[i]
        val opts = listOf(Opt("ok", text = m.right), Opt("no", text = m.wrong)).shuffled(rnd)
        return Question(m.question, m.question, "ar", Visual.Scene("manner_$i"), opts, "ok", "manner:$i", after = m.say)
    }
}
