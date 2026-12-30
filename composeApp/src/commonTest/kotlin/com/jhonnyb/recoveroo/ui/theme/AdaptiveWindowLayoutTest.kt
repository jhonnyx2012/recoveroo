package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdaptiveWindowLayoutTest {

    @Test
    fun `portrait phone and iPad slide over resolve to compact single column with bottom bar`() {
        val phoneLayout = AdaptiveWindowLayout.fromSize(width = 402.dp, height = 874.dp)
        val slideOverLayout = AdaptiveWindowLayout.fromSize(width = 320.dp, height = 1024.dp)

        listOf(phoneLayout, slideOverLayout).forEach { layout ->
            assertEquals(WindowWidthTier.COMPACT, layout.widthTier)
            assertFalse(layout.useNavigationRail)
            assertFalse(layout.isMultiColumnSupported)
            assertFalse(layout.useTwoPaneLayout)
            assertFalse(layout.useHorizontalHeroLayout)
            assertEquals(1, layout.cardGridColumns)
            assertEquals(1, layout.routineCardColumns)
            assertEquals(640.dp, layout.contentMaxWidth)
            assertEquals(640.dp, layout.routineListMaxWidth)
        }
    }

    @Test
    fun `iPad half split view and portrait tablet resolve to medium width with navigation rail and two columns`() {
        val halfSplitLayout = AdaptiveWindowLayout.fromSize(width = 600.dp, height = 834.dp)
        val portraitIpadLayout = AdaptiveWindowLayout.fromSize(width = 834.dp, height = 1194.dp)

        assertEquals(WindowWidthTier.MEDIUM, halfSplitLayout.widthTier)
        assertTrue(halfSplitLayout.useNavigationRail)
        assertTrue(halfSplitLayout.isMultiColumnSupported)
        assertFalse(halfSplitLayout.useTwoPaneLayout)
        assertEquals(2, halfSplitLayout.cardGridColumns)
        assertEquals(1, halfSplitLayout.routineCardColumns)
        assertEquals(680.dp, halfSplitLayout.routineListMaxWidth)
        assertEquals(76.dp, halfSplitLayout.navigationRailWidth)
        assertFalse(halfSplitLayout.contentPaneSupportsTwoColumns)
        assertFalse(halfSplitLayout.useHorizontalHeroLayout)

        assertEquals(WindowWidthTier.MEDIUM, portraitIpadLayout.widthTier)
        assertEquals(WindowHeightTier.EXPANDED, portraitIpadLayout.heightTier)
        assertTrue(portraitIpadLayout.useNavigationRail)
        assertTrue(portraitIpadLayout.useHorizontalHeroLayout)
        assertTrue(portraitIpadLayout.contentPaneSupportsTwoColumns)
        assertEquals(2, portraitIpadLayout.cardGridColumns)
        assertEquals(1, portraitIpadLayout.routineCardColumns)
        assertEquals(680.dp, portraitIpadLayout.routineListMaxWidth)
    }

    @Test
    fun `full screen landscape iPad and large tablet resolve to expanded two pane workspace`() {
        val ipadLandscapeLayout = AdaptiveWindowLayout.fromSize(width = 1194.dp, height = 834.dp)

        assertEquals(WindowWidthTier.EXPANDED, ipadLandscapeLayout.widthTier)
        assertEquals(WindowHeightTier.MEDIUM, ipadLandscapeLayout.heightTier)
        assertTrue(ipadLandscapeLayout.useNavigationRail)
        assertTrue(ipadLandscapeLayout.isExpandedWidth)
        assertTrue(ipadLandscapeLayout.isMultiColumnSupported)
        assertTrue(ipadLandscapeLayout.useTwoPaneLayout)
        assertTrue(ipadLandscapeLayout.useHorizontalHeroLayout)
        assertTrue(ipadLandscapeLayout.contentPaneSupportsTwoColumns)
        assertEquals(2, ipadLandscapeLayout.cardGridColumns)
        assertEquals(2, ipadLandscapeLayout.routineCardColumns)
        assertEquals(76.dp, ipadLandscapeLayout.navigationRailWidth)
        assertEquals(1120.dp, ipadLandscapeLayout.contentMaxWidth)
        assertEquals(1120.dp, ipadLandscapeLayout.routineListMaxWidth)
    }

    @Test
    fun `landscape phone reports compact height tier while keeping horizontal hero capability`() {
        val landscapePhoneLayout = AdaptiveWindowLayout.fromSize(width = 874.dp, height = 402.dp)
        val compactLandscapeLayout = AdaptiveWindowLayout.fromSize(width = 660.dp, height = 360.dp)

        assertEquals(WindowWidthTier.EXPANDED, landscapePhoneLayout.widthTier)
        assertEquals(WindowHeightTier.COMPACT, landscapePhoneLayout.heightTier)
        assertTrue(landscapePhoneLayout.useNavigationRail)
        assertTrue(landscapePhoneLayout.isCompactHeight)
        assertEquals(72.dp, landscapePhoneLayout.navigationRailWidth)
        assertTrue(landscapePhoneLayout.useHorizontalHeroLayout)
        assertFalse(compactLandscapeLayout.contentPaneSupportsTwoColumns)
    }

    @Test
    fun `breakpoint boundary values transition deterministically at 600dp and 840dp`() {
        assertEquals(
            WindowWidthTier.COMPACT,
            AdaptiveWindowLayout.fromSize(width = 599.dp, height = 800.dp).widthTier,
        )
        assertEquals(
            WindowWidthTier.MEDIUM,
            AdaptiveWindowLayout.fromSize(width = 600.dp, height = 800.dp).widthTier,
        )
        assertEquals(
            WindowWidthTier.MEDIUM,
            AdaptiveWindowLayout.fromSize(width = 839.dp, height = 800.dp).widthTier,
        )
        assertEquals(
            WindowWidthTier.EXPANDED,
            AdaptiveWindowLayout.fromSize(width = 840.dp, height = 800.dp).widthTier,
        )
    }
}
