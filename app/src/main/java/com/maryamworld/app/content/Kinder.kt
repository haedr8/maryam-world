package com.maryamworld.app.content

import com.maryamworld.app.content.VoiceLines.P

/**
 * «روضة مريم» (version 1.2): gets a child ready for the first days of kindergarten, in Iraqi dialect.
 *  before: the bag, the morning routine, how many days are left.
 *  the day: the goodbye at the door, the morning circle, the corners, washing and eating, asking for help.
 *  the yard: a slide, soap bubbles, "dance and freeze".
 *  home time: the family comes back.
 * The one idea that repeats everywhere: the family leaves, and after kindergarten they come back.
 * Every spoken line is a [P]: tools/audio_manifest.py reads them from this file.
 */
object Kinder {
    const val NOUR = "sitt_nour"

    // ---------------- who brings the child (the parent chooses; not every child has both parents) ----------------
    data class Escort(val id: String, val label: String, val bye: P, val leave: P, val came: P)
    val escorts = listOf(
        Escort("both", "ماما وبابا", P("kg_bye_both", "ar", "باي ماما! باي بابا! نشوفكم بعد الدوام."),
            P("kg_leave_both", "ar", "ماما وبابا يروحون لشغلهم، ومن يخلص الدوام يرجعون."),
            P("kg_came_both", "ar", "شوفوا منو إجا! ماما وبابا رجعوا!")),
        Escort("mama", "ماما", P("kg_bye_mama", "ar", "باي ماما! أشوفچ بعد الدوام."),
            P("kg_leave_mama", "ar", "ماما تروح، ومن يخلص الدوام ترجع."),
            P("kg_came_mama", "ar", "شوفوا منو إجت! ماما رجعت!")),
        Escort("baba", "بابا", P("kg_bye_baba", "ar", "باي بابا! أشوفك بعد الدوام."),
            P("kg_leave_baba", "ar", "بابا يروح، ومن يخلص الدوام يرجع."),
            P("kg_came_baba", "ar", "شوفوا منو إجا! بابا رجع!")),
        Escort("bibi", "بيبي", P("kg_bye_bibi", "ar", "باي بيبي! أشوفچ بعد الدوام."),
            P("kg_leave_bibi", "ar", "بيبي تروح، ومن يخلص الدوام ترجع."),
            P("kg_came_bibi", "ar", "شوفوا منو إجت! بيبي رجعت!")),
        Escort("jiddo", "جدّو", P("kg_bye_jiddo", "ar", "باي جدّو! أشوفك بعد الدوام."),
            P("kg_leave_jiddo", "ar", "جدّو يروح، ومن يخلص الدوام يرجع."),
            P("kg_came_jiddo", "ar", "شوفوا منو إجا! جدّو رجع!")),
    )
    fun escort(id: String) = escorts.firstOrNull { it.id == id } ?: escorts.first()

    // ---------------- باب الروضة ----------------
    val doorStart = P("kg_door_0", "ar", "اليوم مريم رايحة للروضة! فرحانة، وخايفة شوية. وهذا شي عادي.")
    val doorGate = P("kg_door_1", "ar", "هاي باب الروضة! وهاي ست نور، تنتظرنا وتضحك.")
    val doorRitual = P("kg_door_2", "ar", "يلا نودّع أهلنا: حضنة، وبوسة، وباي باي!")
    /** The goodbye, always the same three steps: short, warm, and then they go. */
    data class Bye(val emoji: String, val label: P)
    val ritual = listOf(
        Bye("🤗", P("kg_hug", "ar", "حضنة چبيرة")), Bye("😘", P("kg_kiss", "ar", "بوسة")), Bye("👋", P("kg_wave", "ar", "باي باي")),
    )
    val missAsk = P("kg_miss_ask", "ar", "مريم اشتاقت لأهلها. شنو تسوي؟")
    data class Way(val label: P, val pic: String, val ok: Boolean, val say: P)
    val missWays = listOf(
        Way(P("kg_miss_tell", "ar", "تحچي لست نور"), NOUR, true, P("kg_miss_tell_say", "ar", "ست نور حضنتها وگالت: أهلچ يرجعون، تعالي نلعب.")),
        Way(P("kg_miss_breathe", "ar", "تاخذ نفس وتلعب"), "breeze", true, P("kg_miss_breathe_say", "ar", "أخذت نفس عميق، وراحت تلعب ويا ليان.")),
        Way(P("kg_miss_out", "ar", "تطلع من الباب وحدها"), "door", false, P("kg_miss_out_say", "ar", "لا، ما نطلع من الروضة وحدنا. خلّي نختار شي ثاني.")),
    )
    val doorPlay = P("kg_door_3", "ar", "مريم لعبت وغنّت ويا صديقاتها، والوكت راح بسرعة.")
    val doorEnd = P("kg_door_end", "ar", "عفية! تعلّمنا: نودّع، ونلعب، وأهلنا يرجعون.")

