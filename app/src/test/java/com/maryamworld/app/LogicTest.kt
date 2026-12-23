package com.maryamworld.app

import com.maryamworld.app.content.Content
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.DayStat
import com.maryamworld.app.data.Mastery
import com.maryamworld.app.data.Progress
import com.maryamworld.app.games.QuizEngine
import com.maryamworld.app.games.QuizKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LogicTest {
    /** A pretend child plays for 3 weeks: mistakes come back for review, then stop once they are fixed. */
    @Test fun adaptiveReviewsMistakesThenMovesOn() {
        val day = com.maryamworld.app.games.Adaptive.DAY
        val items = (1..20).map { "item:a$it" }
        val start = 1_000_000_000_000L
        // the child keeps confusing a3 and a7
        var stats = items.associateWith { com.maryamworld.app.games.SkillStat(3, 3, 0, start) }.toMutableMap()
        stats["item:a3"] = com.maryamworld.app.games.SkillStat(3, 0, 3, start)
        stats["item:a7"] = com.maryamworld.app.games.SkillStat(3, 1, 3, start)
        val a = com.maryamworld.app.games.Adaptive(stats, start + day, Random(1))
        val picks = (1..300).map { a.pick(items) { it } }
        val reviewShare = picks.count { it == "item:a3" || it == "item:a7" } / 300.0
        assertTrue("mistakes should come back often (got $reviewShare)", reviewShare > 0.25)
        // after they are fixed (many right answers), they are asked like everything else
        stats["item:a3"] = com.maryamworld.app.games.SkillStat(12, 10, 3, start)
        stats["item:a7"] = com.maryamworld.app.games.SkillStat(12, 10, 3, start)
        val b = com.maryamworld.app.games.Adaptive(stats, start + day, Random(1))
        val later = (1..300).map { b.pick(items) { it } }.count { it == "item:a3" || it == "item:a7" } / 300.0
        assertTrue("fixed items should not dominate (got $later)", later < 0.2)
    }

    @Test fun adaptiveChoicesFollowTheChild() {
        val good = (1..10).associate { "item:x$it" to com.maryamworld.app.games.SkillStat(3, 3, 0, 0L) }
        val weak = (1..10).associate { "item:x$it" to com.maryamworld.app.games.SkillStat(3, 1, 2, 0L) }
        assertEquals(1, com.maryamworld.app.games.Adaptive(good, 0L, Random(1)).optionShift("item:"))
        assertEquals(-1, com.maryamworld.app.games.Adaptive(weak, 0L, Random(1)).optionShift("item:"))
        assertEquals(0, com.maryamworld.app.games.Adaptive(emptyMap(), 0L, Random(1)).optionShift("item:"))
    }

    @Test fun dailyLessonFitsTheAge() {
        for (age in AgeGroup.entries) {
            val e = QuizEngine(age, 1, Random(3))
            repeat(40) { val q = e.next(QuizKind.DAILY); assertTrue(q.answer in q.options.map { it.id }) }
        }
        assertTrue(QuizKind.ADD !in QuizEngine(AgeGroup.A2_3).dailyKinds())
    }

    /** The same question never comes twice in a row (and not within 3 questions when the pool allows it). */
    @Test fun questionsDoNotRepeatRightAway() {
        for (kind in listOf(QuizKind.WHERE_ANIMAL, QuizKind.PICK_AR_LETTER, QuizKind.COLORS, QuizKind.ADD, QuizKind.SHADOW)) {
            val e = QuizEngine(AgeGroup.A6_8, 2, Random(5))
            var last = ""
            repeat(80) {
                val q = e.next(kind); val k = q.say + "|" + q.answer
                assertTrue("$kind repeated: $k", k != last); last = k
            }
        }
    }

    @Test fun everyAnimalSoundFileIsThere() {
        val dir = listOf(java.io.File("src/main/assets/sounds"), java.io.File("app/src/main/assets/sounds")).first { it.isDirectory }
        val missing = Content.animalSounds.filter { !java.io.File(dir, "$it.mp3").isFile }
        assertTrue("animal sounds missing: $missing", missing.isEmpty())
        val unknown = Content.animalSounds.filter { id -> Content.animals.all.none { it.id == id } }
        assertTrue("not animals: $unknown", unknown.isEmpty())
    }

    /** Every question and instruction the games say can be built from recorded pieces (no phone voice needed). */
    @Test fun everySpokenSentenceIsRecorded() {
        val v = com.maryamworld.app.content.VoiceLines
        fun ok(lang: String, t: String) = v.keyFor(lang, t) != null || v.pieces(lang, t) != null
        val missing = sortedSetOf<String>()
        for (age in AgeGroup.entries) for (level in 1..3) for (kind in QuizKind.entries) {
            val e = QuizEngine(age, level, Random(7 * age.ordinal + level))
            repeat(40) {
                val q = e.next(kind); if (!ok(q.sayLang, q.say)) missing += "${q.sayLang}: ${q.say}"
                // a letter sound must have its own recording: harakat are lost when a sentence is joined from pieces
                q.then?.let { if (v.keyFor("ar", it) == null) missing += "ar: $it" }
                q.after?.let { if (!ok("ar", it)) missing += "ar: $it" }
            }
        }
        Content.arLetters.forEach { if (!ok("ar", "اضغط على حرف ${it.name}")) missing += it.name; if (!ok("ar", it.char)) missing += it.char }
        Content.enLetters.forEach { if (!ok("en", "Tap the letter ${it.char}")) missing += it.char }
        Content.spellWords.forEach { if (!ok("ar", "رتّب الحروف لتكتب كلمة ${it.word}")) missing += it.word }
        for (girl in listOf(true, false)) Content.tasks.forEach { t ->
            val s = "مريم، هل ${if (girl) "تساعدين" else "تساعد"} ماما في ${t.ask}؟ اسحب كل شيء إلى ${t.targetName}"
            if (!ok("ar", s)) missing += s
        }
        listOf(3 to "بيت العائلة", 6 to "حديقة النباتات", 10 to "مدينة الكلمات", 14 to "عالم الألعاب").forEach { (n, z) ->
            if (!ok("ar", "اجمع $n نجوم لنفتح $z")) missing += z
        }
        listOf("سهل", "متوسط").forEach { if (!ok("ar", "أكمل مستوى «$it» مرتين أولاً")) missing += it }
        assertTrue("sentences without recordings: $missing", missing.isEmpty())
    }

    /** Every song in the Ramadan corner has its sung file, and no song file is left over. */
    @Test fun everySongHasItsFile() {
        val dir = listOf(java.io.File("src/main/assets/songs"), java.io.File("app/src/main/assets/songs")).first { it.isDirectory }
        val ids = com.maryamworld.app.content.Family.songs.map { it.id }
        val missing = ids.filter { val f = java.io.File(dir, "$it.mp3"); !f.isFile || f.length() < 50_000 }
        assertTrue("songs without a file: $missing", missing.isEmpty())
        val extra = dir.list().orEmpty().filter { it.removeSuffix(".mp3") !in ids }
        assertTrue("song files no song uses: $extra", extra.isEmpty())
    }

    /** Every sentence the app knows has a real recording in both places it is used, and no file is left over. */
    @Test fun everySentenceHasItsRecording() {
        val dir = listOf(java.io.File("src/main/assets/audio"), java.io.File("app/src/main/assets/audio")).first { it.isDirectory }
        val missing = com.maryamworld.app.content.VoiceLines.all
            .map { (key, lang, _) -> "$lang/$key" }.distinct()
            .filter { val f = java.io.File(dir, "$it.mp3"); !f.isFile || f.length() < 1500 }
        assertTrue("missing or empty recordings: $missing", missing.isEmpty())
        val known = com.maryamworld.app.content.VoiceLines.all.map { (key, lang, _) -> "$lang/$key.mp3" }.toSet()
        val extra = listOf("ar", "en").flatMap { l -> java.io.File(dir, l).list().orEmpty().map { "$l/$it" } }.filter { it !in known }
        assertTrue("recordings that no sentence uses: $extra", extra.isEmpty())
    }

    /** Drawing, the sticker album and the science questions say only recorded lines; every sticker has a name and a picture. */
    @Test fun newCornersAreRecorded() {
        val v = com.maryamworld.app.content.VoiceLines
        listOf("هيا نرسم!", "اختر لوناً واضغط على الصورة لتلوّنها", "رسمة جميلة!", "لوّنتِ الصورة كلها! رائعة",
            "لوّنتَ الصورة كلها! رائع", "اجمع النجوم لتفتح ملصقات جديدة!", "هيا نلعب لعبة جديدة!")
            .forEach { assertTrue("no recording: $it", v.keyFor("ar", it) != null) }
        val names = Content.books.values.flatMap { it.all }.associate { it.img to it.ar }
        com.maryamworld.app.ui.screens.Stickers.ids.forEach { assertTrue("sticker without a name: $it", names[it] != null && v.keyFor("ar", names.getValue(it)) != null) }
        Content.plants.categories.first { it.id == "colors" }.items.forEach { assertTrue("colour not recorded: ${it.ar}", v.keyFor("ar", it.ar) != null) }
        assertEquals(0, com.maryamworld.app.ui.screens.Stickers.unlocked(2))
        assertEquals(2, com.maryamworld.app.ui.screens.Stickers.unlocked(7))
        // every habitat animal is in the zoo book, and every habitat has its sentence
        Content.habitats.forEach { (h, ids) -> assertTrue(Content.habitatSay.containsKey(h)); ids.forEach { assertTrue(it, Content.animals.all.any { a -> a.id == it }) } }
    }

    /** Number patterns and division always have their answer among the choices. */
    @Test fun newMathIsAnswerable() {
        AgeGroup.entries.forEach { age ->
            val e = QuizEngine(age, 2, kotlin.random.Random(3))
            listOf(QuizKind.NUMBER_PATTERN, QuizKind.DIVIDE, QuizKind.HABITAT, QuizKind.SENSES).forEach { k ->
                repeat(30) { val q = e.next(k); assertTrue("$k ${q.prompt}", q.options.any { it.id == q.answer }) }
            }
        }
    }

    /** The day's limit follows the child's age unless the parent chose one; every break line is recorded. */
    @Test fun healthyScreenTime() {
        val w = com.maryamworld.app.data.Wellbeing
        assertEquals(20, w.effectiveLimit(w.AUTO, AgeGroup.A2_3))
        assertEquals(60, w.effectiveLimit(w.AUTO, AgeGroup.A9_10))
        assertEquals(0, w.effectiveLimit(0, AgeGroup.A2_3))      // the parent chose "no limit"
        assertEquals(10, w.effectiveLimit(10, AgeGroup.A9_10))
        assertEquals(0, w.effectiveLimit(w.AUTO, null))
        assertTrue(w.breakEverySeconds(AgeGroup.A2_3) < w.breakEverySeconds(AgeGroup.A6_8))
        val v = com.maryamworld.app.content.VoiceLines
        (w.breakIdeas.map { it.text } + w.BREAK_TITLE).forEach { assertTrue("no recording: $it", v.keyFor("ar", it) != null) }
        assertEquals(3, w.togetherToday(20_000L).toSet().size)
        assertEquals(w.breakIdeas[1], w.breakIdea(w.breakIdeas.size + 1))
    }

    /** بَ بِ بُ are three different recordings, and every letter has all three. */
    @Test fun letterSoundsAreAllDifferent() {
        val v = com.maryamworld.app.content.VoiceLines
        val keys = Content.arLetters.indices.flatMap { i -> Content.Haraka.entries.map { h -> v.keyFor("ar", Content.syllable(i, h)) } }
        assertTrue("every letter sound has a recording", keys.all { it != null && it.startsWith("syl_ar_") })
        assertEquals("no two sounds share a recording", keys.size, keys.toSet().size)
        assertEquals(listOf("بـ", "ـبـ", "ـب").map { it.replace('ـ', '\u0640') }, Content.letterForms("ب"))
        assertEquals("د", Content.letterForms("د")[0])
    }

    @Test fun everyQuestionIsAnswerable() {
        for (age in AgeGroup.entries) for (level in 1..3) for (kind in QuizKind.entries) {
            val e = QuizEngine(age, level, Random(age.ordinal * 100 + level * 10 + kind.ordinal))
            repeat(60) {
                val q = e.next(kind)
                val ids = q.options.map { it.id }
                assertTrue("$kind/$age: answer must be an option", q.answer in ids)
                assertEquals("$kind/$age: options must be different", ids.size, ids.toSet().size)
                assertTrue("$kind/$age: at least 2 options", ids.size >= 2)
                assertTrue("$kind/$age: prompt", q.prompt.isNotBlank() && q.say.isNotBlank() && q.skill.isNotBlank())
            }
        }
    }

    @Test fun mathIsCorrect() {
        val e = QuizEngine(AgeGroup.A6_8, 3, Random(7))
        repeat(200) {
            val add = e.next(QuizKind.ADD)
            val (a, b) = Regex("""(\d+) \+ (\d+)""").find(add.prompt)!!.destructured
            assertEquals("${a.toInt() + b.toInt()}", add.answer)
            val sub = e.next(QuizKind.SUB)
            val (x, y) = Regex("""(\d+) − (\d+)""").find(sub.prompt)!!.destructured
            assertEquals("${x.toInt() - y.toInt()}", sub.answer)
            assertTrue(sub.answer.toInt() >= 0)
        }
    }

    @Test fun smallChildrenGetSmallNumbersAndTwoChoices() {
        val e = QuizEngine(AgeGroup.A2_3, 1, Random(3))
        repeat(100) {
            val q = e.next(QuizKind.COUNT)
            assertTrue(q.answer.toInt() <= 4)
            assertEquals(2, q.options.size)
        }
    }

    @Test fun contentIsComplete() {
        assertEquals(28, Content.arLetters.size)
        assertEquals(26, Content.enLetters.size)
        for (b in Content.books.values) {
            val ids = b.all.map { it.id }
            assertEquals("duplicate ids in ${b.id}", ids.size, ids.toSet().size)
            assertTrue(b.all.all { it.ar.isNotBlank() && it.en.isNotBlank() })
        }
        assertTrue(Content.stories.all { it.pages.size == 4 && it.questions.all { q -> q.answer in q.options.indices } })
        assertTrue(Content.stories.any { it.bedtime })
        assertTrue(Content.spellWords.all { it.letters.isNotEmpty() })
        // Safety rule for "ساعد ماما": no knives, fire, electricity or cleaning products
        val unsafe = listOf("knife", "fire", "stove", "plug", "bleach")
        assertTrue(Content.tasks.flatMap { it.items }.none { it in unsafe })
    }

    @Test fun masteryRules() {
        assertTrue(Mastery.mastered(Progress(1, "x", correct = 3, wrong = 1)))
        assertTrue(!Mastery.mastered(Progress(1, "x", correct = 3, wrong = 3)))
        assertTrue(Mastery.needsReview(Progress(1, "x", correct = 1, wrong = 2)))
        assertTrue(!Mastery.needsReview(Progress(1, "x", correct = 5, wrong = 2)))
    }

    @Test fun reportWeekAndSuggestion() {
        val cal = java.util.Calendar.getInstance()
        val f = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val today = f.format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_YEAR, -8)
        val lastWeekDay = f.format(cal.time)
        val progress = Content.animals.all.take(10).map { Progress(1, "item:${it.id}", seen = 1) } +
            listOf(Progress(1, "math:sub", correct = 1, wrong = 4))
        val r = com.maryamworld.app.ui.screens.ReportData(progress, listOf(DayStat(1, today, correct = 5), DayStat(1, lastWeekDay, correct = 2)))
        assertEquals(7, r.last7.size)
        assertEquals(5, r.thisWeek); assertEquals(2, r.lastWeek)
        assertEquals(10, r.animals.value)
        val s = r.suggestion(com.maryamworld.app.data.Child(1, "مريم"))
        assertTrue(s, s.contains("الحيوانات") && s.contains("الطرح"))
    }

    /** The recording list (design/audio/manifest.tsv) must match what the app really says,
     *  and every recording in assets must belong to a line of that list. */
    @Test fun recordingsMatchTheApp() {
        val manifest = java.io.File("../design/audio/manifest.tsv")
        assertTrue("run tools/audio_manifest.py", manifest.exists())
        val rows = manifest.readLines().drop(1).filter { it.isNotBlank() }.map { it.split("\t") }
        assertTrue(rows.size > 300)
        for (r in rows) {
            val (key, lang, text) = Triple(r[1], r[2], r[3])
            assertEquals("manifest line $key ($lang) is not what the app says", key, com.maryamworld.app.content.VoiceLines.keyFor(lang, text))
        }
        val known = rows.map { "${it[2]}/${it[1]}.mp3" }.toSet()
        val audio = java.io.File("src/main/assets/audio")
        if (audio.exists()) audio.walkTopDown().filter { it.isFile }.forEach {
            val rel = it.relativeTo(audio).path.replace('\\', '/')
            assertTrue("unknown recording $rel", rel in known)
        }
    }

    @Test fun spotTheDifferenceRounds() {
        val pool = com.maryamworld.app.ui.games.spotPool()
        val withPictures = com.maryamworld.app.content.Content.books.values.flatMap { it.all }.filter { it.color == null }.map { it.img }.toSet()
        assertTrue("colour swatches have no picture", pool.all { it in withPictures })
        assertTrue(pool.size >= 20)
        for (age in com.maryamworld.app.data.AgeGroup.entries) {
            val (cells, diffs) = com.maryamworld.app.ui.games.spotSize(age)
            repeat(50) { n ->
                val r = com.maryamworld.app.ui.games.makeSpotRound(pool, cells, diffs, kotlin.random.Random(n))
                assertEquals(cells, r.first.size); assertEquals(cells, r.second.size)
                assertEquals(diffs, r.diffs.size)
                for (i in 0 until cells) assertEquals("cell $i", i in r.diffs, r.first[i] != r.second[i])
                // a changed picture never repeats another picture of either side, so there is only one right answer
                for (i in r.diffs) assertTrue(r.second[i] !in r.first && r.second.count { it == r.second[i] } == 1)
            }
        }
    }

    @Test fun everyGameLightsItsDoneBadge() {
        val child = com.maryamworld.app.data.Child(id = 1, name = "م", ageGroup = com.maryamworld.app.data.AgeGroup.A6_8.name)
        val games = com.maryamworld.app.ZONES.first { it.id == "games" }
        val keys = com.maryamworld.app.ui.screens.activitiesFor(games, child, emptyList(), unlockAll = true).map { com.maryamworld.app.ui.screens.doneSkillOf(it) }
        assertTrue("lesson:SPOTDIFF" in keys); assertTrue("lesson:MEMORY" in keys); assertTrue("help:toys" in keys)
        assertEquals(keys.size, keys.toSet().size)
    }

    /** Every area is on exactly one shelf of the home screen (the kindergarten has its own card). */
    @Test fun everyAreaIsOnTheHomeScreen() {
        val shown = listOf("kinder") + com.maryamworld.app.ZONE_GROUPS.flatMap { it.zones }
        assertEquals(com.maryamworld.app.ZONES.map { it.id }.sorted(), shown.sorted())
    }

    /** Shelves lose no activity, and every tile's name (and the area's question) has a recording. */
    @Test fun everyTileHasAVoice() {
        val silent = mutableSetOf<String>()
        fun check(lang: String, t: String) { if (com.maryamworld.app.content.VoiceLines.keyFor(lang, t) == null && com.maryamworld.app.content.VoiceLines.pieces(lang, t) == null) silent += t }
        for (age in com.maryamworld.app.data.AgeGroup.entries) for (z in com.maryamworld.app.ZONES) {
            val child = com.maryamworld.app.data.Child(id = 1, name = "م", ageGroup = age.name)
            val list = com.maryamworld.app.ui.screens.activitiesFor(z, child, emptyList(), unlockAll = true)
            assertEquals(z.id, list.map { it.id }.sorted(), com.maryamworld.app.ui.screens.shelvesOf(z.id, list).flatMap { it.second }.map { it.id }.sorted())
            list.forEach { check(if (it.id == "en") "en" else "ar", com.maryamworld.app.ui.screens.spokenTitle(it)) }
            if (z.id != "stories") { check("ar", "ماذا تحبين أن نفعل في ${z.title}؟"); check("ar", "ماذا تحب أن نفعل في ${z.title}؟") }
        }
        assertTrue("tiles without a voice: $silent", silent.isEmpty())
    }

    /** Finishing one story must not put a star on the others. */
    @Test fun aStarBelongsToOneActivity() {
        val child = com.maryamworld.app.data.Child(id = 1, name = "م", ageGroup = com.maryamworld.app.data.AgeGroup.A6_8.name)
        for (z in com.maryamworld.app.ZONES) {
            val keys = com.maryamworld.app.ui.screens.activitiesFor(z, child, emptyList(), unlockAll = true).map { com.maryamworld.app.ui.screens.doneSkillOf(it) }
            assertEquals(z.id, keys.size, keys.toSet().size)
        }
    }

    /** Every picture and scene of the kindergarten exists. */
    @Test fun kindergartenPictures() {
        val res = listOf(java.io.File("src/main/res/drawable-nodpi"), java.io.File("app/src/main/res/drawable-nodpi")).first { it.isDirectory }
        val k = com.maryamworld.app.content.Kinder
        val pics = k.missWays.map { it.pic } + k.did.map { it.pic } + k.sequences.flatMap { s -> s.steps.map { it.pic } } + k.bagYes.map { it.pic } + k.bagStay +
            k.weather.map { it.pic } + k.situations.flatMap { listOf(it.goodPic, it.badPic) } +
            com.maryamworld.app.ui.screens.activitiesFor(com.maryamworld.app.ZONES.first { it.id == "kinder" }, com.maryamworld.app.data.Child(1, "م"), emptyList(), true).map { it.img }
        val missing = pics.filter { !java.io.File(res, "e_$it.webp").isFile } +
            listOf("home", "gate", "hug", "wave", "class", "yard", "return", "run").filter { !java.io.File(res, "s_kg_$it.webp").isFile }
        assertTrue("missing pictures: $missing", missing.isEmpty())
        assertTrue(k.bagStay.all { id -> Content.home.all.any { it.id == id } })
        assertTrue(k.dayOrder.all { it in k.titles })
    }

    @Test fun daysToKindergarten() {
        val c = java.util.Calendar.getInstance().apply { set(2027, 8, 10, 23, 30) }
        assertEquals(0, com.maryamworld.app.ui.screens.daysUntil("2027-09-10", c))
        assertEquals(1, com.maryamworld.app.ui.screens.daysUntil("2027-09-11", c))
        assertEquals(-10, com.maryamworld.app.ui.screens.daysUntil("2027-08-31", c))
        assertEquals(null, com.maryamworld.app.ui.screens.daysUntil(null, c))
        assertEquals(null, com.maryamworld.app.ui.screens.daysUntil("abc", c))
    }
}
