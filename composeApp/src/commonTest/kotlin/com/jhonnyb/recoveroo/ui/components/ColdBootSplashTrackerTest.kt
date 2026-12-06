package com.jhonnyb.recoveroo.ui.components

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ColdBootSplashTrackerTest {

    @BeforeTest
    fun setUp() {
        ColdBootSplashTracker.resetForTesting()
    }

    @AfterTest
    fun tearDown() {
        ColdBootSplashTracker.resetForTesting()
    }

    @Test
    fun showsOnlyOnColdBootAndStaysDismissedAfterCompletion() {
        assertTrue(ColdBootSplashTracker.shouldShowColdBootSplash())

        ColdBootSplashTracker.markCompleted()
        assertFalse(ColdBootSplashTracker.shouldShowColdBootSplash())
    }
}
