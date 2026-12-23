package com.maryamworld.app.content

import com.maryamworld.app.content.VoiceLines.P

/**
 * Content of the new corners (version 1.1):
 *  - «بيت العمّة» with Abu al-Hassan (9) and Layan (5), Maryam's cousins: choose-your-way stories,
 *    a two-player game on one phone and a treasure hunt around the real house (Iraqi dialect).
 *  - «مشاعري»: feelings with Maryam's own faces, a feelings quiz and calm breathing.
 *  - «رمضان والعيد»: a Ramadan counter, a Ramadan and Eid quiz (the stories and words live in Content).
 * Every spoken line is a [P] (key, language, text): tools/audio_manifest.py reads them from this file.
 */
object Family {
    // ---------------- بيت العمّة ----------------
    const val HASSAN = "cousin_hassan"
    const val LAYAN = "cousin_layan"

    /** One page of a choice story: what is said and the wide picture (drawable s_<scene>). */
    data class Page(val line: P, val scene: String)
    data class Choice(val label: P, val pages: List<Page>)
    data class ChoiceStory(val id: String, val title: String, val cover: String, val intro: List<Page>, val ask: P, val good: Choice, val bad: Choice, val lesson: P)

    val retry = P("aunt_retry", "ar", "خلّي نجرّب مرة ثانية!")
    val choose = P("aunt_choose", "ar", "انت اختار، شنو لازم يصير؟")

