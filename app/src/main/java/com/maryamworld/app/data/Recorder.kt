package com.maryamworld.app.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records what the child learned. Skill keys look like "animal:lion", "arLetter:ب", "math:add".
 * Stars: 1 for a correct answer on the first try, +2 for finishing a lesson.
 * Stars are capped (first [STAR_LIMIT] successes of a skill / lesson) so repeating the same
 * thing again and again earns nothing: stars reward learning, not time spent.
 */
class Recorder(private val db: AppDatabase) {
    private fun today() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun seen(childId: Long, skill: String) {
        val p = db.progress().get(childId, skill) ?: Progress(childId, skill)
        db.progress().put(p.copy(seen = p.seen + 1, updatedAt = System.currentTimeMillis()))
    }

    /** Returns stars earned (1 when right on the first try). */
    suspend fun answer(childId: Long, skill: String, correct: Boolean, firstTry: Boolean): Int {
        val p = db.progress().get(childId, skill) ?: Progress(childId, skill)
        db.progress().put(
            p.copy(
                seen = p.seen + 1,
                correct = p.correct + if (correct) 1 else 0,
                wrong = p.wrong + if (correct) 0 else 1,
                updatedAt = System.currentTimeMillis(),
            )
        )
        val d = db.progress().getDay(childId, today()) ?: DayStat(childId, today())
        db.progress().putDay(d.copy(correct = d.correct + if (correct) 1 else 0, wrong = d.wrong + if (correct) 0 else 1))
        val stars = if (correct && firstTry && p.correct < STAR_LIMIT) 1 else 0
        if (stars > 0) db.children().addStars(childId, stars)
        return stars
    }

    suspend fun lessonDone(childId: Long, skill: String): Int {
        val p = db.progress().get(childId, skill) ?: Progress(childId, skill)
        db.progress().put(p.copy(correct = p.correct + 1, seen = p.seen + 1, updatedAt = System.currentTimeMillis()))
        val d = db.progress().getDay(childId, today()) ?: DayStat(childId, today())
        db.progress().putDay(d.copy(lessons = d.lessons + 1))
        val stars = if (p.correct < STAR_LIMIT) 2 else 0
        if (stars > 0) db.children().addStars(childId, stars)
        return stars
    }

    companion object { const val STAR_LIMIT = 3 }
}

/** Learning rules shared by the games and the parent dashboard. */
object Mastery {
    /** A skill is mastered after 3 correct answers with more right than wrong. */
    fun mastered(p: Progress?) = p != null && p.correct >= 3 && p.correct > p.wrong
    fun learned(p: Progress?) = p != null && (p.seen > 0 || p.correct > 0)
    /** Needs review: wrong at least twice and not more right than wrong. */
    fun needsReview(p: Progress) = p.wrong >= 2 && p.wrong >= p.correct
}
