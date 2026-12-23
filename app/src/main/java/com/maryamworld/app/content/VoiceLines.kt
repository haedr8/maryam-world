package com.maryamworld.app.content

/**
 * Every sentence the app can say from a recording instead of the phone's voice.
 * A recording lives in assets/audio/<lang>/<key>.mp3. When the app speaks a sentence that is
 * listed here and the file exists, the recording is played; otherwise the phone's voice is used.
 * tools/audio_manifest.py reads this file and Content.kt to make the recording list.
 */
object VoiceLines {
    /** Maryam's fixed sentences (Arabic). Keep the exact text used in the code. */
    val maryam = listOf(
        "praise_g1" to "أحسنتِ يا بطلة!", "praise_b1" to "أحسنتَ يا بطل!",
        "praise_g2" to "ممتازة!", "praise_b2" to "ممتاز!",
        "praise_g3" to "برافو عليكِ!", "praise_b3" to "برافو عليك!",
        "encourage_g" to "لا بأس يا بطلة، لنحاول مرة أخرى!", "encourage_b" to "لا بأس يا بطل، لنحاول مرة أخرى!",
        "lesson_done_g" to "أنهيتِ الدرس! أنتِ رائعة", "lesson_done_b" to "أنهيتَ الدرس! أنتَ رائع",
        "game_done_g" to "أنهيتِ اللعبة! أنتِ رائعة", "game_done_b" to "أنهيتَ اللعبة! أنتَ رائع",
        "memory_intro" to "اقلب بطاقتين، وابحث عن الحيوانين المتشابهين",
        "spot_intro" to "ابحث عن الأشياء المختلفة بين الصورتين",
        "count_q" to "كم واحدة ترى؟ لنعدّ معاً",
        "name_q" to "ما اسم هذه الصورة؟",
        "bigger_q" to "أيهما أكبر؟", "smaller_q" to "أيهما أصغر؟",
        "order_numbers" to "رتّب الأرقام من الأصغر إلى الأكبر",
        "good_night" to "تصبحون على خير",
        "odd_q" to "أيهم مختلف؟", "shadow_q" to "لمن هذا الظل؟", "pattern_q" to "ماذا يأتي بعد؟", "sound_q" to "من صاحب هذا الصوت؟",
    )

    /** A piece of a longer sentence. The app joins pieces to say sentences that change (questions, sums...). */
    data class P(val key: String, val lang: String, val text: String)