    val stories = listOf(
        ChoiceStory("toy", "سيارة أبو الحسن", "car",
            listOf(Page(P("aunt_toy_0", "ar", "أبو الحسن جاب سيارة جديدة حمرة، وفرحان بيها هواية."), "aunt_toy_0"),
                Page(P("aunt_toy_1", "ar", "إجت ليان وگالت: أبو الحسن، أگدر ألعب بيها شوية؟"), "aunt_toy_0")),
            P("aunt_toy_ask", "ar", "شنو لازم يسوي أبو الحسن؟"),
            Choice(P("aunt_toy_good", "ar", "ينطيها ويلعبون سوا"), listOf(
                Page(P("aunt_toy_good_0", "ar", "أبو الحسن گال: أكيد! تعالي نلعب سوا."), "aunt_toy_good"),
                Page(P("aunt_toy_good_1", "ar", "صارت اللعبة أحلى، وضحكوا هواية."), "aunt_toy_good"))),
            Choice(P("aunt_toy_bad", "ar", "يگول: لا، هاي إلي بس!"), listOf(
                Page(P("aunt_toy_bad_0", "ar", "ليان زعلت وگعدت بروحها، وأبو الحسن ما فرح وهو يلعب وحده."), "aunt_toy_bad"))),
            P("aunt_toy_end", "ar", "عفية! تعلّمنا: المشاركة تخلّي اللعب أحلى")),
        ChoiceStory("cake", "صينية العمّة", "cake",
            listOf(Page(P("aunt_cake_0", "ar", "العمّة سوّت كيك طيب، وجابته بصينية كبيرة."), "aunt_cake_0"),
                Page(P("aunt_cake_1", "ar", "مريم وليان وأبو الحسن شافوا الكيك وفرحوا."), "aunt_cake_0")),
            P("aunt_cake_ask", "ar", "شلون ناخذ من الكيك؟"),
            Choice(P("aunt_cake_good", "ar", "ناخذ قطعة وحدة ونگول: شكراً عمّة"), listOf(
                Page(P("aunt_cake_good_0", "ar", "العمّة ابتسمت وگالت: بالعافية يا حلوين!"), "aunt_cake_good"),
                Page(P("aunt_cake_good_1", "ar", "وتونّسوا كلهم وهمّه ياكلون سوا."), "aunt_cake_good"))),
            Choice(P("aunt_cake_bad", "ar", "نركض وناخذ هواية بدون ما نسأل"), listOf(
                Page(P("aunt_cake_bad_0", "ar", "الصينية مالت، والكيك وگع على الگاع، وما ظل لأحد."), "aunt_cake_bad"))),
            P("aunt_cake_end", "ar", "عفية! تعلّمنا: نستأذن ونگول شكراً")),
        ChoiceStory("salam", "جدّو بالبيت", "grandpa",
            listOf(Page(P("aunt_salam_0", "ar", "وصلت مريم لبيت عمّتها، وكان جدّو گاعد بالهول."), "aunt_salam_0"),
                Page(P("aunt_salam_1", "ar", "أبو الحسن وليان ركضوا يستقبلون مريم."), "aunt_salam_0")),
            P("aunt_salam_ask", "ar", "شنو نسوي أول ما نشوف جدّو؟"),
            Choice(P("aunt_salam_good", "ar", "نسلّم على جدّو ونبوس إيده"), listOf(
                Page(P("aunt_salam_good_0", "ar", "جدّو فرح هواية وگال: الله يحفظكم يا حبايبي."), "aunt_salam_good"),
                Page(P("aunt_salam_good_1", "ar", "وبعدين راحوا يلعبون وهمّه فرحانين."), "aunt_salam_good"))),
            Choice(P("aunt_salam_bad", "ar", "نركض للّعب وما نسلّم"), listOf(
                Page(P("aunt_salam_bad_0", "ar", "جدّو ظل ينتظر، وزعل شوية لأن محّد سلّم عليه."), "aunt_salam_bad"))),
            P("aunt_salam_end", "ar", "عفية! تعلّمنا: نحترم الكبار ونسلّم عليهم")),
        ChoiceStory("tidy", "بعد اللعب", "box",
            listOf(Page(P("aunt_tidy_0", "ar", "لعبوا الجهال هواية، والألعاب صارت بكل مكان بغرفة ليان."), "aunt_tidy_0"),
                Page(P("aunt_tidy_1", "ar", "گالت العمّة: يلا حبايبي، صار وكت الأكل."), "aunt_tidy_0")),
            P("aunt_tidy_ask", "ar", "شنو نسوي بالألعاب؟"),
            Choice(P("aunt_tidy_good", "ar", "نرتّبها سوا بالصندوق"), listOf(
                Page(P("aunt_tidy_good_0", "ar", "رتّبوا الألعاب سوا بسرعة، والغرفة صارت حلوة."), "aunt_tidy_good"),
                Page(P("aunt_tidy_good_1", "ar", "العمّة گالت: عفية عليكم، انتو أبطال!"), "aunt_tidy_good"))),
            Choice(P("aunt_tidy_bad", "ar", "نتركها ونروح"), listOf(
                Page(P("aunt_tidy_bad_0", "ar", "ليان دعست على لعبة وكادت توگع، والغرفة ظلت مخربطة."), "aunt_tidy_bad"))),
            P("aunt_tidy_end", "ar", "عفية! تعلّمنا: نرتّب ألعابنا بعد اللعب")),
    )

