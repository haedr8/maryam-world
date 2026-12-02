package com.maryamworld.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maryamworld.app.ui.components.TopBar
import com.maryamworld.app.ui.screens.KidsScreen
import com.maryamworld.app.ui.screens.MapScreen
import com.maryamworld.app.ui.screens.ParentScreen
import com.maryamworld.app.ui.screens.PinScreen
import com.maryamworld.app.ui.screens.RestScreen
import com.maryamworld.app.ui.screens.SetupScreen
import com.maryamworld.app.ui.screens.ZoneComingScreen
import com.maryamworld.app.ui.theme.C
import com.maryamworld.app.ui.theme.MaryamTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaryamTheme { AppRoot(vm) { finish() } } }
    }

    override fun onResume() { super.onResume(); vm.resumed = true }
    override fun onPause() { vm.resumed = false; super.onPause() }
}

@Composable
fun AppRoot(vm: AppViewModel, exit: () -> Unit) {
    val children by vm.children.collectAsState()
    val child = vm.currentChild(children)
    val s = vm.screen

    BackHandler { if (!vm.back()) exit() }

    Column(Modifier.fillMaxSize().background(C.Cream).safeDrawingPadding()) {
        val openParent = { vm.go(Screen.Pin) }
        when (s) {
            Screen.Setup -> {}
            Screen.Map -> TopBar("عالم مريم التعليمي", child?.stars, null, openParent)
            Screen.Kids -> TopBar("عالم مريم التعليمي", null, null, openParent)
            is Screen.ZoneScreen -> TopBar(ZONES.first { it.id == s.zoneId }.title, child?.stars, { vm.back() }, openParent)
            Screen.Pin -> TopBar("ولي الأمر", null, { vm.back() }, null)
            Screen.Parent -> TopBar("لوحة ولي الأمر", null, { vm.back() }, null)
            Screen.Rest -> TopBar("وقت الراحة", null, null, openParent)
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth > 600.dp
            AnimatedContent(s, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { st ->
                when (st) {
                    Screen.Setup -> SetupScreen { n, g, a, p -> vm.completeSetup(n, g, a, p) }
                    Screen.Kids -> KidsScreen(children) { vm.chooseChild(it.id) }
                    Screen.Map -> if (child == null) Loading() else MapScreen(child, wide, vm.needsWelcome(child.id)) { z -> vm.go(Screen.ZoneScreen(z.id)) }
                    is Screen.ZoneScreen -> if (child == null) Loading() else
                        ZoneComingScreen(ZONES.first { it.id == st.zoneId }, child) { vm.back() }
                    Screen.Pin -> PinScreen(vm.pinLockedUntil) { vm.tryPin(it) }
                    Screen.Parent -> ParentScreen(vm, children, child)
                    Screen.Rest -> RestScreen(child)
                }
            }
        }
    }
}

@Composable
private fun Loading() = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
