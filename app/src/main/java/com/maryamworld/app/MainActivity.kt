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
import com.maryamworld.app.content.Content
import com.maryamworld.app.ui.games.DragGame
import com.maryamworld.app.ui.games.MemoryGame
import com.maryamworld.app.ui.games.SpotDifferenceGame
import com.maryamworld.app.ui.games.MovingLettersGame
import com.maryamworld.app.ui.games.QuizScreen
import com.maryamworld.app.ui.games.TapOrderGame
import com.maryamworld.app.ui.screens.BookScreen
import com.maryamworld.app.ui.screens.ItemScreen
import com.maryamworld.app.ui.screens.LetterScreen
import com.maryamworld.app.ui.screens.LettersScreen
import com.maryamworld.app.ui.screens.Night
import com.maryamworld.app.ui.screens.NumbersScreen
import com.maryamworld.app.ui.screens.StoriesScreen
import com.maryamworld.app.ui.screens.StoryScreen
import com.maryamworld.app.ui.screens.ZoneHomeScreen
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.padding
import kotlinx.coroutines.delay
import com.maryamworld.app.ui.theme.C
import com.maryamworld.app.ui.theme.MaryamTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaryamTheme { AppRoot(vm) { finish() } } }
    }

    override fun onResume() { super.onResume(); vm.resumed = true }
    override fun onPause() { vm.resumed = false; Music.pause(); super.onPause() }
}

@Composable
fun AppRoot(vm: AppViewModel, exit: () -> Unit) {
    val children by vm.children.collectAsState()
    val child = vm.currentChild(children)
    val s = vm.screen

    BackHandler { if (!vm.back()) exit() }

    var notice by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(notice) { if (notice != null) { delay(3500); notice = null } }
    val night = (s as? Screen.StoryPage)?.let { sp -> Content.stories.firstOrNull { it.id == sp.storyId }?.bedtime } == true

    Column(Modifier.fillMaxSize().background(if (night) Night else C.Cream).safeDrawingPadding()) {
        val openParent = { vm.go(Screen.Pin) }
        val back = { vm.back(); Unit }
        when (s) {
            Screen.Setup -> {}
            Screen.Map -> {} // the home screen has its own scene with the parents' button
            Screen.Kids, Screen.Rest -> TopBar(if (s == Screen.Rest) "وقت الراحة" else "عالم مريم التعليمي", null, null, openParent)
            Screen.Pin -> TopBar("ولي الأمر", null, back, null)
            Screen.Parent -> TopBar("لوحة ولي الأمر", null, back, null)
            else -> TopBar(titleOf(s), child?.stars, back, openParent, dark = night,
                onHome = if (vm.depth > 1) ({ vm.backToChild() }) else null)
        }
        Box(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val wide = maxWidth > 600.dp
                // soft movement between screens: the new one fades in while growing slightly
                AnimatedContent(s, transitionSpec = {
                    (fadeIn(androidx.compose.animation.core.tween(240)) + androidx.compose.animation.scaleIn(androidx.compose.animation.core.tween(240), initialScale = .96f))
                        .togetherWith(fadeOut(androidx.compose.animation.core.tween(140)))
                }, label = "screen") { st ->
                    if (child == null && st != Screen.Setup && st != Screen.Pin && st != Screen.Parent) { Loading(); return@AnimatedContent }
                    when (st) {
                        Screen.Setup -> SetupScreen { n, g, a, p -> vm.completeSetup(n, g, a, p) }
                        Screen.Kids -> KidsScreen(children) { vm.chooseChild(it.id) }
                        Screen.Map -> MapScreen(vm, child!!, wide, vm.needsWelcome(child.id),
                            onZone = { z -> vm.go(if (z.id == "stories") Screen.Stories else Screen.ZoneHome(z.id)) },
                            onLocked = { z -> notice = "تحتاج ${z.starsNeeded} نجوم لفتح ${z.title}. اجمع النجوم من الألعاب!"; vm.speaker.say("اجمع ${z.starsNeeded} نجوم لنفتح ${z.title}") },
                            onDaily = { vm.go(Screen.Quiz(com.maryamworld.app.games.QuizKind.DAILY)) },
                            onAlbum = { vm.go(Screen.Album) }, onDraw = { vm.go(Screen.Draw) },
                            onReading = { vm.go(Screen.Reading) }, onStories = { vm.go(Screen.Stories) }, onParent = openParent)
                        is Screen.ZoneHome -> ZoneHomeScreen(vm, ZONES.first { it.id == st.zoneId }, child!!, onOpen = { vm.go(it) },
                            onLocked = { msg -> notice = msg; vm.speaker.say(msg) })
                        is Screen.BookGrid -> BookScreen(vm, Content.books.getValue(st.bookId)) { c, i -> vm.go(Screen.ItemPage(st.bookId, c, i)) }
                        is Screen.ItemPage -> ItemScreen(vm, child!!, Content.books.getValue(st.bookId), st.catIndex, st.index) { i -> vm.replace(Screen.ItemPage(st.bookId, st.catIndex, i)) }
                        is Screen.Letters -> LettersScreen(vm, st.lang) { i -> vm.go(Screen.LetterPage(st.lang, i)) }
                        is Screen.LetterPage -> LetterScreen(vm, child!!, st.lang, st.index) { i -> vm.replace(Screen.LetterPage(st.lang, i)) }
                        Screen.Numbers -> NumbersScreen(vm, child!!)
                        is Screen.Quiz -> QuizScreen(vm, child!!, st.kind, st.level) { vm.back() }
                        Screen.Memory -> MemoryGame(vm, child!!) { vm.back() }
                        Screen.Draw -> com.maryamworld.app.ui.games.DrawScreen(vm, child!!)
                        Screen.Reading -> com.maryamworld.app.ui.games.ReadingScreen(vm, child!!)
                        Screen.Album -> com.maryamworld.app.ui.screens.AlbumScreen(vm, child!!)
                        Screen.SpotDiff -> SpotDifferenceGame(vm, child!!) { vm.back() }
                        is Screen.TapOrder -> TapOrderGame(vm, child!!, st.numbers) { vm.back() }
                        Screen.MovingLetters -> MovingLettersGame(vm, child!!) { vm.back() }
                        is Screen.Drag -> DragGame(vm, child!!, st.taskId) { vm.back() }
                        Screen.Stories -> StoriesScreen(vm) { vm.go(Screen.StoryPage(it)) }
                        is Screen.StoryPage -> StoryScreen(vm, child!!, st.storyId) { vm.back() }
                        is Screen.Choice -> com.maryamworld.app.ui.screens.ChoiceStoryScreen(vm, child!!, st.storyId) { vm.back() }
                        is Screen.Coop -> com.maryamworld.app.ui.screens.CoopGame(vm, child!!, st.theme) { vm.back() }
                        Screen.Hunt -> com.maryamworld.app.ui.screens.HuntScreen(vm, child!!) { vm.back() }
                        Screen.Feelings -> com.maryamworld.app.ui.screens.FeelingsScreen(vm, child!!)
                        Screen.FeelQuiz -> com.maryamworld.app.ui.screens.FeelQuizScreen(vm, child!!) { vm.back() }
                        Screen.Breathe -> com.maryamworld.app.ui.screens.BreatheScreen(vm, child!!) { vm.back() }
                        Screen.RamadanDays -> com.maryamworld.app.ui.screens.RamadanDaysScreen(vm, child!!)
                        Screen.RamadanQuiz -> com.maryamworld.app.ui.screens.RamadanQuizScreen(vm, child!!) { vm.back() }
                        is Screen.Song -> com.maryamworld.app.ui.screens.SongScreen(vm, st.songId) { vm.back() }
                        is Screen.Kinder -> com.maryamworld.app.ui.screens.KinderScreen(vm, child!!, st.part)
                        Screen.Pin -> PinScreen(vm.pinLockedUntil) { vm.tryPin(it) }
                        Screen.Parent -> ParentScreen(vm, children, child)
                        Screen.Rest -> RestScreen(child)
                        is Screen.Break -> com.maryamworld.app.ui.screens.BreakScreen(vm, child!!) { vm.endBreak(st.next) }
                    }
                }
            }
            com.maryamworld.app.ui.common.ConfettiOverlay()
            notice?.let { n ->
                Text(n, color = C.White, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).clip(RoundedCornerShape(18.dp)).background(C.Ink).padding(14.dp).testTag("notice"))
            }
        }
    }
}

