package com.maryamworld.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maryamworld.app.R
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.Gender
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.maryam.MaryamCharacter
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.components.Card
import com.maryamworld.app.ui.components.Chip
import com.maryamworld.app.ui.theme.C

/** First launch – done by the parent: child's name, girl/boy, age, and the parent PIN. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(onDone: (String, Gender, AgeGroup, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("مريم") }
    var gender by rememberSaveable { mutableStateOf(Gender.GIRL) }
    var age by rememberSaveable { mutableStateOf(AgeGroup.A4_5) }
    var pin by rememberSaveable { mutableStateOf("") }
    var pin2 by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MaryamCharacter(MaryamEvent.AppOpened.mood, 220.dp)
        Text("أهلاً بكم في عالم مريم التعليمي", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text("هذه الصفحة لولي الأمر فقط. تُكمل مرة واحدة.", style = MaterialTheme.typography.bodySmall)

        Card(Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("اسم الطفل", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    shape = com.maryamworld.app.ui.components.FieldShape, colors = com.maryamworld.app.ui.components.fieldColors(),
                    value = name, onValueChange = { name = it.take(20) }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("setup_name"),
                    textStyle = MaterialTheme.typography.bodyLarge,
                )
                Text("بنت أو ولد؟ (حتى تخاطبه مريم بشكل صحيح)", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("👧 بنت", gender == Gender.GIRL, "setup_girl") { gender = Gender.GIRL }
                    Chip("👦 ولد", gender == Gender.BOY, "setup_boy") { gender = Gender.BOY }
                }
                Text("العمر", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AgeGroup.entries.forEach { a -> Chip(a.label, age == a, "setup_age_${a.name}") { age = a } }
                }
                Text("رمز ولي الأمر (4 أرقام)", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    shape = com.maryamworld.app.ui.components.FieldShape, colors = com.maryamworld.app.ui.components.fieldColors(),
                    value = pin, onValueChange = { v -> pin = v.filter(Char::isDigit).take(4) }, singleLine = true,
                    label = { Text("الرمز") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth().testTag("setup_pin"),
                )
                OutlinedTextField(
                    shape = com.maryamworld.app.ui.components.FieldShape, colors = com.maryamworld.app.ui.components.fieldColors(),
                    value = pin2, onValueChange = { v -> pin2 = v.filter(Char::isDigit).take(4) }, singleLine = true,
                    label = { Text("أعد كتابة الرمز") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth().testTag("setup_pin2"),
                )
                if (error != null) Text(error!!, color = C.Coral, modifier = Modifier.testTag("setup_error"))
            }
        }
        BigButton("ابدأ 🚀", Modifier.fillMaxWidth().widthIn(max = 560.dp), tag = "setup_start") {
            error = when {
                name.isBlank() -> "اكتب اسم الطفل"
                pin.length != 4 -> "الرمز يجب أن يكون 4 أرقام"
                pin != pin2 -> "الرمزان غير متطابقين"
                else -> null
            }
            if (error == null) onDone(name, gender, age, pin)
        }
        Spacer(Modifier.height(24.dp))
    }
}
