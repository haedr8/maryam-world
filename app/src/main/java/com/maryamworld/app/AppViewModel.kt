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
import com.maryamworld.app.data.Progress
import com.maryamworld.app.data.DayStat
import com.maryamworld.app.data.Recorder
import com.maryamworld.app.data.Settings
import com.maryamworld.app.data.Wellbeing
import com.maryamworld.app.games.QuizKind
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Setup : Screen
    data object Kids : Screen
    data object Map : Screen
    data class ZoneHome(val zoneId: String) : Screen
    data class BookGrid(val bookId: String) : Screen
    data class ItemPage(val bookId: String, val catIndex: Int, val index: Int) : Screen
    data class Letters(val lang: String) : Screen
    data class LetterPage(val lang: String, val index: Int) : Screen
    data object Numbers : Screen
    data class Quiz(val kind: QuizKind, val level: Int = 1) : Screen
    data object Memory : Screen
    data object Draw : Screen
    data object Reading : Screen
    data object Album : Screen
    data object SpotDiff : Screen
    data class TapOrder(val numbers: Boolean) : Screen
    data object MovingLetters : Screen
    data class Drag(val taskId: String) : Screen
    data object Stories : Screen
    data class StoryPage(val storyId: String) : Screen
    data class Choice(val storyId: String) : Screen
    data class Coop(val theme: String) : Screen
    data object Hunt : Screen
    data object Feelings : Screen
    data object FeelQuiz : Screen
    data object Breathe : Screen
    data object RamadanDays : Screen
    data object RamadanQuiz : Screen
    data class Song(val songId: String) : Screen
    /** A part of «روضة مريم»: an id of Kinder.titles. */
    data class Kinder(val part: String) : Screen
    data object Pin : Screen
    data object Parent : Screen
    data object Rest : Screen
    /** A short movement break; [next] opens after it. */
    data class Break(val next: Screen) : Screen
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    val settings = Settings(app)
    val speaker = Speaker(app).also { it.enabled = settings.soundOn }
    init { Sfx.init(app); Sfx.enabled = settings.soundOn }
    private val recorder = Recorder(db)
    private val childIdFlow = MutableStateFlow(settings.currentChildId)

    /** Progress rows of the current child (for locks, ★ on learned items, and the dashboard). */
    val progress: StateFlow<List<Progress>> = childIdFlow
        .flatMapLatest { id -> if (id < 0) flowOf(emptyList()) else db.progress().observeFor(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val days: StateFlow<List<DayStat>> = childIdFlow
        .flatMapLatest { id -> if (id < 0) flowOf(emptyList()) else db.progress().observeDays(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    var unlockAll by mutableStateOf(settings.unlockAll)
        private set
    var storyMinutes by mutableIntStateOf(settings.storyMinutes)
        private set
    /** When the first bedtime story of this session started (for the parent's story timer). */
    var bedtimeStartedAt = 0L

    override fun onCleared() { speaker.shutdown(); Music.release(); super.onCleared() }

    // ---------- learning records ----------
    private fun cid() = currentChildId
    fun seen(skill: String) { val id = cid(); if (id >= 0) viewModelScope.launch { recorder.seen(id, skill) } }
    fun answer(skill: String, correct: Boolean, firstTry: Boolean) {
        val id = cid(); if (id >= 0) viewModelScope.launch { recorder.answer(id, skill, correct, firstTry) }
    }
    fun lessonDone(skill: String) { val id = cid(); if (id >= 0) viewModelScope.launch { recorder.lessonDone(id, skill) } }
    fun progressOf(skill: String): Progress? = progress.value.firstOrNull { it.skill == skill }

    fun zoneOpen(zone: Zone, stars: Int) = unlockAll || stars >= zone.starsNeeded

    val children: StateFlow<List<Child>> =
        db.children().observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    var screen by mutableStateOf<Screen>(if (settings.setupDone) Screen.Map else Screen.Setup)
        private set
    private val stack = ArrayDeque<Screen>()

    var currentChildId by mutableLongStateOf(settings.currentChildId)
        private set

    /** Set by MainActivity: time only counts while the app is really on screen. */
    private val resumedFlow = MutableStateFlow(false)
    var resumed: Boolean
        get() = resumedFlow.value
        set(v) { resumedFlow.value = v }

    var limitMinutes by mutableIntStateOf(settings.dailyLimitMinutes)
        private set
    var soundOn by mutableStateOf(settings.soundOn)
        private set
    var musicOn by mutableStateOf(settings.musicOn)
        private set

    // PIN protection
    var pinLockedUntil by mutableLongStateOf(settings.pinLockedUntil)
        private set

    init {
        viewModelScope.launch {
            // With several children, start on "who is learning today?".
            if (settings.setupDone && db.children().count() > 1) screen = Screen.Kids
        }
        viewModelScope.launch {
            var pending = 0
            while (true) {
                if (!resumed) {
                    // in the background: stop sounds, save the time, then sleep until the app is back
                    speaker.stop(); Music.pause()
                    if (pending > 0) { settings.addUsedSeconds(currentChildId, pending); pending = 0 }
                    val away = System.currentTimeMillis()
                    resumedFlow.first { it }
                    // a long time away is a real break
                    if (System.currentTimeMillis() - away > Wellbeing.AWAY_RESETS_SECONDS * 1000L) playedSinceBreak = 0
                }
                delay(1000)
                Music.want(getApplication(), musicTrack())
                if (resumed && isKidScreen(screen)) {
                    pending++
                    if (screen !is Screen.Break) playedSinceBreak++
                    if (pending >= 5 || limitReached(pending)) { settings.addUsedSeconds(currentChildId, pending); pending = 0 }
                    if (limitReached()) {
                        stack.clear(); screen = Screen.Rest
                    }
                }
            }
        }
    }

    fun currentChild(list: List<Child>): Child? =
        list.firstOrNull { it.id == currentChildId } ?: list.firstOrNull()

    private fun isKidScreen(s: Screen) = s !is Screen.Setup && s !is Screen.Pin && s !is Screen.Parent && s !is Screen.Rest

    /** The current child's age group (for the limit that fits the age). */
    private val currentAge: AgeGroup? get() = currentChild(children.value)?.age

    /** Minutes allowed today for the current child (0 = no limit). */
    val effectiveLimit: Int get() = Wellbeing.effectiveLimit(limitMinutes, currentAge)

    fun limitReached(extra: Int = 0): Boolean {
        val m = effectiveLimit
        return m > 0 && settings.usedSecondsToday(currentChildId) + extra >= m * 60
    }

    /** Seconds of play since the last movement break. */
    private var playedSinceBreak = 0
    var breaksOn by mutableStateOf(settings.breaksOn)
        private set
    fun changeBreaks(on: Boolean) { breaksOn = on; settings.breaksOn = on }

    private fun breakDue(next: Screen) = breaksOn && isKidScreen(next) && next !is Screen.Break &&
        playedSinceBreak >= (settings.breakEveryOverride.takeIf { it > 0 } ?: Wellbeing.breakEverySeconds(currentAge))

    /** The idea shown on the break that is on screen now. */
    val breakIdea: Wellbeing.Idea get() = Wellbeing.breakIdea(settings.breakCount)

    /** Leave the break screen for where the child was going. */
    fun endBreak(next: Screen) {
        speaker.stop(); playedSinceBreak = 0; settings.breakCount = settings.breakCount + 1
        screen = if (isKidScreen(next) && limitReached()) Screen.Rest else next
    }

    /** How deep the child is (map = 0, a zone = 1, a game inside a zone = 2...). */
    val depth: Int get() = stack.size

    /** The child Maryam already waved to in this session (wave only when the app opens / a child is chosen). */
    var welcomedChildId by mutableLongStateOf(-1L)
        private set

    fun needsWelcome(childId: Long) = welcomedChildId != childId

    // ---------- navigation ----------
    fun go(s: Screen) {
        speaker.stop()
        if (screen is Screen.Map) welcomedChildId = currentChildId
        if (isKidScreen(s) && limitReached()) { stack.clear(); screen = Screen.Rest; return }
        stack.addLast(screen); screen = if (breakDue(s)) Screen.Break(s) else s
    }

    /** Swap the current screen (prev/next inside a book) without adding to "back". */
    fun replace(s: Screen) { speaker.stop(); screen = s }

    /** Move straight on to [s] in place of this screen (no "back" needed), still keeping the time limit and breaks. */
    fun continueTo(s: Screen) {
        speaker.stop()
        screen = when {
            isKidScreen(s) && limitReached() -> { stack.clear(); Screen.Rest }
            breakDue(s) -> Screen.Break(s)
            else -> s
        }
    }

    /** Returns false when there is nothing to go back to (the system then closes the app). */
    fun back(): Boolean {
        speaker.stop()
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

    fun selectChild(id: Long) { currentChildId = id; settings.currentChildId = id; childIdFlow.value = id }

    fun chooseChild(id: Long) { selectChild(id); resetTo(Screen.Map) }

    // ---------- parent gate ----------
    /**
     * Returns true when the PIN is right. After 5 wrong tries the pad locks: 30 seconds, then 1, 2, 4… minutes
     * (at most 15). The count and the lock are saved, so closing and reopening the app does not reset them.
     */
    fun tryPin(pin: String): Boolean {
        val now = System.currentTimeMillis()
        if (now < settings.pinLockedUntil) { pinLockedUntil = settings.pinLockedUntil; return false }
        if (settings.checkPin(pin)) {
            settings.pinFails = 0; settings.pinLocks = 0
            screen = Screen.Parent // replace the PIN screen, so "back" never returns to it
            return true
        }
        val fails = settings.pinFails + 1
        if (fails >= 5) {
            val locks = settings.pinLocks
            val ms = (30_000L shl locks.coerceAtMost(5)).coerceAtMost(15 * 60_000L)
            settings.pinLockedUntil = now + ms; settings.pinLocks = locks + 1; settings.pinFails = 0
            pinLockedUntil = settings.pinLockedUntil
        } else settings.pinFails = fails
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
        db.progress().clearDays(child.id)
        db.children().delete(child)
        if (currentChildId == child.id) children.value.firstOrNull { it.id != child.id }?.let { selectChild(it.id) }
    }

    fun resetProgress(child: Child) = viewModelScope.launch {
        db.progress().clearFor(child.id)
        db.progress().clearDays(child.id)
        db.children().update(child.copy(stars = 0))
    }

    fun setLimit(min: Int) { limitMinutes = min; settings.dailyLimitMinutes = min }
    fun giveMoreTimeToday() = settings.resetUsageToday(currentChildId)
    fun setMusic(on: Boolean) { musicOn = on; settings.musicOn = on; Music.want(getApplication(), musicTrack()) }

    /** Which background track fits the screen now (null = quiet, e.g. while a story is read aloud). */
    fun musicTrack(): String? {
        if (!resumed || !musicOn || !soundOn) return null
        return when (val s = screen) {
            Screen.Setup, Screen.Pin, Screen.Parent -> null
            Screen.Rest -> "night"
            is Screen.Song -> null
            is Screen.Kinder -> if (s.part == "freeze") null else "day"
            is Screen.StoryPage -> if (com.maryamworld.app.content.Content.stories.firstOrNull { it.id == s.storyId }?.bedtime == true) "night" else null
            else -> "day"
        }
    }


    fun setSound(on: Boolean) { soundOn = on; settings.soundOn = on; speaker.enabled = on; Sfx.enabled = on; if (!on) speaker.stop() }
    fun changeUnlockAll(on: Boolean) { unlockAll = on; settings.unlockAll = on }
    fun changeStoryMinutes(m: Int) { storyMinutes = m; settings.storyMinutes = m; bedtimeStartedAt = 0L }
    fun changePin(pin: String) = settings.setPin(pin)
}
