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
    )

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
        m
    }

    fun storyEnd(s: Content.Story) = "انتهت القصة! تعلّمنا ${s.lesson}"

    /** The recording key for a sentence, or null when it has none. */
    fun keyFor(lang: String, text: String): String? = map[lang to text.trim()]

    /** All (key, lang, text) – used by tests to check recordings belong to real sentences. */
    val all: List<Triple<String, String, String>> get() = map.entries.map { Triple(it.value, it.key.first, it.key.second) }
}
