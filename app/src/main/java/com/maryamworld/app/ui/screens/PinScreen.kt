package com.maryamworld.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay

/** Parent gate. A child cannot get past it without the 4-digit PIN. */
@Composable
fun PinScreen(lockedUntil: Long, onTry: (String) -> Boolean) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(lockedUntil) { while (System.currentTimeMillis() < lockedUntil) { now = System.currentTimeMillis(); delay(500) }; now = System.currentTimeMillis() }
    val locked = now < lockedUntil

    fun press(k: String) {
        if (locked) return
        error = null
        if (k == "del") { pin = pin.dropLast(1); return }
        if (pin.length < 4) pin += k
        if (pin.length == 4) {
            if (!onTry(pin)) { error = "الرمز غير صحيح"; pin = "" }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag("pin_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("🔒", fontSize = 48.sp)
        Text("أدخل رمز ولي الأمر", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(4) { i -> Box(Modifier.size(22.dp).clip(CircleShape).background(if (i < pin.length) C.Ink else Color(0xFFDDD6C8))) }
        }
        when {
            locked -> Text("محاولات كثيرة. انتظر ${(lockedUntil - now) / 1000 + 1} ثانية", color = C.Coral, modifier = Modifier.testTag("pin_locked"))
            error != null -> Text(error!!, color = C.Coral, modifier = Modifier.testTag("pin_error"))
        }
        // Digits always left-to-right like a phone keypad.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "del")).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { k ->
                            if (k.isEmpty()) Box(Modifier.size(width = 80.dp, height = 70.dp))
                            else Box(
                                Modifier.size(width = 80.dp, height = 70.dp).shadow(3.dp, RoundedCornerShape(22.dp))
                                    .clip(RoundedCornerShape(22.dp)).background(C.White)
                                    .clickable(enabled = !locked) { press(k) }.testTag("pad_$k"),
                                contentAlignment = Alignment.Center,
                            ) { Text(if (k == "del") "⌫" else k, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
        Text("هذا القسم للكبار فقط", style = MaterialTheme.typography.bodySmall)
    }
}