    /** Treasure hunt around the real house. [who]: which cousin gives the clue. */
    data class Clue(val line: P, val pic: String, val who: String)
    val huntIntro = P("hunt_intro", "ar", "يلا نلعب صيد الكنز! دوّر بالبيت، ولمن تلگاه اضغط: لگيته!")
    val huntSafe = P("hunt_safe", "ar", "دوّر ويا واحد كبير، وابتعد عن المطبخ والأشياء الخطرة.")
    val huntFound = P("hunt_found", "ar", "عفية! لگيته!")
    val huntDone = P("hunt_done", "ar", "عاشت إيدك! لگيت الكنز كله!")
    val clues = listOf(
        Clue(P("hunt_0", "ar", "جيبلي شي لونه أحمر!"), "color_red", HASSAN),
        Clue(P("hunt_1", "ar", "جيبلي شي لونه أصفر!"), "color_yellow", LAYAN),
        Clue(P("hunt_2", "ar", "جيبلي شي لونه أزرق!"), "color_blue", HASSAN),
        Clue(P("hunt_3", "ar", "جيبلي شي لونه أخضر!"), "color_green", LAYAN),
        Clue(P("hunt_4", "ar", "دوّر على شي مدوّر مثل الطوبة!"), "ball", HASSAN),
        Clue(P("hunt_5", "ar", "دوّر على شي ناعم مثل الدبدوب!"), "teddy", LAYAN),
        Clue(P("hunt_6", "ar", "جيبلي شي نكتب بيه!"), "pencil", HASSAN),
        Clue(P("hunt_7", "ar", "جيبلي شي نشرب بيه!"), "cup", LAYAN),
        Clue(P("hunt_8", "ar", "دوّر على شي بيه أرقام!"), "clock", HASSAN),
        Clue(P("hunt_9", "ar", "جيبلي كتاب تحبّه!"), "books", LAYAN),
        Clue(P("hunt_10", "ar", "دوّر على شي نلبسه برجلينا!"), "socks", HASSAN),
        Clue(P("hunt_11", "ar", "جيبلي شي أصغر من إيدك!"), "hand", LAYAN),
        Clue(P("hunt_12", "ar", "دوّر على شي يبدأ بحرف الباء، مثل باب!"), "door", HASSAN),
        Clue(P("hunt_13", "ar", "جيبلي مخدّة ناعمة!"), "pillow", LAYAN),
        Clue(P("hunt_14", "ar", "دوّر على شي ريحته حلوة!"), "rose", HASSAN),
        Clue(P("hunt_15", "ar", "جيبلي لعبتك المفضّلة!"), "blocks", LAYAN),
    )

    /** Two children, one phone: both look for the same picture, the star comes when both found it. */
    val coopIntro = P("coop_intro", "ar", "العبوا سوا! كل واحد يدوّر بجهته، والنجمة تجي لمن الاثنين يلگون الصورة.")
    val coopWait = P("coop_wait", "ar", "صح! ننتظر صاحبك يلگاها.")
    val coopBoth = P("coop_both", "ar", "عاشت إيدكم! تعاونتوا!")
    val coopDone = P("coop_done", "ar", "خلصت اللعبة! انتو فريق بطل!")
    /** The three themes of the two-player game: (id, title, book id of the pictures). */
    val coopThemes = listOf(Triple("animals", "حيوانات", "animals"), Triple("fruits", "فواكه", "fruits"), Triple("home", "أشياء البيت", "home"))

    // ---------------- مشاعري ----------------
    /** [pic]: Maryam's own face for this feeling (drawable maryam_<pic>). */
    data class Feeling(val id: String, val name: String, val pic: String, val title: P, val whenLine: P, val tip: P)
    val feelings = listOf(
        Feeling("happy", "سعيدة", "happy", P("feel_happy", "ar", "مريم سعيدة"),
            P("feel_happy_when", "ar", "نشعر بالسعادة عندما نلعب مع من نحب."),
            P("feel_happy_tip", "ar", "نبتسم ونشارك فرحنا مع الآخرين.")),
        Feeling("sad", "حزينة", "sad", P("feel_sad", "ar", "مريم حزينة"),
            P("feel_sad_when", "ar", "نشعر بالحزن عندما تنكسر لعبتنا أو يبتعد عنا من نحب."),
            P("feel_sad_tip", "ar", "نخبر ماما أو بابا، ونطلب حضناً دافئاً.")),
        Feeling("angry", "غاضبة", "grumpy", P("feel_angry", "ar", "مريم غاضبة"),
            P("feel_angry_when", "ar", "نشعر بالغضب عندما يأخذ أحد أشياءنا بدون إذن."),
            P("feel_angry_tip", "ar", "نأخذ نفساً عميقاً، ونعدّ إلى خمسة، ثم نتكلم بهدوء.")),
        Feeling("surprised", "متفاجئة", "surprised", P("feel_surprised", "ar", "مريم متفاجئة"),
            P("feel_surprised_when", "ar", "نتفاجأ عندما يحدث شيء لم نتوقعه."),
            P("feel_surprised_tip", "ar", "نسأل ونكتشف ماذا حدث.")),
        Feeling("sleepy", "نعسانة", "sleepy", P("feel_sleepy", "ar", "مريم نعسانة"),
            P("feel_sleepy_when", "ar", "نشعر بالنعاس عندما نتعب في آخر اليوم."),
            P("feel_sleepy_tip", "ar", "ننظف أسناننا وننام مبكراً.")),
        Feeling("excited", "متحمّسة", "excited", P("feel_excited", "ar", "مريم متحمّسة"),
            P("feel_excited_when", "ar", "نتحمّس عندما ننتظر شيئاً جميلاً مثل العيد."),
            P("feel_excited_tip", "ar", "نصبر قليلاً، فالشيء الجميل قادم.")),
        Feeling("love", "تحبّ", "cuddle", P("feel_love", "ar", "مريم تحبّ عائلتها"),
            P("feel_love_when", "ar", "نشعر بالحب عندما تضمّنا ماما ويضحك معنا بابا."),
            P("feel_love_tip", "ar", "نقول لمن نحب: أحبك!")),
    )

