package com.maryamworld.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.maryamworld.app.R

/** Colours taken from Maryam (blue bow, star yellow), in the calm and soft style: pastel, thin outlines, no heavy shadows. */
object C {
    val Blue = Color(0xFF3F7FE0)      // Maryam's bow – main colour
    val Denim = Color(0xFF4C78C9)
    val Sky = Color(0xFF5AA9E6)
    val Coral = Color(0xFFFF7A6B)
    val Sun = Color(0xFFFFC94A)       // stars & joy
    val Mint = Color(0xFF3CC6A8)      // correct answers
    val Plum = Color(0xFF8E7CDB)      // stories & bedtime
    val Peach = Color(0xFFFFB074)     // gentle "try again" (never red)
    val Cream = Color(0xFFF6F4FB)     // calm lavender-white background
    val Ink = Color(0xFF4A4867)
    val Soft = Color(0xFF9896B0)
    val Line = Color(0xFFE7E3F3)      // thin soft outline instead of heavy shadows
    val Head = Color(0xFF6B5BC4)      // titles
    val White = Color.White
}

val Baloo = FontFamily(Font(R.font.baloo_bhaijaan2, FontWeight.Normal))
/** Bold rounded display font for titles (Lalezar, SIL OFL – see FONT_LICENSE_OFL.txt). It has one weight, so it is never asked for Bold. */
val Display = FontFamily(Font(R.font.lalezar, FontWeight.Normal))

// TextDirection.Content: Arabic sentences flow right-to-left, English ones left-to-right (correct "?" and "!").
private val base = TextStyle(fontFamily = Baloo, color = C.Ink, textDirection = TextDirection.Content)
private val type = Typography(
    displayLarge = base.copy(fontFamily = Display, fontSize = 44.sp, fontWeight = FontWeight.Normal, lineHeight = 58.sp),
    headlineMedium = base.copy(fontFamily = Display, fontSize = 28.sp, fontWeight = FontWeight.Normal, lineHeight = 40.sp),
    titleLarge = base.copy(fontFamily = Display, fontSize = 22.sp, fontWeight = FontWeight.Normal, lineHeight = 32.sp),
    titleMedium = base.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
    bodyLarge = base.copy(fontSize = 18.sp, lineHeight = 27.sp),
    bodyMedium = base.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodySmall = base.copy(fontSize = 14.sp, lineHeight = 20.sp, color = C.Soft),
    labelLarge = base.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
)

@Composable
fun MaryamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = C.Blue, onPrimary = C.White, secondary = C.Coral, tertiary = C.Mint,
            background = C.Cream, surface = C.White, onBackground = C.Ink, onSurface = C.Ink,
        ),
        typography = type,
    ) {
        // The whole app is Arabic and right-to-left, whatever the phone language is.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, content = content)
    }
}