    // ---------------- وقت الرجعة ----------------
    val homeAsk = P("kg_home_ask", "ar", "شنو سويت اليوم بالروضة؟ اختار واحچي لأهلك!")
    data class Did(val label: P, val pic: String)
    val did = listOf(
        Did(P("kg_did_draw", "ar", "رسمت رسمة حلوة"), "crayon"), Did(P("kg_did_friend", "ar", "لعبت ويا صديق"), "highfive"),
        Did(P("kg_did_slide", "ar", "صعدت عالزحليقة"), "kg_slide"), Did(P("kg_did_book", "ar", "سمعت قصة"), "books"),
        Did(P("kg_did_eat", "ar", "أكلت لفّتي كلها"), "kg_lunch"), Did(P("kg_did_blocks", "ar", "بنيت برج عالي"), "blocks"),
    )
    val homeEnd = P("kg_home_end", "ar", "يوم حلو! وباچر نرجع نلعب بالروضة.")

    // ---------------- نرتّب الخطوات ----------------
    data class Step(val pic: String, val line: P)
    data class Sequence(val id: String, val title: String, val intro: P, val steps: List<Step>, val end: P)
    val stepRetry = P("kg_step_retry", "ar", "بعدها مو وكتها. شنو نسوي گبلها؟")
    val sequences = listOf(
        Sequence("morning", "صباح الروضة", P("kg_morning", "ar", "صباح الخير! يلا نتحضّر للروضة. شنو أول شي؟"), listOf(
            Step("sunrise", P("kg_morning_0", "ar", "نگعد من النوم")),
            Step("toothbrush", P("kg_morning_1", "ar", "نغسل وجهنا وأسناننا")),
            Step("egg", P("kg_morning_2", "ar", "نتريّگ")),
            Step("tshirt", P("kg_morning_3", "ar", "نلبس ملابس الروضة")),
            Step("kg_bag", P("kg_morning_4", "ar", "ناخذ الجنطة ونطلع"))),
            P("kg_morning_end", "ar", "عفية! صرنا جاهزين للروضة.")),
        Sequence("meal", "وقت الأكل", P("kg_meal", "ar", "صار وكت الأكل بالروضة! شنو أول شي؟"), listOf(
            Step("soap", P("kg_meal_0", "ar", "نغسل إيدينا بالصابون")),
            Step("towel", P("kg_meal_1", "ar", "ننشّف إيدينا")),
            Step("table", P("kg_meal_2", "ar", "نگعد ونگول: بسم الله")),
            Step("kg_lunch", P("kg_meal_3", "ar", "ناكل لفّتنا")),
            Step("tissue", P("kg_meal_4", "ar", "نگول: الحمد لله، وننظّف مكاننا"))),
            P("kg_meal_end", "ar", "بالعافية! إيدينا نظيفة وبطننا شبعانة.")),
    )

    // ---------------- جنطة الروضة ----------------
    val bagIntro = P("kg_bag_intro", "ar", "يلا نجهّز جنطة الروضة! شنو ناخذ ويانا؟")
    val bagNo = P("kg_bag_no", "ar", "لا، هذا يبقى بالبيت!")
    val bagEnd = P("kg_bag_end", "ar", "عفية! الجنطة صارت جاهزة.")
    /** Picture and what is said when it goes into the bag. */
    val bagYes = listOf(
        Step("kg_lunch", P("kg_bag_0", "ar", "علبة الأكل")), Step("water", P("kg_bag_1", "ar", "بطل الماي")),
        Step("notebook", P("kg_bag_2", "ar", "دفتر الرسم")), Step("crayon", P("kg_bag_3", "ar", "الألوان")),
        Step("tissue", P("kg_bag_4", "ar", "الكلينكس")),
    )
    val bagStay = listOf("tv", "pillow", "pot", "lamp", "fridge", "washer")

