package com.maryamworld.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.AppDatabase
import com.maryamworld.app.data.Child
import com.maryamworld.app.data.Gender
import com.maryamworld.app.data.Settings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Setup : Screen
    data object Kids : Screen
    data object Map : Screen
    data class ZoneScreen(val zoneId: String) : Screen
    data object Pin : Screen
    data object Parent : Screen
    data object Rest : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    val settings = Settings(app)

    val children: StateFlow<List<Child>> =
        db.children().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    var screen by mutableStateOf<Screen>(if (settings.setupDone) Screen.Map else Screen.Setup)
        private set
    private val stack = ArrayDeque<Screen>()

    var currentChildId by mutableLongStateOf(settings.currentChildId)
        private set

    /** Set by MainActivity: time only counts while the app is really on screen. */
    var resumed = false

    var limitMinutes by mutableIntStateOf(settings.dailyLimitMinutes)
        private set
    var soundOn by mutableStateOf(settings.soundOn)
        private set

    // PIN protection
    var pinFails by mutableIntStateOf(0)
        private set
    var pinLockedUntil by mutableLongStateOf(0L)
        private set

    init {
        viewModelScope.launch {
            // With several children, start on "who is learning today?".
            if (settings.setupDone && db.children().count() > 1) screen = Screen.Kids
        }
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (resumed && isKidScreen(screen)) {
                    settings.addUsedSecond()
                    if (limitReached()) {
                        stack.clear(); screen = Screen.Rest
                    }
                }
            }
        }
    }

    fun currentChild(list: List<Child>): Child? =
        list.firstOrNull { it.id == currentChildId } ?: list.firstOrNull()

    private fun isKidScreen(s: Screen) = s is Screen.Map || s is Screen.ZoneScreen || s is Screen.Kids

    fun limitReached(): Boolean = limitMinutes > 0 && settings.usedSecondsToday() >= limitMinutes * 60

    /** The child Maryam already waved to in this session (wave only when the app opens / a child is chosen). */
    var welcomedChildId by mutableLongStateOf(-1L)
        private set

    fun needsWelcome(childId: Long) = welcomedChildId != childId

    // ---------- navigation ----------
    fun go(s: Screen) {
        if (screen is Screen.Map) welcomedChildId = currentChildId
        if (isKidScreen(s) && limitReached()) { stack.clear(); screen = Screen.Rest; return }
        stack.addLast(screen); screen = s
    }

    /** Returns false when there is nothing to go back to (the system then closes the app). */
    fun back(): Boolean {
        val prev = stack.removeLastOrNull() ?: return false
        screen = prev
        return true
    }

    private fun resetTo(s: Screen) { stack.clear(); screen = if (isKidScreen(s) && limitReached()) Screen.Rest else s }

    fun backToChild() = resetTo(Screen.Map)
    fun openKids() = resetTo(Screen.Kids)

    // ---------- setup ----------
    fun completeSetup(name: String, gender: Gender, age: AgeGroup, pin: String) {
        viewModelScope.launch {
            val id = db.children().insert(Child(name = name.trim(), gender = gender.name, ageGroup = age.name))
            settings.setPin(pin)
            selectChild(id)
            settings.setupDone = true
            resetTo(Screen.Map)
        }
    }

    fun selectChild(id: Long) { currentChildId = id; settings.currentChildId = id }

    fun chooseChild(id: Long) { selectChild(id); resetTo(Screen.Map) }

    // ---------- parent gate ----------
    /** Returns true when the PIN is right. After 5 wrong tries the pad locks for 30 seconds. */
    fun tryPin(pin: String): Boolean {
        if (System.currentTimeMillis() < pinLockedUntil) return false
        if (settings.checkPin(pin)) {
            pinFails = 0
            screen = Screen.Parent // replace the PIN screen, so "back" never returns to it
            return true
        }
        pinFails++
        if (pinFails >= 5) { pinLockedUntil = System.currentTimeMillis() + 30_000; pinFails = 0 }
        return false
    }

    // ---------- parent actions ----------
    fun saveChild(child: Child, name: String, gender: Gender, age: AgeGroup) = viewModelScope.launch {
        db.children().update(child.copy(name = name.trim(), gender = gender.name, ageGroup = age.name))
    }

    /** True while a new child is being created, so the editor is not used half-way. */
    var adding by mutableStateOf(false)
        private set

    fun addChild(name: String, gender: Gender, age: AgeGroup, done: () -> Unit = {}) {
        if (adding) return
        adding = true
        viewModelScope.launch {
            val id = db.children().insert(Child(name = name.trim(), gender = gender.name, ageGroup = age.name))
            selectChild(id)
            adding = false
            done()
        }
    }

    fun deleteChild(child: Child) = viewModelScope.launch {
        if (children.value.size <= 1) return@launch
        db.progress().clearFor(child.id)
        db.children().delete(child)
        if (currentChildId == child.id) children.value.firstOrNull { it.id != child.id }?.let { selectChild(it.id) }
    }

    fun resetProgress(child: Child) = viewModelScope.launch {
        db.progress().clearFor(child.id)
        db.children().update(child.copy(stars = 0))
    }

    fun setLimit(min: Int) { limitMinutes = min; settings.dailyLimitMinutes = min }
    fun giveMoreTimeToday() = settings.resetUsageToday()
    fun setSound(on: Boolean) { soundOn = on; settings.soundOn = on }
    fun changePin(pin: String) = settings.setPin(pin)
}
