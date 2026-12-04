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
)

/** Builds questions. Pure Kotlin (no Android), so it is covered by unit tests. */
class QuizEngine(private val age: AgeGroup, private val level: Int = 1, private val rnd: Random = Random.Default) {
    val rounds = 5
    private val nOpts get() = if (age == AgeGroup.A2_3) 2 else if (age == AgeGroup.A9_10) 4 else 3
    private var mannerIndex = rnd.nextInt(Content.manners.size)

    private fun <T> pick(pool: List<T>, answer: T, n: Int = nOpts): List<T> =
        (listOf(answer) + pool.filter { it != answer }.shuffled(rnd).take(n - 1)).shuffled(rnd)

    private val animals get() = Content.animals.all
    private val words: List<Item> get() =
        Content.animals.all + Content.home.all + Content.plants.categories.filter { it.id != "colors" }.flatMap { it.items }

    /** The last questions asked, so the same one does not come back straight away. */
    private val recent = ArrayDeque<String>()

    fun next(kind: QuizKind): Question {
        var q = make(kind)
        var tries = 0
        while ((q.say + "|" + q.answer) in recent && tries++ < 12) q = make(kind)
        recent.addLast(q.say + "|" + q.answer)
        while (recent.size > 3) recent.removeFirst()
        return q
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
    }

    private fun itemOpt(i: Item) = Opt(i.id, img = i.img)

    private fun pictureQuestion(pool: List<Item>, prefix: String, definite: Boolean, skillPrefix: String, listenOnly: Boolean = false): Question {
        val a = pool.random(rnd)
        val prompt = when {
            listenOnly -> "اسمع واختر الصورة الصحيحة"
            definite -> "أين ${a.ar}؟"
            else -> "اختر صورة: ${a.ar}"
        }
        val say = if (listenOnly) a.ar else prompt
        return Question(prompt, say, "ar", Visual.None, pick(pool, a).map(::itemOpt), a.id, "$skillPrefix:${a.id}")
    }

    private fun listenEn(pool: List<Item>): Question {
        val a = pool.random(rnd)
        return Question("اسمع الكلمة بالإنجليزية واختر صورتها", a.en, "en", Visual.None, pick(pool, a).map(::itemOpt), a.id, "wordEn:${a.id}")
    }

    private fun matchName(): Question {
        val pool = animals + Content.plants.categories.first { it.id == "fruits" }.items
        val a = pool.random(rnd)
        val en = age >= AgeGroup.A6_8 && rnd.nextBoolean()
        val opts = pick(pool, a).map { Opt(it.id, text = if (en) it.en else it.ar, ltr = en) }
        return Question("ما اسم هذه الصورة؟", "ما اسم هذه الصورة؟", "ar", Visual.Pic(a.img), opts, a.id, if (en) "wordEn:${a.id}" else "wordAr:${a.id}")
    }

    private fun pickLetter(ar: Boolean): Question {
        val pool = if (ar) Content.arLetters else Content.enLetters
        val a = pool.random(rnd)
        val opts = pick(pool, a).map { Opt(it.char, text = it.char, ltr = !ar) }
        return if (ar) Question("أين حرف ${a.name}؟", "أين حرف ${a.name}؟", "ar", Visual.None, opts, a.char, "ar:${a.char}")
        else Question("Where is the letter ${a.char}?", "Where is the letter ${a.char}?", "en", Visual.None, opts, a.char, "en:${a.char}")
    }

    private fun missingLetter(): Question {
        val ar = age < AgeGroup.A9_10 || rnd.nextBoolean()
        val pool = if (ar) Content.arLetters else Content.enLetters
        val a = pool.random(rnd)
        val rest = if (ar) a.word.drop(1) else a.word.drop(1).lowercase()
        val shown = if (ar) "ـ$rest" else "_$rest"
        val opts = pick(pool, a).map { Opt(it.char, text = it.char, ltr = !ar) }
        return Question(
            "بأي حرف تبدأ كلمة «${a.word}»؟", if (ar) "بأي حرف تبدأ كلمة ${a.word}؟" else a.word, if (ar) "ar" else "en",
            Visual.PicText(a.img, shown, ltr = !ar), opts, a.char, if (ar) "ar:${a.char}" else "en:${a.char}",
        )
    }

    private fun capitalSmall(): Question {
        val a = Content.enLetters.random(rnd)
        val opts = pick(Content.enLetters, a).map { Opt(it.char, text = it.char.lowercase(), ltr = true) }
        return Question("ما الحرف الصغير للحرف ${a.char}؟", "${a.char}", "en", Visual.Big(a.char, ltr = true), opts, a.char, "enCase:${a.char}")
    }

    private fun colors(): Question {
        val pool = Content.plants.categories.first { it.id == "colors" }.items
        val a = pool.random(rnd)
        val en = age >= AgeGroup.A6_8 && rnd.nextBoolean()
        val opts = pick(pool, a).map { Opt(it.id, color = it.color) }
        val prompt = if (en) "Which one is ${a.en}?" else "أين اللون ال${a.ar}؟"
        return Question(prompt, if (en) "Which one is ${a.en}?" else "أين اللون ${a.ar}؟", if (en) "en" else "ar", Visual.None, opts, a.id, if (en) "wordEn:${a.id}" else "wordAr:${a.id}")
    }

    private fun shapes(): Question {
        val pool = ShapeKind.entries.toList().let { if (age == AgeGroup.A2_3) it.take(4) else it }
        val a = pool.random(rnd)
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
        val top = if (level <= 1) 5 else 10
        val a = rnd.nextInt(1, top + 1); val b = rnd.nextInt(1, top + 1)
        val vis = if (a * b <= 25) Visual.Groups(a, b) else Visual.Big("$a × $b", ltr = true)
        return Question("$a × $b = ؟", "$a ضرب $b", "ar", vis, numberOpts(a * b, 0, 100), "${a * b}", "math:mul")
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
        val a = pool.random(rnd)
        return Question("لمن هذا الظل؟", "لمن هذا الظل؟", "ar", Visual.Shadow(a.img), pick(pool, a).map(::itemOpt), a.id, "logic:shadow")
    }

    private fun pattern(): Question {
        val useShapes = rnd.nextBoolean()
        val colors = Content.plants.categories.first { it.id == "colors" }.items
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
        val a = pool.random(rnd)
        return Question("من صاحب هذا الصوت؟", "من صاحب هذا الصوت؟", "ar", Visual.None, pick(pool, a).map(::itemOpt), a.id, "item:${a.id}", sound = a.id)
    }

    private fun manners(): Question {
        val i = mannerIndex; mannerIndex = (mannerIndex + 1) % Content.manners.size
        val m = Content.manners[i]
        val opts = listOf(Opt("ok", text = m.right), Opt("no", text = m.wrong)).shuffled(rnd)
        return Question(m.question, m.question, "ar", Visual.Scene("manner_$i"), opts, "ok", "manner:$i", after = m.say)
    }
}