    // ---------------- الحلقة الصباحية ----------------
    val circleHello = P("kg_circle", "ar", "صباح الخير يا حلوين! آني ست نور. يلا نگعد بالحلقة.")
    /** In the order of java.util.Calendar: Sunday first. */
    val days = listOf(
        P("kg_day_0", "ar", "اليوم الأحد"), P("kg_day_1", "ar", "اليوم الإثنين"), P("kg_day_2", "ar", "اليوم الثلاثاء"),
        P("kg_day_3", "ar", "اليوم الأربعاء"), P("kg_day_4", "ar", "اليوم الخميس"), P("kg_day_5", "ar", "اليوم الجمعة"), P("kg_day_6", "ar", "اليوم السبت"),
    )
    val weatherAsk = P("kg_weather", "ar", "شلون الجو برّه؟ باوع من الشباك واختار.")
    val weather = listOf(
        Did(P("kg_weather_sun", "ar", "الجو مشمس!"), "sun"), Did(P("kg_weather_cloud", "ar", "الجو مغيّم!"), "cloud"), Did(P("kg_weather_rain", "ar", "الدنيا تمطر!"), "umbrella"),
    )
    val moodAsk = P("kg_mood", "ar", "شلونك اليوم؟ اختار وجه مريم اللي يشبهك.")
    /** Maryam's face (drawable maryam_<pic>) and the teacher's answer. Every feeling is fine. */
    val moods = listOf(
        Did(P("kg_mood_happy", "ar", "يا سلام! خلّي نفرح كلنا سوا."), "happy"),
        Did(P("kg_mood_sad", "ar", "الزعل عادي. تعالوا احچولي، وآني وياكم."), "sad"),
        Did(P("kg_mood_sleepy", "ar", "النعاس عادي. اليوم ننام من وكت."), "sleepy"),
    )
    val circleEnd = P("kg_circle_end", "ar", "عاشت إيدكم! خلصت الحلقة، ويلا نلعب.")

    // ---------------- أدبّر نفسي ----------------
    data class Situation(val line: P, val good: P, val goodPic: String, val bad: P, val badPic: String, val say: P)
    val situations = listOf(
        Situation(P("kg_self_0", "ar", "مريم تريد الحمّام. شنو تسوي؟"),
            P("kg_self_0_good", "ar", "تگول: ست، أريد الحمّام"), "kg_toilet", P("kg_self_0_bad", "ar", "تسكت وما تگول"), "chair",
            P("kg_self_0_say", "ar", "نرفع إيدنا ونگول: ست، أريد الحمّام. ما بيها خجل.")),
        Situation(P("kg_self_1", "ar", "مريم وگعت بالساحة وتأذّت ركبتها. شنو تسوي؟"),
            P("kg_self_1_good", "ar", "تروح لست نور"), "kg_bandage", P("kg_self_1_bad", "ar", "تختل وما تحچي"), "curtain",
            P("kg_self_1_say", "ar", "إذا تأذّينا، نگول للست بسرعة، وهي تساعدنا.")),
        Situation(P("kg_self_2", "ar", "طفل أخذ لعبة مريم. شنو تسوي؟"),
            P("kg_self_2_good", "ar", "تگوله: من فضلك، رجّعها"), "heart", P("kg_self_2_bad", "ar", "تدفعه"), "hand",
            P("kg_self_2_say", "ar", "نحچي بهدوء، وإذا ما سمع، نگول للست.")),
        Situation(P("kg_self_3", "ar", "ليان گاعدة وحدها. شنو نسوي؟"),
            P("kg_self_3_good", "ar", "نگوللها: تعالي نلعب سوا"), "highfive", P("kg_self_3_bad", "ar", "نتركها وحدها"), "chair",
            P("kg_self_3_say", "ar", "كلمة حلوة تسوي صديق جديد.")),
        Situation(P("kg_self_4", "ar", "الكل يريد يصعد عالزحليقة. شنو نسوي؟"),
            P("kg_self_4_good", "ar", "نوگف بالسرة وننتظر دورنا"), "kg_slide", P("kg_self_4_bad", "ar", "ندفع ونصعد گبلهم"), "hand",
            P("kg_self_4_say", "ar", "كل واحد إله دور، والكل يلعب.")),
        Situation(P("kg_self_5", "ar", "واحد ما نعرفه يگول: تعال أوصّلك للبيت. شنو نسوي؟"),
            P("kg_self_5_good", "ar", "نگول: لا! ونركض لست نور"), NOUR, P("kg_self_5_bad", "ar", "نروح وياه"), "car",
            P("kg_self_5_say", "ar", "نروح بس ويا أهلنا، أو ويا اللي أهلنا گالوا للست عليه.")),
    )
    val selfRetry = P("kg_self_retry", "ar", "هاي مو زينة. فكّر، شنو الأحسن؟")
    val selfEnd = P("kg_self_end", "ar", "عفية! هسه نعرف ندبّر نفسنا بالروضة.")

