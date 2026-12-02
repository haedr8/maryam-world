package com.maryamworld.app

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

/** The ten areas of "عالم مريم". [ready] becomes true as each phase is finished and tested. */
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
    Zone("animals", "حديقة الحيوانات", "أسماء وأصوات", R.drawable.zone_animals, Color(0xFFFFE3B8)),
    Zone("letters", "مدينة الحروف", "عربي وإنجليزي", R.drawable.zone_letters, Color(0xFFD8ECFF)),
    Zone("numbers", "مدينة الأرقام", "عد وجمع وطرح", R.drawable.zone_numbers, Color(0xFFDDF5EC)),
    Zone("home", "بيت العائلة", "أشياء حولنا", R.drawable.zone_home, Color(0xFFFFE0DB), 3),
    Zone("plants", "حديقة النباتات", "فواكه وألوان", R.drawable.zone_plants, Color(0xFFE7F6D5), 6),
    Zone("words", "مدينة الكلمات", "اسمع واختر", R.drawable.zone_words, Color(0xFFEEE6FF), 10),
    Zone("manners", "بيت الأخلاق", "آداب وعادات", R.drawable.zone_manners, Color(0xFFFFF0C9)),
    Zone("games", "عالم الألعاب", "ذاكرة وتحديات", R.drawable.zone_games, Color(0xFFE0F2FF), 14),
    Zone("helpmama", "بيت ماما وبابا", "ساعد عائلتك", R.drawable.zone_helpmama, Color(0xFFFFE6EF)),
    Zone("stories", "مكتبة الحكايات", "قصص وقبل النوم", R.drawable.zone_stories, Color(0xFFE9E3FF)),
)