    /** Sentence pieces. Joined with words that already have recordings: «أين» + «قطة», «عندنا» + «خمسة» + «ثم أضفنا»... */
    val parts = listOf(
        P("p_where", "ar", "أين"), P("p_pick_picture", "ar", "اختر صورة"), P("p_where_letter", "ar", "أين حرف"),
        P("p_starts_with", "ar", "بأي حرف تبدأ كلمة"), P("p_where_color", "ar", "أين اللون"),
        P("p_we_have", "ar", "عندنا"), P("p_then_added", "ar", "ثم أضفنا"), P("p_how_many_now", "ar", "كم أصبح لدينا؟"),
        P("p_then_went", "ar", "ثم ذهبت"), P("p_how_many_left", "ar", "كم بقي؟"), P("p_times", "ar", "ضرب"),
        P("p_spell", "ar", "رتّب الحروف لتكتب كلمة"), P("p_tap_letter", "ar", "اضغط على حرف"),
        P("p_collect", "ar", "اجمع"), P("p_stars_to_open", "ar", "نجوم لنفتح"),
        P("p_finish_level", "ar", "أكمل مستوى"), P("p_twice_first", "ar", "مرتين أولاً"),
        P("level_1", "ar", "سهل"), P("level_2", "ar", "متوسط"), P("level_3", "ar", "متقدم"),
        P("zone_animals", "ar", "حديقة الحيوانات"), P("zone_letters", "ar", "مدينة الحروف"), P("zone_numbers", "ar", "مدينة الأرقام"),
        P("zone_home", "ar", "بيت العائلة"), P("zone_plants", "ar", "حديقة النباتات"), P("zone_words", "ar", "مدينة الكلمات"),
        P("zone_manners", "ar", "بيت الأخلاق"), P("zone_games", "ar", "عالم الألعاب"), P("zone_helpmama", "ar", "بيت ماما وبابا"),
        P("zone_stories", "ar", "مكتبة الحكايات"),
        P("shape_circle", "ar", "الدائرة"), P("shape_square", "ar", "المربع"), P("shape_triangle", "ar", "المثلث"),
        P("shape_star", "ar", "النجمة"), P("shape_heart", "ar", "القلب"), P("shape_rect", "ar", "المستطيل"),
        P("p_help_mama_g", "ar", "هل تساعدين ماما في"), P("p_help_mama_b", "ar", "هل تساعد ماما في"),
        P("task_toys", "ar", "ترتيب الألعاب"), P("task_clothes", "ar", "وضع الملابس في السلة"),
        P("task_table", "ar", "ترتيب المائدة"), P("task_books", "ar", "وضع الكتب في الحقيبة"),
        P("p_drag_all_to", "ar", "اسحب كل شيء إلى"),
        P("target_box", "ar", "الصندوق"), P("target_basket", "ar", "سلة الملابس"), P("target_plate", "ar", "المائدة"), P("target_bag", "ar", "الحقيبة"),
        P("p_hear_pick_letter", "ar", "اسمع الصوت واختر الحرف"), P("p_hear_pick_haraka", "ar", "اسمع واختر الحركة الصحيحة"),
        P("q_result", "ar", "كم الناتج؟"), P("q_habitat", "ar", "أين يعيش هذا الحيوان؟"),
        P("habitat_sea", "ar", "يعيش في البحر"), P("habitat_farm", "ar", "يعيش في المزرعة"),
        P("habitat_forest", "ar", "يعيش في الغابة"), P("habitat_desert", "ar", "يعيش في الصحراء"),
        P("sense_eye", "ar", "بماذا نرى؟"), P("sense_ear", "ar", "بماذا نسمع؟"), P("sense_nose", "ar", "بماذا نشمّ؟"),
        P("sense_mouth", "ar", "بماذا نتذوّق؟"), P("sense_hand", "ar", "بماذا نلمس؟"),
        P("draw_start", "ar", "هيا نرسم!"), P("draw_color", "ar", "اختر لوناً واضغط على الصورة لتلوّنها"),
        P("draw_nice", "ar", "رسمة جميلة!"), P("draw_done_g", "ar", "لوّنتِ الصورة كلها! رائعة"), P("draw_done_b", "ar", "لوّنتَ الصورة كلها! رائع"),
        P("album_hint", "ar", "اجمع النجوم لتفتح ملصقات جديدة!"),
        P("next_game", "ar", "هيا نلعب لعبة جديدة!"),
        P("break_title", "ar", "استراحة قصيرة!"),
        P("break_0", "ar", "هيا نتمطّط مثل القطة!"), P("break_1", "ar", "هيا نشرب ماءً!"),
        P("break_2", "ar", "هيا ننظر من النافذة إلى شيء بعيد"), P("break_3", "ar", "هيا نقفز خمس قفزات مثل الضفدع!"),
        P("break_4", "ar", "هيا نغمض عيوننا ونعدّ إلى خمسة"), P("break_5", "ar", "هيا نرسم دائرة كبيرة بأيدينا في الهواء"),
        P("haraka_a", "ar", "فتحة"), P("haraka_i", "ar", "كسرة"), P("haraka_u", "ar", "ضمة"),
        P("p_where_letter_en", "en", "Where is the letter"), P("p_which_one_en", "en", "Which one is"), P("p_tap_letter_en", "en", "Tap the letter"),
    )

    fun syllableKey(index: Int, h: Content.Haraka) = "syl_ar_%02d_%s".format(index, h.code)
    fun letterKey(lang: String, index: Int) = "letter_${lang}_%02d".format(index + 1)
    fun letterSay(lang: String, l: Content.Letter) = if (lang == "ar") "${l.name}. ${l.char}. ${l.word}" else "${l.char}. ${l.char} is for ${l.word}"