    // ---------------- أركان الصف ----------------
    val cornersIntro = P("kg_corners", "ar", "هاي أركان الصف. وين تحب تلعب؟")

    // ---------------- الساحة ----------------
    val slideIntro = P("kg_slide_intro", "ar", "يلا نصعد الزحليقة! اضغط على الدرج ونعدّ سوا.")
    val slideDown = P("kg_slide_down", "ar", "وييي! نزلنا!")
    val bubblesIntro = P("kg_bubbles", "ar", "طگ الفقاعات بإصبعك!")
    val freezeIntro = P("kg_freeze", "ar", "نرگص ويا الأغنية، ومن توگف نصير تمثال!")
    val freezeStop = P("kg_freeze_stop", "ar", "وگف! صير تمثال!")
    val yardEnd = P("kg_yard_end", "ar", "تونّسنا هواية بالساحة!")

    // ---------------- كم يوم بقى ----------------
    val countSoon = P("kg_count_soon", "ar", "الروضة قريبة! خلّي نعدّ الأيام سوا.")
    val countToday = P("kg_count_today", "ar", "اليوم أول يوم بالروضة! يلا يا أبطال.")
    val countStarted = P("kg_count_started", "ar", "صرنا بالروضة! عفية علينا.")
    val countAsk = P("kg_count_ask", "ar", "خلّي واحد من الأهل يختار أول يوم بالروضة.")

    /** The parts of the kindergarten day in order: after one part the child can go straight to the next. */
    val dayOrder = listOf("morning", "bag", "door", "circle", "corners", "meal", "self", "slide", "bubbles", "freeze", "home")
    val titles = mapOf(
        "morning" to "صباح الروضة", "bag" to "جنطة الروضة", "count" to "كم يوم باقي؟", "door" to "باب الروضة", "circle" to "الحلقة الصباحية",
        "corners" to "أركان الصف", "meal" to "وقت الأكل", "self" to "أدبّر نفسي", "slide" to "الزحليقة", "bubbles" to "الفقاعات",
        "freeze" to "ارگص وأوگف", "home" to "وقت الرجعة",
    )

    /** For the parents' page: short advice for the first days. */
    val parentTips = listOf(
        "🚪" to "ودّعوه بنفس الطريقة كل يوم: حضنة، بوسة، باي باي. وبعدها اطلعوا فوراً.",
        "👀" to "لا تطلعون بالسكتة حتى لو جان يلعب. گولوله إنكم رايحين وإنكم ترجعون.",
        "⏰" to "گولوله موعد يفهمه: «أرجعلك بعد الأكل»، والتزموا بيه.",
        "🎒" to "تدرّبوا گبل أول يوم: شوفوا الروضة سوا، ولعبوا لعبة الوداع بالبيت.",
        "🌙" to "ثبّتوا وقت النوم والگعدة گبل الروضة بأسبوع أو أسبوعين.",
        "💬" to "بعد الدوام اسألوه أسئلة صغيرة: ويا منو لعبت؟ شنو أحلى شي صار؟",
        "🤝" to "گولوا للست منو مسموح ياخذ الطفل، وعلّموه ما يروح إلا وياهم.",
        "💗" to "البچي بأول الأيام طبيعي. إذا طوّل أسابيع أو صار قوي، احچوا ويا الست أو طبيب الأطفال.",
    )

    val lines: List<P> by lazy {
        buildList {
            escorts.forEach { add(it.bye); add(it.leave); add(it.came) }
            add(doorStart); add(doorGate); add(doorRitual); ritual.forEach { add(it.label) }
            add(missAsk); missWays.forEach { add(it.label); add(it.say) }; add(doorPlay); add(doorEnd)
            add(homeAsk); did.forEach { add(it.label) }; add(homeEnd)
            add(stepRetry); sequences.forEach { s -> add(s.intro); s.steps.forEach { add(it.line) }; add(s.end) }
            add(bagIntro); add(bagNo); add(bagEnd); bagYes.forEach { add(it.line) }
            add(circleHello); addAll(days); add(weatherAsk); weather.forEach { add(it.label) }; add(moodAsk); moods.forEach { add(it.label) }; add(circleEnd)
            situations.forEach { add(it.line); add(it.good); add(it.bad); add(it.say) }; add(selfRetry); add(selfEnd)
            add(cornersIntro); add(slideIntro); add(slideDown); add(bubblesIntro); add(freezeIntro); add(freezeStop); add(yardEnd)
            add(countSoon); add(countToday); add(countStarted); add(countAsk)
        }
    }
}