    data class FeelQ(val line: P, val answer: String)
    val feelQuestions = listOf(
        FeelQ(P("feelq_0", "ar", "انكسرت لعبة مريم. كيف تشعر؟"), "sad"),
        FeelQ(P("feelq_1", "ar", "أعطى بابا مريم هدية جميلة. كيف تشعر؟"), "happy"),
        FeelQ(P("feelq_2", "ar", "أخذ أحدهم لعبة مريم بدون إذن. كيف تشعر؟"), "angry"),
        FeelQ(P("feelq_3", "ar", "ظهرت فراشة كبيرة فجأة أمام مريم. كيف تشعر؟"), "surprised"),
        FeelQ(P("feelq_4", "ar", "لعبت مريم طوال اليوم وجاء الليل. كيف تشعر؟"), "sleepy"),
        FeelQ(P("feelq_5", "ar", "غداً العيد، وستلبس مريم ثوباً جديداً. كيف تشعر؟"), "excited"),
        FeelQ(P("feelq_6", "ar", "ضمّت ماما مريم وقالت: أحبك. كيف تشعر؟"), "love"),
        FeelQ(P("feelq_7", "ar", "رسمت مريم رسمة جميلة وصفّق لها الجميع. كيف تشعر؟"), "happy"),
    )

    val breatheIntro = P("breathe_intro", "ar", "هيا نتنفّس مع مريم، ببطء وهدوء.")
    val breatheIn = P("breathe_in", "ar", "خذ نفساً عميقاً")
    val breatheOut = P("breathe_out", "ar", "أخرج الهواء ببطء")
    val breatheDone = P("breathe_done", "ar", "رائع! صرنا هادئين.")

    // ---------------- رمضان والعيد ----------------
    val ramadanNow = P("ramadan_now", "ar", "رمضان كريم! نحن الآن في شهر رمضان.")
    val ramadanSoon = P("ramadan_soon", "ar", "رمضان قريب! هيا نعدّ الأيام معاً.")
    val eidNow = P("eid_now", "ar", "عيد مبارك! اليوم عيد.")