    private val map: Map<Pair<String, String>, String> by lazy {
        val m = HashMap<Pair<String, String>, String>()
        fun put(lang: String, text: String, key: String) { val k = lang to text.trim(); if (k !in m) m[k] = key }
        maryam.forEach { (k, t) -> put("ar", t, k) }
        Content.books.values.forEach { b -> b.all.forEach { put("ar", it.ar, it.id); put("en", it.en, it.id) } }
        for (n in 1..20) { put("ar", Content.arNumberNames[n], "num_$n"); put("en", Content.enNumberNames[n], "num_$n") }
        Content.arLetters.forEachIndexed { i, l -> put("ar", letterSay("ar", l), letterKey("ar", i)) }
        Content.enLetters.forEachIndexed { i, l -> put("en", letterSay("en", l), letterKey("en", i)) }
        Content.manners.forEachIndexed { i, x -> put("ar", x.question, "manner_q_$i"); put("ar", x.say, "manner_say_$i") }
        Content.stories.forEach { s ->
            s.pages.forEachIndexed { p, t -> put("ar", t, "story_${s.id}_$p") }
            s.questions.forEachIndexed { q, x -> put("ar", x.q, "storyq_${s.id}_$q") }
            if (!s.bedtime) put("ar", storyEnd(s), "story_end_${s.id}") // bedtime stories end with «تصبحون على خير»
        }
        Reading.allLines.forEach { put("ar", it.text, it.key) }
        Family.lines.forEach { put(it.lang, it.text, it.key) }
        Kinder.lines.forEach { put(it.lang, it.text, it.key) }
        // pieces last, so a sentence that already has its own recording keeps it
        parts.forEach { put(it.lang, it.text, it.key) }
        Labels.lines.forEach { put(it.lang, it.text, it.key) }
        Content.arLetters.forEachIndexed { i, l ->
            val n = "%02d".format(i + 1)
            put("ar", l.name, "lname_ar_$n"); put("ar", l.char, m.getValue("ar" to l.name)); put("ar", l.word, "lword_ar_$n") // «عين» is already the eye's recording
        }
        Content.enLetters.forEachIndexed { i, l ->
            val n = "%02d".format(i + 1)
            put("en", l.char, "lchar_en_$n"); put("en", l.word, "lword_en_$n")
        }
        // letter sounds with harakat (بَ بِ بُ): looked up by their exact text, harakat included
        Content.arLetters.indices.forEach { i -> Content.Haraka.entries.forEach { h -> put("ar", Content.syllable(i, h), syllableKey(i, h)) } }
        m
    }

    fun storyEnd(s: Content.Story) = if (s.iraqi) "خلصت الحكاية! تعلّمنا ${s.lesson}" else "انتهت القصة! تعلّمنا ${s.lesson}"

    /** The recording key for a sentence, or null when it has none. */
    fun keyFor(lang: String, text: String): String? = map[lang to text.trim()]

    private val marks = Regex("[\u064B-\u0652\u0640]")
    private val punct = Regex("[«»،,.؟?!:؛\"()]")
    private val spaces = Regex("\\s+")
    /** Text in a form that ignores harakat, punctuation and capital letters. */
    fun norm(s: String) = s.replace(marks, "").replace(punct, " ").lowercase().trim().replace(spaces, " ")

    private val byNorm: Map<String, Map<String, String>> by lazy {
        val r = mapOf("ar" to HashMap<String, String>(), "en" to HashMap<String, String>())
        map.forEach { (lt, key) -> val n = norm(lt.second); val t = r[lt.first]; if (n.isNotEmpty() && t != null && n !in t) t[n] = key } // no putIfAbsent: Android 6
        r
    }

    /**
     * Splits a sentence into pieces that all have recordings, e.g. «عندنا 5، ثم أضفنا 2. كم أصبح لدينا؟»
     * → عندنا · خمسة · ثم أضفنا · اثنان · كم أصبح لدينا. Returns (lang, key) pairs, or null if a piece is missing.
     * A name before «،» at the start («مريم، هل تساعدين...») is left out, since names are not recorded.
     */
    fun pieces(lang: String, text: String): List<Pair<String, String>>? =
        split(lang, text) ?: text.indexOf('،').takeIf { it in 1..20 }?.let { split(lang, text.substring(it + 1)) }

    private fun split(lang: String, text: String): List<Pair<String, String>>? {
        val numbers = if (lang == "ar") Content.arNumberNames else Content.enNumberNames
        val toks = norm(text).split(" ").filter { it.isNotEmpty() }.map { t ->
            t.toIntOrNull()?.let { n -> if (n in 1..20) norm(numbers[n]) else return null } ?: t
        }
        if (toks.isEmpty()) return null
        val other = if (lang == "ar") "en" else "ar"
        val best = arrayOfNulls<List<Pair<String, String>>>(toks.size + 1)
        best[0] = emptyList()
        for (i in 0 until toks.size) {
            val b = best[i] ?: continue
            for (j in minOf(toks.size, i + 10) downTo i + 1) {
                val seg = toks.subList(i, j).joinToString(" ")
                val hit = byNorm[lang]?.get(seg)?.let { lang to it } ?: byNorm[other]?.get(seg)?.let { other to it } ?: continue
                val cand = b + hit
                if (best[j] == null || best[j]!!.size > cand.size) best[j] = cand
            }
        }
        return best[toks.size]
    }

    /** All (key, lang, text) – used by tests to check recordings belong to real sentences. */
    val all: List<Triple<String, String, String>> get() = map.entries.map { Triple(it.value, it.key.first, it.key.second) }
}
