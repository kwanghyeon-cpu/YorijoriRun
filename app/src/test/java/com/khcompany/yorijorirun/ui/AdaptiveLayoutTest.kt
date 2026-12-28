package com.khcompany.yorijorirun.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptiveLayoutTest {
    @Test
    fun `phones and portrait tablets use the whole width for the game`() {
        assertEquals(411f, AdaptiveLayout.playFieldWidth(411f, 891f), 0.001f)
        assertEquals(360f, AdaptiveLayout.playFieldWidth(360f, 640f), 0.001f)
        assertEquals(800f, AdaptiveLayout.playFieldWidth(800f, 1280f), 0.001f)
    }

    @Test
    fun `wide windows keep the designed shape, centered`() {
        // Landscape tablet: 800 high -> 500 wide picture.
        assertEquals(500f, AdaptiveLayout.playFieldWidth(1280f, 800f), 0.001f)
        // Unfolded foldable, nearly square.
        assertEquals(1840f * 0.625f, AdaptiveLayout.playFieldWidth(2208f, 1840f), 0.001f)
        // Never wider than the window.
        assertEquals(100f, AdaptiveLayout.playFieldWidth(100f, 10_000f), 0.001f)
    }

    @Test
    fun `empty windows don't produce negative sizes`() {
        assertEquals(0f, AdaptiveLayout.playFieldWidth(0f, 800f), 0.001f)
        assertEquals(300f, AdaptiveLayout.playFieldWidth(300f, 0f), 0.001f)
    }

    private val city = AdaptiveLayout.CITY_CARD_TEXT_DP
    private val car = AdaptiveLayout.CAR_CARD_TEXT_DP
    private val chrome = AdaptiveLayout.PICKER_CHROME_DP

    private fun columns(widthDp: Float, heightDp: Float, text: Float, fontScale: Float = 1f) =
        AdaptiveLayout.gridColumns(
            availableWidthDp = minOf(widthDp, AdaptiveLayout.CONTENT_MAX_WIDTH_DP) - 32f,
            availableHeightDp = heightDp - chrome * fontScale,
            itemCount = 4,
            textHeightDp = text * fontScale,
        )

    @Test
    fun `picker grid keeps two columns on phones`() {
        assertEquals(2, columns(411f, 891f, city))
        assertEquals(2, columns(411f, 891f, car))
        assertEquals(2, columns(360f, 640f, car))
        // Big fonts on a small phone: cards would get too narrow for four, so the grid scrolls instead.
        assertEquals(2, columns(360f, 640f, car, fontScale = 2f))
    }

    @Test
    fun `portrait tablet keeps two big columns`() {
        assertEquals(2, columns(800f, 1280f, city))
        assertEquals(2, columns(800f, 1280f, car))
    }

    @Test
    fun `landscape tablet uses one row when two rows would not fit`() {
        // Cities are short: two rows of two fit 800dp of height.
        assertEquals(2, columns(1280f, 800f, city))
        // Character cards carry stats: two rows don't fit, so all four go in one row.
        assertEquals(4, columns(1280f, 800f, car))
    }

    @Test
    fun `picker grid skips a column count that leaves a lonely card`() {
        // Too short for two rows, room for three columns but not four: 3 of 4 would leave one alone.
        assertEquals(2, AdaptiveLayout.gridColumns(540f, 200f, 4, textHeightDp = 50f))
        // Six cards can use three columns.
        assertEquals(3, AdaptiveLayout.gridColumns(540f, 300f, 6, textHeightDp = 50f))
    }

    @Test
    fun `large width starts at 600dp`() {
        assertEquals(false, AdaptiveLayout.isLargeWidth(411f))
        assertEquals(true, AdaptiveLayout.isLargeWidth(600f))
        assertEquals(true, AdaptiveLayout.isLargeWidth(1280f))
    }
}