fun titleOf(s: Screen): String = when (s) {
    is Screen.ZoneHome -> ZONES.first { it.id == s.zoneId }.title
    is Screen.BookGrid -> Content.books.getValue(s.bookId).title
    is Screen.ItemPage -> Content.books.getValue(s.bookId).categories[s.catIndex].items[s.index].ar
    is Screen.Letters -> if (s.lang == "ar") "الحروف العربية" else "English Letters"
    is Screen.LetterPage -> if (s.lang == "ar") "حرف " + Content.arLetters[s.index].name else "Letter " + Content.enLetters[s.index].char
    Screen.Numbers -> "الأرقام"
    is Screen.Quiz -> s.kind.title
    Screen.Memory -> "لعبة الذاكرة"
    Screen.Draw -> "ارسم ولوّن"
    Screen.Reading -> "طريق القراءة"
    Screen.Album -> "ألبوم الملصقات"
    Screen.SpotDiff -> "اكتشف الاختلاف"
    is Screen.TapOrder -> if (s.numbers) "رتّب الأرقام" else "رتّب الحروف"
    Screen.MovingLetters -> "الحروف المتحركة"
    is Screen.Drag -> Content.tasks.first { it.id == s.taskId }.title
    Screen.Stories -> "مكتبة الحكايات"
    is Screen.Break -> "استراحة قصيرة"
    is Screen.StoryPage -> Content.stories.first { it.id == s.storyId }.title
    is Screen.Choice -> com.maryamworld.app.content.Family.stories.first { it.id == s.storyId }.title
    is Screen.Coop -> "العبوا سوا: " + com.maryamworld.app.content.Family.coopThemes.first { it.first == s.theme }.second
    Screen.Hunt -> "صيد الكنز"
    Screen.Feelings -> "وجوه مريم"
    Screen.FeelQuiz -> "كيف تشعر مريم؟"
    Screen.Breathe -> "تنفّس مع مريم"
    Screen.RamadanDays -> "أيام رمضان"
    Screen.RamadanQuiz -> "أسئلة رمضان والعيد"
    is Screen.Song -> com.maryamworld.app.content.Family.songs.firstOrNull { it.id == s.songId }?.title ?: "أنشودة"
    is Screen.Kinder -> com.maryamworld.app.content.Kinder.titles.getValue(s.part)
    else -> "عالم مريم التعليمي"
}

@Composable
private fun Loading() = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
