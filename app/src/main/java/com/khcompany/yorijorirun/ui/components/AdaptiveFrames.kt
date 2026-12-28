package com.khcompany.yorijorirun.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.khcompany.yorijorirun.ui.AdaptiveLayout

/**
 * Holds a portrait game picture at no wider than [AdaptiveLayout.PLAY_FIELD_MAX_ASPECT], centered. On phones
 * and portrait tablets the field is the whole screen and [sideFill] is never seen; on wider windows
 * [sideFill] paints the whole window behind it and a soft shadow marks the field's edges.
 */
@Composable
fun PlayFieldFrame(
    modifier: Modifier = Modifier,
    sideFill: @Composable BoxScope.() -> Unit = { Box(Modifier.fillMaxSize().background(Color.Black)) },
    content: @Composable BoxScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val fieldWidth = AdaptiveLayout.playFieldWidth(maxWidth.value, maxHeight.value)
        val pillarboxed = fieldWidth < maxWidth.value - 0.5f
        if (pillarboxed) {
            sideFill()
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .then(if (pillarboxed) Modifier.width(fieldWidth.dp) else Modifier.fillMaxSize())
                .fillMaxHeight()
                .then(if (pillarboxed) Modifier.fieldEdgeShadow() else Modifier)
                .clipToBounds(),
            content = content,
        )
    }
}

/** A dark falloff just outside the field's left and right edges (drawn before the clip, so it shows). */
private fun Modifier.fieldEdgeShadow(): Modifier = drawWithContent {
    val shadow = 28.dp.toPx()
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)), startX = -shadow, endX = 0f),
        topLeft = Offset(-shadow, 0f),
        size = Size(shadow, size.height),
    )
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent), startX = size.width, endX = size.width + shadow),
        topLeft = Offset(size.width, 0f),
        size = Size(shadow, size.height),
    )
    drawContent()
}

/**
 * A menu column that stops growing at [AdaptiveLayout.CONTENT_MAX_WIDTH_DP] and sits in the middle; the
 * window around it keeps [background]. Phones are narrower than the limit, so nothing changes there.
 */
@Composable
fun CenteredContent(
    background: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = AdaptiveLayout.CONTENT_MAX_WIDTH_DP.dp)
                .fillMaxSize(),
            content = content,
        )
    }
}

/**
 * [fraction] of the available width, but never wider than [maxDp] (a cap placed after fillMaxWidth would be
 * ignored, since fillMaxWidth fixes the width). Below the cap it is exactly fillMaxWidth([fraction]).
 */
fun Modifier.fillMaxWidthCapped(fraction: Float, maxDp: Float): Modifier =
    widthIn(max = (maxDp / fraction).dp).fillMaxWidth(fraction)
