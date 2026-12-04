package com.maryamworld.app.content

/**
 * The reading path: letter sounds → words → sentences → little stories the child reads.
 * Everything is written with full harakat, so a beginner can read every letter.
 * Each line has its own recording (key); the picture is one of the app's item pictures.
 */
object Reading {
    /** A line to read, its recording key and the picture that matches it. */
    data class Line(val key: String, val img: String, val text: String)

    /** A word: the item (its recording is the item's name) and how it is written with harakat. */
    data class Word(val itemId: String, val text: String)

    data class Tale(val id: String, val title: String, val lines: List<Line>)

    /** The four steps of the path, in order. */
    val levels = listOf("المقاطع", "الكلمات", "الجمل", "القصص")
    val levelIcons = listOf("بَ", "🐱", "📝", "📖")

    /** Spoken instructions, one per step, plus the end. */
    val prompts = listOf(
        Line("read_p_1", "", "اسمع المقطع واختر ما تسمع"),
        Line("read_p_2", "", "اقرأ الكلمة واختر صورتها"),
        Line("read_p_3", "", "اقرأ الجملة واختر صورتها"),
        Line("read_p_4", "", "اقرأ القصة مع مريم"),
    )

    val words = listOf(
        Word("lion", "أَسَد"), Word("cat", "قِطَّة"), Word("dog", "كَلْب"), Word("door", "بَاب"),
        Word("bear", "دُبّ"), Word("hand", "يَد"), Word("mouth", "فَم"), Word("pencil", "قَلَم"),
        Word("ball", "كُرَة"), Word("eye", "عَيْن"), Word("fish", "سَمَكَة"), Word("rose", "وَرْدَة"),
        Word("camel", "جَمَل"), Word("duck", "بَطَّة"), Word("banana", "مَوْزَة"), Word("tree", "شَجَرَة"),
        Word("bed", "سَرِير"), Word("cup", "كُوب"), Word("monkey", "قِرْد"), Word("tiger", "نَمِر"),
    )

    val sentences = listOf(
        Line("read_s_01", "lion", "هٰذا أَسَدٌ كَبِيرٌ."),
        Line("read_s_02", "cat", "القِطَّةُ تَشْرَبُ الحَلِيبَ."),
        Line("read_s_03", "sun", "الشَّمْسُ ساطِعَةٌ."),
        Line("read_s_04", "banana", "أَكَلَ عَلِيٌّ مَوْزَةً."),
        Line("read_s_05", "rose", "الوَرْدَةُ حَمْراءُ."),
        Line("read_s_06", "bicycle", "أَنا أَرْكَبُ الدَّرّاجَةَ."),
        Line("read_s_07", "fish", "السَّمَكَةُ تَسْبَحُ في الماءِ."),
        Line("read_s_08", "ball", "لَعِبْتُ بِالكُرَةِ."),
        Line("read_s_09", "duck", "البَطَّةُ صَفْراءُ."),
        Line("read_s_10", "door", "فَتَحَ أَبي البابَ."),
        Line("read_s_11", "airplane", "الطّائِرَةُ في السَّماءِ."),
        Line("read_s_12", "heart", "أُحِبُّ أُمّي."),
        Line("read_s_13", "apple", "التُّفّاحَةُ لَذِيذَةٌ."),
        Line("read_s_14", "crescent", "القَمَرُ يَلْمَعُ في اللَّيْلِ."),
        Line("read_s_15", "bed", "نامَ الطِّفْلُ في السَّرِيرِ."),
        Line("read_s_16", "pencil", "أَكْتُبُ بِالقَلَمِ."),
    )

    val tales = listOf(
        Tale("cat", "مَرْيَمُ وَالقِطَّةُ", listOf(
            Line("read_t_cat_0", "wave_hand", "هٰذِهِ مَرْيَمُ."),
            Line("read_t_cat_1", "cat", "عِنْدَ مَرْيَمَ قِطَّةٌ صَغِيرَةٌ."),
            Line("read_t_cat_2", "cup", "القِطَّةُ تُحِبُّ الحَلِيبَ."),
            Line("read_t_cat_3", "heart", "مَرْيَمُ تُحِبُّ قِطَّتَها."),
        )),
        Tale("rain", "الشَّمْسُ وَالمَطَرُ", listOf(
            Line("read_t_rain_0", "sun", "طَلَعَتِ الشَّمْسُ."),
            Line("read_t_rain_1", "cloud", "جاءَتْ غَيْمَةٌ."),
            Line("read_t_rain_2", "umbrella", "نَزَلَ المَطَرُ."),
            Line("read_t_rain_3", "rose", "فَرِحَتِ الوَرْدَةُ."),
        )),
        Tale("ball", "الكُرَةُ الحَمْراءُ", listOf(
            Line("read_t_ball_0", "ball", "عِنْدي كُرَةٌ حَمْراءُ."),
            Line("read_t_ball_1", "slide", "رَمَيْتُ الكُرَةَ عالِياً."),
            Line("read_t_ball_2", "dog", "رَكَضَ الكَلْبُ إِلى الكُرَةِ."),
            Line("read_t_ball_3", "teddy", "لَعِبْنا مَعاً."),
        )),
        Tale("garden", "في الحَدِيقَةِ", listOf(
            Line("read_t_garden_0", "tree", "ذَهَبْنا إِلى الحَدِيقَةِ."),
            Line("read_t_garden_1", "butterfly", "رَأَيْنا فَراشَةً جَمِيلَةً."),
            Line("read_t_garden_2", "rose", "شَمَمْنا الوَرْدَ."),
            Line("read_t_garden_3", "apple", "أَكَلْنا تُفّاحاً."),
        )),
        Tale("morning", "الصَّباحُ", listOf(
            Line("read_t_morning_0", "sunrise", "اسْتَيْقَظَ عَلِيٌّ."),
            Line("read_t_morning_1", "soap", "غَسَلَ يَدَيْهِ."),
            Line("read_t_morning_2", "bread", "أَكَلَ خُبْزاً وَبَيْضاً."),
            Line("read_t_morning_3", "cup", "شَرِبَ الحَلِيبَ."),
        )),
    )

    /** Every line that has its own recording. */
    val allLines: List<Line> get() = prompts + sentences + tales.flatMap { it.lines }

    /** A word split into letters with their harakat («قِطَّة» → قِ · طَّ · ة), for reading letter by letter. */
    fun letters(word: String): List<String> {
        val out = ArrayList<String>()
        word.forEach { ch -> if (ch in 'ً'..'ْ' && out.isNotEmpty()) out[out.lastIndex] = out.last() + ch else out.add(ch.toString()) }
        return out
    }
}
