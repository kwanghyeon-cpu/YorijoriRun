package com.khcompany.yorijorirun.ui

import kotlin.math.min

/**
 * Layout decisions for tablets, foldables and large phones, kept as plain math so they can be unit tested.
 * Phones fall inside every limit here, so their screens stay exactly as before.
 */
object AdaptiveLayout {
    /**
     * The widest the game picture gets, as width / height (10:16, a portrait tablet). Phones are narrower
     * and use the whole screen. A wider window (landscape tablet, unfolded foldable, desktop window) shows the
     * field at this shape in the middle with decoration at the sides, so the art isn't stretched and nobody
     * sees more road than a phone player.
     */
    const val PLAY_FIELD_MAX_ASPECT = 0.625f

    /** Menus, pickers and the leaderboard stop growing at this width and sit in the middle. */
    const val CONTENT_MAX_WIDTH_DP = 720f

    /** Pop-up cards (pause, game over, tutorial) stop growing at this width. */
    const val DIALOG_MAX_WIDTH_DP = 480f

    /** The title logo stops growing at this width (it filled the phone's width minus margins). */
    const val LOGO_MAX_WIDTH_DP = 480f

    /** A picker card is at least this wide; the grid adds columns as the room allows. */
    const val GRID_MIN_CELL_DP = 160f

    /** Height of a picker screen around its grid: padding, title, button (at font scale 1). */
    const val PICKER_CHROME_DP = 150f

    /** Text under a city card's picture, and under a character card's picture (stats, strengths), at font scale 1. */
    const val CITY_CARD_TEXT_DP = 52f
    const val CAR_CARD_TEXT_DP = 170f

    /** Tablet-sized width (Material's medium width class starts at 600dp); phones are below it. */
    fun isLargeWidth(widthDp: Float): Boolean = widthDp >= 600f

    /** Width of the game picture for a window of [width] × [height] (any unit, same for both). */
    fun playFieldWidth(width: Float, height: Float, maxAspect: Float = PLAY_FIELD_MAX_ASPECT): Float {
        if (width <= 0f || height <= 0f) return width.coerceAtLeast(0f)
        return min(width, height * maxAspect)
    }

    /**
     * Columns for a picker grid of [itemCount] cards in a [availableWidthDp] × [availableHeightDp] area (gaps of
     * [gapDp]). A card is its picture ([pictureAspect], width / height, inside [cardPaddingDp] of padding) plus
     * [textHeightDp] of text. The fewest columns whose rows all fit the height win (bigger cards), from two
     * (the phone layout) up to one row. A card never gets narrower than [minCellDp] to save height — then the
     * grid scrolls instead. Counts that leave a lonely card in the last row (3 of 4) are skipped.
     */
    fun gridColumns(
        availableWidthDp: Float,
        availableHeightDp: Float,
        itemCount: Int,
        textHeightDp: Float,
        pictureAspect: Float = 1.3f,
        cardPaddingDp: Float = 16f,
        minCellDp: Float = GRID_MIN_CELL_DP,
        gapDp: Float = 12f,
    ): Int {
        val minColumns = 2
        val candidates = (minColumns..maxOf(minColumns, itemCount)).filter { c ->
            c == minColumns || (itemCount % c == 0 && cellWidth(availableWidthDp, c, gapDp) >= minCellDp)
        }
        for (c in candidates) {
            val cardHeight = (cellWidth(availableWidthDp, c, gapDp) - cardPaddingDp) / pictureAspect + textHeightDp
            val rows = (itemCount + c - 1) / c
            if (rows * cardHeight + (rows - 1) * gapDp <= availableHeightDp) return c
        }
        return candidates.last()
    }

    private fun cellWidth(availableWidthDp: Float, columns: Int, gapDp: Float): Float =
        (availableWidthDp - gapDp * (columns - 1)) / columns
}
