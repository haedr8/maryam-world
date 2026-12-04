package com.maryamworld.app.games

import kotlin.random.Random

/** What the app knows about one skill of one child (copied from the progress table). */
data class SkillStat(val seen: Int, val correct: Int, val wrong: Int, val updatedAt: Long)

/**
 * Local, private adaptive learning. Nothing leaves the phone and nothing is "diagnosed":
 * it only decides WHICH item to ask next and HOW MANY choices to show.
 *
 * Each lesson mixes three kinds of items:
 *  - review  (~30%): items the child got wrong, brought back after a pause (spaced review),
 *  - learning (~60%): new items or items not mastered yet,
 *  - mastered (~10%): easy wins, so the child keeps succeeding and enjoys it.
 */
class Adaptive(private val stats: Map<String, SkillStat>, private val now: Long, private val rnd: Random) {

    fun stat(skill: String): SkillStat? = stats[skill]

    fun mastered(s: SkillStat?) = s != null && s.correct >= 3 && s.correct > s.wrong * 2

    /** Wrong at least once and not yet clearly fixed. */
    fun needsReview(s: SkillStat?) = s != null && s.wrong > 0 && s.correct <= s.wrong * 2

    /**
     * When an item should come back: a wrong answer returns soon (after 10 minutes, then the next day…),
     * a mastered item returns after 1, 3, 7, 14 days so it is not forgotten.
     */
    fun due(s: SkillStat?): Boolean {
        if (s == null) return true
        val wait = when {
            needsReview(s) -> if (s.correct == 0) 10 * MIN else DAY
            mastered(s) -> listOf(1, 3, 7, 14)[(s.correct - 3).coerceIn(0, 3)] * DAY
            else -> 0L
        }
        return now - s.updatedAt >= wait
    }

    /** Picks the next item of [pool], using [skill] to find what the child knows about it. */
    fun <T> pick(pool: List<T>, skill: (T) -> String): T {
        if (pool.size <= 1 || stats.isEmpty()) return pool.random(rnd)
        val review = pool.filter { needsReview(stats[skill(it)]) && due(stats[skill(it)]) }
        val easy = pool.filter { mastered(stats[skill(it)]) }
        val learning = pool.filter { it !in easy && it !in review }
        val roll = rnd.nextInt(100)
        val group = when {
            roll < 30 && review.isNotEmpty() -> review
            roll < 90 && learning.isNotEmpty() -> learning
            easy.isNotEmpty() && roll >= 90 -> easy
            learning.isNotEmpty() -> learning
            review.isNotEmpty() -> review
            else -> pool
        }
        // among learning items, the ones never seen come first half of the time (steady discovery)
        if (group === learning && rnd.nextBoolean()) {
            val unseen = learning.filter { stats[skill(it)] == null }
            if (unseen.isNotEmpty()) return unseen.random(rnd)
        }
        return group.random(rnd)
    }

    /**
     * -1, 0 or +1 choice: a child who answers most questions of this kind right gets one more choice,
     * a child who struggles gets one fewer (never below 2 or above 4). Needs 10 answers to decide.
     */
    fun optionShift(skillPrefix: String): Int {
        var c = 0; var w = 0
        stats.forEach { (k, s) -> if (k.startsWith(skillPrefix)) { c += s.correct; w += s.wrong } }
        if (c + w < 10) return 0
        val acc = c.toDouble() / (c + w)
        return when { acc >= 0.85 -> 1; acc < 0.5 -> -1; else -> 0 }
    }

    /** How many items of these skills are waiting for review now (for the daily lesson and the report). */
    fun dueReviews(skills: Collection<String>): Int = skills.count { needsReview(stats[it]) && due(stats[it]) }

    companion object {
        const val MIN = 60_000L
        const val DAY = 24 * 60 * MIN
        val NONE = Adaptive(emptyMap(), 0L, Random.Default)
    }
}
