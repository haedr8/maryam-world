package com.maryamworld.app.data

/**
 * Healthy screen time: a daily limit that fits the child's age, short movement breaks,
 * and things to do together away from the screen. Pure Kotlin, covered by unit tests.
 */
object Wellbeing {
    /** The parent has not chosen a limit: use the one for the child's age. */
    const val AUTO = -1

    /** Minutes per day when the parent leaves it to the app. */
    fun autoLimit(age: AgeGroup): Int = when (age) {
        AgeGroup.A2_3 -> 20
        AgeGroup.A4_5 -> 30
        AgeGroup.A6_8 -> 45
        AgeGroup.A9_10 -> 60
    }

    /** The limit in minutes that really applies (0 = no limit). */
    fun effectiveLimit(setting: Int, age: AgeGroup?): Int =
        if (setting == AUTO) age?.let(::autoLimit) ?: 0 else setting.coerceAtLeast(0)

    /** Seconds of play before Maryam asks for a short movement break. */
    fun breakEverySeconds(age: AgeGroup?): Int = if (age == AgeGroup.A2_3) 10 * 60 else 15 * 60

    /** The child must stay away at least this long before "continue" shows. */
    const val BREAK_SECONDS = 30

    /** After this long in the background the child has had a real break. */
    const val AWAY_RESETS_SECONDS = 5 * 60

    data class Idea(val emoji: String, val text: String)

    /** Said by Maryam on the break screen (each line has its own recording). */
    const val BREAK_TITLE = "استراحة قصيرة!"
    val breakIdeas = listOf(
        Idea("🐱", "هيا نتمطّط مثل القطة!"),
        Idea("💧", "هيا نشرب ماءً!"),
        Idea("🪟", "هيا ننظر من النافذة إلى شيء بعيد"),
        Idea("🐸", "هيا نقفز خمس قفزات مثل الضفدع!"),
        Idea("😌", "هيا نغمض عيوننا ونعدّ إلى خمسة"),
        Idea("✋", "هيا نرسم دائرة كبيرة بأيدينا في الهواء"),
    )

    /** For the parent: short things to do together, away from the screen (text only). */
    val together = listOf(
        Idea("🔤", "ابحثا في البيت عن ثلاثة أشياء تبدأ بحرف الباء: باب، بطة، برتقالة…"),
        Idea("🔢", "عُدّا الملاعق أو الأحذية في البيت بصوت عالٍ، ثم رتّباها من الأصغر للأكبر."),
        Idea("🎨", "اسأله عن لون كل شيء على مائدة الطعام، وبالإنجليزية إن استطاع."),
        Idea("🐾", "قلّدا أصوات الحيوانات وحرّكا جسميكما مثلها: أسد، قطة، ضفدع، فيل."),
        Idea("📖", "اطلب منه أن يحكي لك القصة التي سمعها اليوم بكلماته."),
        Idea("🤝", "اختارا معاً خُلُقاً واحداً لليوم (مثل: شكراً، من فضلك) وامدحه كلما قاله."),
        Idea("🔺", "ابحثا عن أشكال في البيت: دائرة (صحن)، مربع (نافذة)، مثلث…"),
        Idea("🌱", "ازرعا حبة عدس في قطن مبلول، وراقبا كل يوم كيف تكبر."),
        Idea("🧺", "اجعله يساعدك في ترتيب الغسيل حسب الألوان، وقولا اسم كل لون."),
        Idea("🛒", "في السوق: اطلب منه أن يجد ثلاث فواكه ويعدّها معك."),
    )

    /** A few ideas for today (changes every day, same all day). */
    fun togetherToday(dayNumber: Long, n: Int = 3): List<Idea> =
        List(n) { i -> together[((dayNumber * 3 + i) % together.size).toInt()] }

    /** The idea for the break screen (moves on each break). */
    fun breakIdea(count: Int): Idea = breakIdeas[Math.floorMod(count, breakIdeas.size)]
}
