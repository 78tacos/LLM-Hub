package com.llmhub.llmhub.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TapUnlockCounterTest {

    @Test
    fun triggersOnSeventhRapidTapAndResets() {
        val counter = TapUnlockCounter(requiredTaps = 7, maxGapMs = 2_000L)
        for (i in 1..6) {
            assertFalse("Tap $i should not trigger", counter.recordTap(i * 300L))
        }
        assertTrue("Tap 7 should trigger", counter.recordTap(7 * 300L))
        // Immediately resets after firing
        assertFalse(counter.recordTap(8 * 300L))
    }

    @Test
    fun resetsAfterTimeoutGap() {
        val counter = TapUnlockCounter(requiredTaps = 7, maxGapMs = 2_000L)
        for (i in 1..6) {
            assertFalse(counter.recordTap(i * 200L))
        }
        // Pause longer than maxGapMs resets the counter back to tap 1
        assertFalse(counter.recordTap(5_000L))
        for (i in 2..6) {
            assertFalse(counter.recordTap(5_000L + i * 200L))
        }
        assertTrue(counter.recordTap(5_000L + 7 * 200L))
    }
}
