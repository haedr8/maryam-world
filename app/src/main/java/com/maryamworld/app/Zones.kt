package com.maryamworld.app

import androidx.compose.ui.graphics.Color

/** The ten areas of "عالم مريم". [ready] becomes true as each phase is finished and tested. */
data class Zone(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    val tint: Color,
    val ready: Boolean = false,
)

val ZONES = listOf(
    Zone("animals", "حديقة الحيوانات", "أسماء وأصوات", "🦁", Color(0xFFFFE3B8)),
    Zone("letters", "مدينة الحروف", "عربي وإنجليزي", "🔤", Color(0xFFD8ECFF)),
    Zone("numbers", "مدينة الأرقام", "عد وجمع وطرح", "🔢", Color(0xFFDDF5EC)),
    Zone("home", "بيت العائلة", "أشياء حولنا", "🏠", Color(0xFFFFE0DB)),
    Zone("plants", "حديقة النباتات", "فواكه وألوان", "🌻", Color(0xFFE7F6D5)),
    Zone("words", "مدينة الكلمات", "اسمع واختر", "💬", Color(0xFFEEE6FF)),
    Zone("manners", "بيت الأخلاق", "آداب وعادات", "🕌", Color(0xFFFFF0C9)),
    Zone("games", "عالم الألعاب", "ذاكرة وتحديات", "🎮", Color(0xFFE0F2FF)),
    Zone("helpmama", "بيت ماما وبابا", "ساعد عائلتك", "🧺", Color(0xFFFFE6EF)),
    Zone("stories", "مكتبة الحكايات", "قصص وقبل النوم", "📚", Color(0xFFE9E3FF)),
)
