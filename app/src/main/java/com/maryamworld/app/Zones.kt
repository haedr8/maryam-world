package com.maryamworld.app

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

/** The areas of "عالم مريم". [ready] becomes true as each phase is finished and tested. */
data class Zone(
    val id: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val icon: Int,
    val tint: Color,
    /** Stars needed to open this area (the parent can open all areas). */
    val starsNeeded: Int = 0,
)

val ZONES = listOf(
    Zone("kinder", "روضة مريم", "نتحضّر لأول يوم، نلعب ونتعلّم", R.drawable.zone_kinder, Color(0xFFDDF1FF)),
    Zone("animals", "حديقة الحيوانات", "أسماء وأصوات", R.drawable.zone_animals, Color(0xFFFFE3B8)),
    Zone("letters", "مدينة الحروف", "عربي وإنجليزي", R.drawable.zone_letters, Color(0xFFD8ECFF)),
    Zone("numbers", "مدينة الأرقام", "عد وجمع وطرح", R.drawable.zone_numbers, Color(0xFFDDF5EC)),
    Zone("aunt", "بيت العمّة", "ويا أبو الحسن وليان", R.drawable.zone_aunt, Color(0xFFFFE6F0)),
    Zone("home", "بيت العائلة", "أشياء حولنا", R.drawable.zone_home, Color(0xFFFFE0DB), 3),
    Zone("plants", "حديقة النباتات", "فواكه وألوان", R.drawable.zone_plants, Color(0xFFE7F6D5), 6),
    Zone("words", "مدينة الكلمات", "اسمع واختر", R.drawable.zone_words, Color(0xFFEEE6FF), 10),
    Zone("manners", "بيت الأخلاق", "آداب وعادات", R.drawable.zone_manners, Color(0xFFFFF0C9)),
    Zone("feelings", "مشاعري", "وجوه مريم وهدوء", R.drawable.zone_feelings, Color(0xFFFFF1DC)),
    Zone("games", "عالم الألعاب", "ذاكرة وتحديات", R.drawable.zone_games, Color(0xFFE0F2FF), 14),
    Zone("helpmama", "بيت ماما وبابا", "ساعد عائلتك", R.drawable.zone_helpmama, Color(0xFFFFE6EF)),
    Zone("ramadan", "رمضان والعيد", "فوانيس وقصص وفرح", R.drawable.zone_ramadan, Color(0xFFE6E1FF)),
    Zone("stories", "مكتبة الحكايات", "قصص وقبل النوم", R.drawable.zone_stories, Color(0xFFE9E3FF)),
)

/**
 * The home screen's shelves, so a child (and the parent) finds things by what they are for.
 * The kindergarten has its own wide card above them.
 */
data class ZoneGroup(val title: String, val zones: List<String>)
val ZONE_GROUPS = listOf(
    ZoneGroup("📚 نتعلّم", listOf("letters", "numbers", "words", "animals", "plants", "home")),
    ZoneGroup("💗 حياتي وعائلتي", listOf("manners", "feelings", "helpmama", "aunt")),
    ZoneGroup("🎈 نلعب ونتسلّى", listOf("games", "stories", "ramadan")),
)
