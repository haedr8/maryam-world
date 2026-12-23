package com.maryamworld.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.content.Intent
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.Child
import com.maryamworld.app.data.Gender
import com.maryamworld.app.data.Wellbeing
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.Card
import com.maryamworld.app.ui.components.Chip
import com.maryamworld.app.ui.theme.C

/** Parent area (behind the PIN): children, time limit, sound, PIN, reset. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentScreen(vm: AppViewModel, children: List<Child>, current: Child?) {
    var msg by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(14.dp).testTag("parent_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val w = Modifier.fillMaxWidth().widthIn(max = 640.dp)
        if (msg != null) Text(msg!!, color = C.Mint, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("parent_msg"))

        Card(w) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("👪 الأطفال", style = MaterialTheme.typography.titleLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    children.forEach { c -> Chip("${c.name} ★${c.stars}", c.id == current?.id, "pchild_${c.id}") { vm.selectChild(c.id); msg = null } }
                    Chip("＋ طفل جديد", false, "add_child") {
                        vm.addChild("طفل ${children.size + 1}", Gender.BOY, AgeGroup.A4_5) { msg = "أُضيف طفل جديد. غيّر اسمه ثم احفظ." }
                    }
                }
            }
        }

        if (current != null && !vm.adding && children.any { it.id == current.id }) ChildEditor(current, children.size, vm, w) { msg = it }

        if (current != null) KinderCard(vm, current, w)

        Card(w) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⏰ وقت اللعب اليومي", style = MaterialTheme.typography.titleLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val auto = current?.let { Wellbeing.autoLimit(it.age) }
                    Chip(if (auto != null) "حسب العمر ($auto د)" else "حسب العمر", vm.limitMinutes == Wellbeing.AUTO, "limit_auto") { vm.setLimit(Wellbeing.AUTO) }
                    listOf(0, 10, 20, 30, 45, 60).forEach { m ->
                        Chip(if (m == 0) "بدون حد" else "$m دقيقة", vm.limitMinutes == m, "limit_$m") { vm.setLimit(m) }
                    }
                }
                val used = vm.settings.usedSecondsToday(vm.currentChildId) / 60
                Text("استُخدم اليوم: $used دقيقة" + (if (vm.effectiveLimit > 0) " من ${vm.effectiveLimit}" else ""), style = MaterialTheme.typography.bodySmall)
                Text("ينصح أطباء الأطفال بوقت شاشة قصير للصغار، مع اللعب والحركة بعيداً عن الشاشة.", style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🤸 استراحة حركة قصيرة كل ربع ساعة", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = vm.breaksOn, onCheckedChange = { vm.changeBreaks(it) }, modifier = Modifier.testTag("breaks_switch").semantics { contentDescription = "استراحة حركة" })
                }
                BigButton("إعطاء وقت إضافي لليوم", color = C.Sun, textColor = C.Ink, tag = "more_time") {
                    vm.giveMoreTimeToday(); msg = "بدأ وقت اليوم من جديد"
                }
            }
        }

        Card(w) { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔊 الأصوات", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Switch(checked = vm.soundOn, onCheckedChange = { vm.setSound(it) }, modifier = Modifier.testTag("sound_switch").semantics { contentDescription = "الصوت" })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎵 موسيقى هادئة", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Switch(checked = vm.musicOn, onCheckedChange = { vm.setMusic(it) }, modifier = Modifier.testTag("music_switch").semantics { contentDescription = "الموسيقى" })
            }
        } }

        Card(w) {
            var p1 by remember { mutableStateOf("") }
            var p2 by remember { mutableStateOf("") }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🔑 تغيير الرمز", style = MaterialTheme.typography.titleLarge)
                listOf(p1 to "الرمز الجديد", p2 to "أعد الرمز").forEachIndexed { i, (v, l) ->
                    OutlinedTextField(
                    shape = com.maryamworld.app.ui.components.FieldShape, colors = com.maryamworld.app.ui.components.fieldColors(),
                        value = v, onValueChange = { s -> val d = s.filter(Char::isDigit).take(4); if (i == 0) p1 = d else p2 = d },
                        label = { Text(l) }, singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth().testTag("newpin_$i"),
                    )
                }
                BigButton("حفظ الرمز", color = C.Plum, tag = "save_pin") {
                    msg = when {
                        p1.length != 4 -> "الرمز يجب أن يكون 4 أرقام"
                        p1 != p2 -> "الرمزان غير متطابقين"
                        else -> { vm.changePin(p1); p1 = ""; p2 = ""; "تم تغيير الرمز" }
                    }
                }
            }
        }

        Card(w) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🗺️ المناطق والقصص", style = MaterialTheme.typography.titleLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("فتح كل المناطق والمستويات بدون نجوم", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = vm.unlockAll, onCheckedChange = { vm.changeUnlockAll(it) }, modifier = Modifier.testTag("unlock_all").semantics { contentDescription = "فتح كل المناطق" })
                }
                Text("إيقاف قصص قبل النوم تلقائياً بعد:", style = MaterialTheme.typography.bodyLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 5, 10, 15, 20, 30).forEach { m ->
                        Chip(if (m == 0) "بدون إيقاف" else "$m دقيقة", vm.storyMinutes == m, "story_min_$m") { vm.changeStoryMinutes(m) }
                    }
                }
            }
        }

        Card(w) {
            val ctx = LocalContext.current
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🗣️ النطق في هذا الجهاز", style = MaterialTheme.typography.titleLarge)
                Text("العربية: " + if (vm.speaker.arabicAvailable) "متوفرة ✔" else "غير مثبتة على الجهاز", style = MaterialTheme.typography.bodyLarge)
                Text("English: " + if (vm.speaker.englishAvailable) "available ✔" else "غير مثبتة", style = MaterialTheme.typography.bodyLarge)
                Text("التطبيق يستخدم محرك النطق في الهاتف. لأفضل صوت عربي: ثبّت \"Speech Services by Google\" وحمّل اللغة العربية من الإعدادات.", style = MaterialTheme.typography.bodySmall)
                BigButton("فتح إعدادات النطق", color = C.Sky, tag = "tts_settings") {
                    runCatching { ctx.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
            }
        }

        Card(w) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("together")) {
                Text("🏡 أنشطة مع طفلك اليوم (بدون شاشة)", style = MaterialTheme.typography.titleLarge)
                Wellbeing.togetherToday(System.currentTimeMillis() / 86_400_000L).forEach { i ->
                    Text("${i.emoji}  ${i.text}", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (current != null) {
            val progress by vm.progress.collectAsState()
            val days by vm.days.collectAsState()
            ProgressReport(current, progress, days, w)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = w) {
            BigButton("🏠 رجوع للطفل", Modifier.weight(1f), color = C.Mint, tag = "to_child") { vm.backToChild() }
            if (children.size > 1) BigButton("اختيار طفل", Modifier.weight(1f), color = C.White, textColor = C.Ink, tag = "to_kids") { vm.openKids() }
        }
    }
}

/** Getting ready for kindergarten: who brings the child, the first day, and advice for the parents. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KinderCard(vm: AppViewModel, c: Child, modifier: Modifier) {
    val ctx = LocalContext.current
    var escort by remember(c.id) { mutableStateOf(vm.settings.kinderEscort(c.id)) }
    var start by remember(c.id) { mutableStateOf(vm.settings.kinderStart(c.id)) }
    var tips by remember { mutableStateOf(false) }
    Card(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("kinder_card")) {
            Text("🎒 الاستعداد للروضة", style = MaterialTheme.typography.titleLarge)
            Text("منو يوصّل ${c.name} وياخذه من الروضة؟ القصة تحچي عنه.", style = MaterialTheme.typography.bodyLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                com.maryamworld.app.content.Kinder.escorts.forEach { e -> Chip(e.label, escort == e.id, "escort_${e.id}") { escort = e.id; vm.settings.setKinderEscort(c.id, e.id) } }
            }
            val left = daysUntil(start)
            Text(when { left == null -> "أول يوم: ما محدد"; left > 0 -> "أول يوم: $start (باقي $left يوم)"; left == 0 -> "أول يوم: اليوم!"; else -> "بدأ الدوام: $start" }, style = MaterialTheme.typography.bodyLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton("📅 اختيار أول يوم", color = C.Sky, tag = "kinder_date") {
                    val now = java.util.Calendar.getInstance()
                    android.app.DatePickerDialog(ctx, { _, y, m, d ->
                        val day = String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                        start = day; vm.settings.setKinderStart(c.id, day)
                    }, now.get(java.util.Calendar.YEAR), now.get(java.util.Calendar.MONTH), now.get(java.util.Calendar.DAY_OF_MONTH)).show()
                }
                if (start != null) BigButton("مسح", color = C.White, textColor = C.Ink, tag = "kinder_date_clear") { start = null; vm.settings.setKinderStart(c.id, null) }
            }
            BigButton(if (tips) "إخفاء النصايح" else "💡 نصايح لأول أيام الروضة", Modifier.fillMaxWidth(), color = C.Mint, tag = "kinder_tips") { tips = !tips }
            if (tips) com.maryamworld.app.content.Kinder.parentTips.forEach { (e, t) -> Text("$e  $t", style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChildEditor(c: Child, count: Int, vm: AppViewModel, modifier: Modifier, say: (String) -> Unit) {
    // Re-created whenever another child is selected (key = child id).
    var name by remember(c.id) { mutableStateOf(c.name) }
    var gender by remember(c.id) { mutableStateOf(if (c.isGirl) Gender.GIRL else Gender.BOY) }
    var age by remember(c.id) { mutableStateOf(c.age) }
    var confirmReset by remember(c.id) { mutableStateOf(false) }
    var confirmDelete by remember(c.id) { mutableStateOf(false) }
    Card(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("✏️ ملف ${c.name}", style = MaterialTheme.typography.titleLarge)
            val focus = LocalFocusManager.current
            OutlinedTextField(
                value = name, onValueChange = { name = it.take(20) }, shape = com.maryamworld.app.ui.components.FieldShape, colors = com.maryamworld.app.ui.components.fieldColors(),
                label = { Text("الاسم") }, singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth().testTag("child_name"),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("👧 بنت", gender == Gender.GIRL, "c_girl") { gender = Gender.GIRL }
                Chip("👦 ولد", gender == Gender.BOY, "c_boy") { gender = Gender.BOY }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AgeGroup.entries.forEach { a -> Chip(a.label, age == a, "c_age_${a.name}") { age = a } }
            }
            BigButton("حفظ", Modifier.fillMaxWidth(), color = C.Mint, enabled = name.isNotBlank(), tag = "save_child") {
                focus.clearFocus(); vm.saveChild(c, name, gender, age); say("تم حفظ ملف $name")
            }
            BigButton(if (confirmReset) "اضغط مرة أخرى للتأكيد" else "مسح تقدم ${c.name}", Modifier.fillMaxWidth(), color = if (confirmReset) C.Peach else C.White, textColor = C.Ink, tag = "reset_progress") {
                if (confirmReset) { vm.resetProgress(c); confirmReset = false; say("تم مسح التقدم") } else confirmReset = true
            }
            if (count > 1) BigButton(if (confirmDelete) "اضغط مرة أخرى لحذف ${c.name}" else "حذف هذا الطفل", Modifier.fillMaxWidth(), color = if (confirmDelete) C.Peach else C.White, textColor = C.Ink, tag = "delete_child") {
                if (confirmDelete) { vm.deleteChild(c); say("تم الحذف") } else confirmDelete = true
            }
        }
    }
}
