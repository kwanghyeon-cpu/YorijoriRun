package com.khcompany.yorijorirun.ui.screens

import com.khcompany.yorijorirun.R
import androidx.compose.ui.res.stringResource
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.khcompany.yorijorirun.ui.components.fillMaxWidthCapped
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.khcompany.yorijorirun.ui.AdaptiveLayout
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import com.khcompany.yorijorirun.ui.components.GameIcon
import com.khcompany.yorijorirun.ui.components.vector

// Share links — keep in sync with web/js/main.js.
internal const val WEB_PLAY_URL = "https://khcompany.app/YorijoriRun/web/"

/** The web game opened straight into today's challenge (web main.js reads ?daily=1); the daily share text links here. */
internal const val DAILY_PLAY_URL = WEB_PLAY_URL + "?daily=1"
internal const val STORE_URL = "https://play.google.com/store/apps/details?id=com.khcompany.yorijorirun"

/** Whether the first-run tutorial (TutorialOverlay) has been shown on this device. */
internal object FirstRunTutorial {
    private const val PREFS_NAME = "yorijori_run_prefs"
    private const val KEY_SEEN = "tutorial_seen"

    fun seen(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_SEEN, false)

    fun markSeen(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_SEEN, true).apply()
    }
}

/**
 * Shown once, before the very first run: the controls and what keeps a run going. The run starts when
 * the player taps the button (mirrors #tutorial-overlay in the web build).
 */
@Composable
internal fun TutorialOverlay(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidthCapped(0.86f, AdaptiveLayout.DIALOG_MAX_WIDTH_DP)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                // Large font settings on a short window: the card scrolls instead of losing its button.
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.tutorial_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            val tipColor = MaterialTheme.colorScheme.onSurface
            TutorialTip(GameIcon.HAND_TAP, stringResource(R.string.tutorial_move), MaterialTheme.colorScheme.primary, tipColor)
            TutorialTip(GameIcon.WATER_BOTTLE, stringResource(R.string.tutorial_stamina), Color(0xFF4FC3F7), tipColor)
            TutorialTip(GameIcon.TROPHY, stringResource(R.string.tutorial_near), MaterialTheme.colorScheme.secondary, tipColor)
            TutorialTip(GameIcon.SHIELD, stringResource(R.string.tutorial_items), Color(0xFF7FDBFF), tipColor)
            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                ButtonLabel(GameIcon.PLAY, stringResource(R.string.tutorial_start))
            }
        }
    }
}

@Composable
private fun TutorialTip(icon: GameIcon, text: String, iconColor: Color, textColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        // Decorative: the text beside it says it all.
        Icon(imageVector = icon.vector, contentDescription = null, tint = iconColor, modifier = Modifier.size(26.dp))
        Text(text = text, style = MaterialTheme.typography.bodyLarge, color = textColor)
    }
}

@Composable
internal fun StaminaGauge(staminaFraction: () -> Float, modifier: Modifier = Modifier) {
    val fraction = staminaFraction().coerceIn(0f, 1f)
    val barColor = when {
        fraction > 0.5f -> Color(0xFF4CAF50)
        fraction > 0.2f -> Color(0xFFFFC93C)
        else -> Color(0xFFE63946)
    }
    // Screen readers hear it as one progress bar ("Stamina, 60 percent") rather than a label and two boxes.
    val label = stringResource(R.string.hud_stamina)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clearAndSetSemantics {
            contentDescription = label
            progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
        },
    ) {
        HudIconText(
            icon = GameIcon.WATER_BOTTLE,
            text = stringResource(R.string.hud_stamina),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodyLarge,
            iconSize = 16,
        )
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(180.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(RoundedCornerShape(8.dp))
                    .background(barColor),
            )
        }
    }
}

@Composable
internal fun LaneButton(icon: GameIcon, description: String, onClick: () -> Unit, size: Dp = 56.dp) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        ),
        modifier = Modifier.size(size),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Icon(
            imageVector = icon.vector,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(size * 0.46f),
        )
    }
}

/** Small leading icon + bold label, used inside buttons. */
@Composable
internal fun ButtonLabel(icon: GameIcon, text: String, color: Color = Color.Unspecified) {
    val tint = if (color == Color.Unspecified) LocalContentColor.current else color
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        // Decorative: the label next to it names the button.
        Icon(imageVector = icon.vector, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text = text, fontWeight = FontWeight.Bold, color = color)
    }
}

/** HUD readout: icon + text in one color. */
@Composable
internal fun HudIconText(icon: GameIcon, text: String, color: Color, style: androidx.compose.ui.text.TextStyle, iconSize: Int, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        // Decorative: the text next to it carries the meaning.
        Icon(imageVector = icon.vector, contentDescription = null, tint = color, modifier = Modifier.size(iconSize.dp))
        Text(text = text, style = style, color = color)
    }
}
