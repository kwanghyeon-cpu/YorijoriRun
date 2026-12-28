package com.khcompany.yorijorirun.ui.screens

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khcompany.yorijorirun.R
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.widthIn
import com.khcompany.yorijorirun.ui.AdaptiveLayout
import com.khcompany.yorijorirun.ui.components.PlayFieldFrame
import com.khcompany.yorijorirun.ui.components.fillMaxWidthCapped
import androidx.compose.runtime.setValue
import com.khcompany.yorijorirun.game.DailyChallenge
import com.khcompany.yorijorirun.game.DailyView
import com.khcompany.yorijorirun.game.GameCatalog
import com.khcompany.yorijorirun.ui.components.GameIcon
import com.khcompany.yorijorirun.ui.components.vector

/** Dark translucent plate behind small text so it stays legible over the busy scene. */
private val PillBackground = Color(0xFF120B22).copy(alpha = 0.62f)

/**
 * Portrait title screen: the logo sits in the sky, a compact PLAY button and the daily challenge sit at the
 * bottom on the near path, and the four riders in between stay in view (same layout as the web build).
 * The gear in the corner opens the sound settings.
 */
@Composable
fun HomeScreen(
    goals: DailyView,
    /** The character PLAY starts with (null before the first pick), and the best per character. */
    savedRideId: String?,
    rideBests: Map<String, Int>,
    highScore: Int,
    daily: DailyChallenge,
    dailyBest: Int,
    onPlay: () -> Unit,
    onDaily: () -> Unit,
    /** Shown once a city and character are saved: PLAY skips the pickers, this goes back to them. */
    onChangeRide: (() -> Unit)? = null,
) {
    var showSound by rememberSaveable { mutableStateOf(false) }
    if (showSound) SoundSettingsDialog(onDismiss = { showSound = false }, showReminder = true)
    // Wider than a portrait tablet: the portrait scene keeps its shape in the middle (cropping it to a wide
    // window would cut off the riders); the sides show the same picture, dimmed.
    PlayFieldFrame(
        sideFill = {
            Image(
                painter = painterResource(R.drawable.home_portrait),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                // Soft focus keeps the sides from competing with the scene (no blur before Android 12).
                modifier = Modifier.fillMaxSize().blur(24.dp),
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)))
        },
    ) {
        // Anchored toward the top (the riders sit ~50-85% down, so they survive the crop even on
        // 16:9 screens) to keep the skyline behind the logo.
        Image(
            painter = painterResource(R.drawable.home_portrait),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(horizontalBias = 0f, verticalBias = -0.6f),
        )
        // (The backdrop is decoration: the logo below carries the title for screen readers.)
        // Darkens the sky behind the logo and the road behind the button; the middle of the
        // scene stays bright.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.55f),
                        0.32f to Color.Black.copy(alpha = 0.10f),
                        0.55f to Color.Black.copy(alpha = 0.15f),
                        0.78f to Color.Black.copy(alpha = 0.10f),
                        1f to Color.Black.copy(alpha = 0.25f),
                    ),
                ),
        )
        val textShadow = Shadow(color = Color.Black.copy(alpha = 0.7f), offset = Offset(0f, 4f), blurRadius = 12f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(0.10f))
            // The designed logo (design/title-icon/logo.html, concept C3); the description keeps the
            // title readable for screen readers.
            Image(
                painter = painterResource(R.drawable.title_logo),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .widthIn(max = AdaptiveLayout.LOGO_MAX_WIDTH_DP.dp)
                    .fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .background(PillBackground, RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )
            // BEST stays up under the subtitle, so nothing but PLAY covers the riders.
            if (highScore > 0) {
                Text(
                    text = "BEST  $highScore",
                    style = MaterialTheme.typography.titleLarge.copy(shadow = textShadow),
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .background(PillBackground, RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            // The saved character's own best (each one has its strengths, so each keeps a record).
            val rideBest = savedRideId?.let { rideBests[it] } ?: 0
            if (savedRideId != null && rideBest > 0) {
                Text(
                    text = stringResource(R.string.home_ride_best, stringResource(GameCatalog.carById(savedRideId).nameRes), rideBest),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .background(PillBackground, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                )
            }
            // Today's goal and the play streak (see DailyGoals), small, under BEST.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(top = 10.dp)
                    .background(PillBackground, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                val goalStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp)
                DailyGoalLine(
                    view = goals,
                    color = Color.White.copy(alpha = 0.9f),
                    doneColor = MaterialTheme.colorScheme.secondary,
                    style = goalStyle,
                )
                StreakLine(goals.streak, MaterialTheme.colorScheme.secondary, goalStyle, Modifier.padding(top = 2.dp))
            }
            // The free space goes here, over the riders; a smaller PLAY sits at the bottom, on the
            // near path below their feet.
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidthCapped(0.5f, maxDp = 320f)
                    .height(52.dp),
            ) {
                Text(
                    text = "PLAY",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            if (onChangeRide != null) {
                TextButton(
                    onClick = onChangeRide,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .background(PillBackground, RoundedCornerShape(50)),
                ) {
                    Text(
                        text = stringResource(R.string.home_change_ride),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
            // Today's challenge: same city, character and road for everybody (see DailyChallenge).
            val dailyCity = stringResource(GameCatalog.cityById(daily.cityId).nameRes)
            val dailyRide = stringResource(GameCatalog.carById(daily.rideId).nameRes)
            Button(
                onClick = onDaily,
                colors = ButtonDefaults.buttonColors(containerColor = PillBackground),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidthCapped(0.72f, maxDp = 440f),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ButtonLabel(GameIcon.CALENDAR, stringResource(R.string.daily_challenge), MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "$dailyCity · $dailyRide" + if (dailyBest > 0) "  ·  " + stringResource(R.string.daily_best, dailyBest) else "",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
        IconButton(
            onClick = { showSound = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(8.dp),
        ) {
            Icon(
                imageVector = GameIcon.GEAR.vector,
                contentDescription = stringResource(R.string.sound_settings),
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
