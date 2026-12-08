package com.datnuclear.daysleft.domain

import app.cash.turbine.test
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class ProductRulesTest {
    private val zone: ZoneId = TestCalendars.newYork

    @Test fun freeTierLimits() {
        assertTrue(FreeTier.canCreateEvent(existingCount = 1, isPro = false))
        assertFalse(FreeTier.canCreateEvent(existingCount = 2, isPro = false))
        assertTrue(FreeTier.canCreateEvent(existingCount = 50, isPro = true))
        assertFalse(FreeTier.canUseTheme(isPremium = true, isPro = false))
        assertTrue(FreeTier.canUseTheme(isPremium = true, isPro = true))
        assertFalse(FreeTier.canUseLargeWidget(isPro = false))
        assertTrue(FreeTier.canUseLargeWidget(isPro = true))
    }

    @Test fun pinnedEventsSortFirst() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val soon = snapshot("Soon", TestCalendars.instant(2026, 6, 16, zone = zone))
        val pinned = snapshot("Pinned", TestCalendars.instant(2026, 6, 25, zone = zone), pinned = true)
        val sorted = EventSorting.nearestFirst(listOf(soon, pinned), now, zone)
        assertEquals(listOf("Pinned", "Soon"), sorted.map { it.title })
    }

    @Test fun pinnedEventsSortFirstInAFlow() = runTest {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val soon = snapshot("Soon", TestCalendars.instant(2026, 6, 16, zone = zone))
        val pinned = snapshot("Pinned", TestCalendars.instant(2026, 6, 25, zone = zone), pinned = true)
        flowOf(listOf(soon, pinned))
            .map { EventSorting.nearestFirst(it, now, zone) }
            .test {
                assertEquals(listOf("Pinned", "Soon"), awaitItem().map { it.title })
                awaitComplete()
            }
    }

    @Test fun themesMatchTheSharedCatalog() {
        assertEquals(8, Theme.all.size)
        assertEquals(3, Theme.all.count { !it.isPremium })
        assertEquals(
            listOf("minimal-light", "minimal-dark", "sunset", "polaroid", "poster", "progress", "calendar", "neon"),
            Theme.all.map { it.id },
        )
        assertEquals(Theme.sunset, Theme.byId("missing"))
    }

    private fun snapshot(title: String, target: java.time.Instant, pinned: Boolean = false) = EventSnapshot(
        id = EventSnapshot.newId(),
        title = title,
        targetDate = target,
        zoneId = zone.id,
        isPinned = pinned,
        createdAt = target,
    )
}