    /** A question with picture or text answers; [answer] is the index of the right one. */
    data class Opt(val text: String, val pic: String? = null)
    data class PicQ(val line: P, val options: List<Opt>, val answer: Int, val say: P)
    val ramadanQuestions = listOf(
        PicQ(P("ramq_0", "ar", "بماذا نبدأ الإفطار في رمضان؟"), listOf(Opt("التمر", "dates"), Opt("البسكويت", "cookie"), Opt("الخبز", "bread")), 0,
            P("ramq_0_say", "ar", "نبدأ الإفطار بالتمر والماء.")),
        PicQ(P("ramq_1", "ar", "ماذا نقول عند الإفطار؟"), listOf(Opt("اللهم لك صمت وعلى رزقك أفطرت"), Opt("تصبحون على خير"), Opt("صباح الخير")), 0,
            P("ramq_1_say", "ar", "عند الإفطار نقول: اللهم لك صمت وعلى رزقك أفطرت.")),
        PicQ(P("ramq_2", "ar", "ماذا نقول لبعضنا في العيد؟"), listOf(Opt("مع السلامة"), Opt("عيدكم مبارك"), Opt("تصبحون على خير")), 1,
            P("ramq_2_say", "ar", "في العيد نقول: عيدكم مبارك.")),
        PicQ(P("ramq_3", "ar", "كيف نساعد الفقراء في رمضان؟"), listOf(Opt("نعطيهم طعاماً وصدقة", "charity"), Opt("لا نهتم بهم"), Opt("نعطيهم ألعاباً مكسورة")), 0,
            P("ramq_3_say", "ar", "في رمضان نعطي الفقراء طعاماً وصدقة.")),
        PicQ(P("ramq_4", "ar", "ماذا نأكل في العيد في العراق؟"), listOf(Opt("الشوربة"), Opt("البيتزا"), Opt("الكليجة", "kleicha")), 2,
            P("ramq_4_say", "ar", "في العيد نأكل الكليجة اللذيذة.")),
        PicQ(P("ramq_5", "ar", "ماذا نعلّق في البيت في رمضان؟"), listOf(Opt("الفانوس", "lantern"), Opt("الجوارب", "socks"), Opt("القبعة", "cap")), 0,
            P("ramq_5_say", "ar", "في رمضان نزيّن البيت بالفوانيس.")),
    )

    /** Children's songs (original lyrics, sung by an AI voice). File: assets/songs/<id>.mp3 */
    data class Song(val id: String, val title: String, val pic: String, val lyrics: List<String>)

    val songs = listOf(
        Song("ramadan", "أهلاً يا رمضان", "lantern", listOf(
            "أهلاً أهلاً يا رمضان، يا شهرَ الخيرِ والإحسان",
            "نصومُ ونفطرُ بالتمرِ، ونشكرُ ربّي الرحمن",
            "فانوسي يضوي في الليلِ، أحمرَ أصفرَ ألوان",
            "أهلاً أهلاً يا رمضان، يا شهرَ الخيرِ والإحسان")),
        Song("eid", "جاء العيد", "gift", listOf(
            "جاءَ العيدُ جاءَ العيد، فرحةُ كلِّ صغيرٍ سعيد",
            "نلبسُ ثوباً أجملَ ثوب، ونقولُ لأهلي: عيدٌ سعيد",
            "نأكلُ كليجة ونلعبُ معاً، ونزورُ الأهلَ من قريبٍ وبعيد",
            "جاءَ العيدُ جاءَ العيد، فرحةُ كلِّ صغيرٍ سعيد")),
        Song("kinder", "أنشودة الروضة", "kg_house", listOf(
            "رايح للروضة، رايح للروضة، ألعب وأتعلّم وأتونّس",
            "أهلي يرجعون، أهلي يرجعون، يخلص الدوام ويجوني",
            "عندي أصدقاء، وعندي ست نور، نرسم ونغنّي وندور",
            "أهلي يرجعون، أهلي يرجعون، يخلص الدوام ويجوني")),
    )

    /** Every line of these corners (VoiceLines and the tests use this list). */
    val lines: List<P> by lazy {
        buildList {
            add(retry); add(choose)
            stories.forEach { s ->
                s.intro.forEach { add(it.line) }; add(s.ask); add(s.good.label); add(s.bad.label)
                s.good.pages.forEach { add(it.line) }; s.bad.pages.forEach { add(it.line) }; add(s.lesson)
            }
            add(huntIntro); add(huntSafe); add(huntFound); add(huntDone); clues.forEach { add(it.line) }
            add(coopIntro); add(coopWait); add(coopBoth); add(coopDone)
            feelings.forEach { add(it.title); add(it.whenLine); add(it.tip) }
            feelQuestions.forEach { add(it.line) }
            add(breatheIntro); add(breatheIn); add(breatheOut); add(breatheDone)
            add(ramadanNow); add(ramadanSoon); add(eidNow)
            ramadanQuestions.forEach { add(it.line); add(it.say) }
        }
    }
}
