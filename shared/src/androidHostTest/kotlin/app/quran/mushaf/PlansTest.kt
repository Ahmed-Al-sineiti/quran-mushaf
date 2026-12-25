package app.quran.mushaf

import app.quran.mushaf.data.Day
import app.quran.mushaf.data.Plan
import app.quran.mushaf.data.PlanUnit
import app.quran.mushaf.data.Portion
import app.quran.mushaf.data.dayOf
import app.quran.mushaf.data.readPlans
import app.quran.mushaf.data.writePlans
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlansTest {
    /** A Saturday. */
    private val saturday = dayOf(2026, 12, 19)
    private val everyDay = (0..6).toSet()
    private val baqarah = Plan(1, surah = 2, juz = null, revision = false, amount = 4, days = everyDay, start = saturday)

    @Test fun portionsCoverThePlanWithNoGap() {
        for (unit in PlanUnit.entries) for (amount in 1..12) for (surah in listOf(1, 2, 18, 36, 67, 114)) {
            var plan = Plan(1, surah, null, revision = false, unit = unit, amount = amount, days = everyDay, start = saturday)
            val expected = plan.endsOn(saturday)
            val pages = mutableListOf<Int>()
            var day = saturday
            while (!plan.finished) {
                val portion = assertNotNull(plan.portionOn(day, day))
                pages += portion.first..portion.last
                plan = plan.finish(day)
                day += 1
                assertTrue(day.number - saturday.number < 1000)
            }
            assertEquals((plan.firstPage..plan.lastPage).toList(), pages, "$unit $amount $surah")
            if (unit == PlanUnit.Pages) assertEquals(expected, day - 1, "$unit $amount $surah")
        }
    }

    @Test fun comingDaysShowWhatWillBeAsked() {
        assertEquals(Portion(2, 5), baqarah.portionOn(saturday, saturday))
        assertEquals(Portion(6, 9), baqarah.portionOn(saturday + 1, saturday))
        val after = baqarah.finish(saturday)
        assertEquals(Portion(2, 5), after.portionOn(saturday, saturday))
        assertEquals(Portion(6, 9), after.portionOn(saturday + 1, saturday))
        assertEquals(Portion(2, 5), after.review(saturday + 1))
        assertNull(after.review(saturday))
    }

    @Test fun restDaysAndPausesHaveNoPortion() {
        val plan = baqarah.copy(days = setOf(0, 1))
        assertNull(plan.portionOn(saturday + 2, saturday))
        assertNull(plan.copy(paused = true).portionOn(saturday, saturday))
        assertEquals(listOf(saturday, saturday + 1), plan.missed(saturday + 5))
    }

    @Test fun catchingUpEndsOnTheSameDay() {
        val today = saturday + 3
        assertEquals(3, baqarah.missed(today).size)
        val faster = assertNotNull(baqarah.catchUp(today))
        assertTrue(faster.amount > baqarah.amount)
        assertTrue(faster.endsOn(today) <= baqarah.endsOn(saturday))
        assertTrue(baqarah.copy(settled = today).missed(today).isEmpty())
    }

    @Test fun aRevisionStartsOver() {
        var plan = Plan(1, 36, null, revision = true, amount = 4, days = everyDay, start = saturday)
        repeat(2) { plan = plan.finish(saturday + it) }
        assertEquals(plan.firstPage, plan.upcoming(0)?.first)
        assertTrue(!plan.finished)
    }

    @Test fun plansAreReadAsTheyWereWritten() {
        val plans = listOf(
            baqarah.finish(saturday).copy(reviewed = saturday, paused = true),
            Plan(2, null, 30, revision = true, unit = PlanUnit.Quarters, amount = 2, reminder = null, start = Day(20000)),
        )
        assertEquals(plans, readPlans(writePlans(plans)))
        assertEquals(emptyList(), readPlans(""))
        assertEquals(1, readPlans("damaged,line\n" + writePlans(plans.take(1))).size)
    }
}
