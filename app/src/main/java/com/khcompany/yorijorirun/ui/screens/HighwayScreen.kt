package com.khcompany.yorijorirun.ui.screens

import com.khcompany.yorijorirun.R
import androidx.compose.ui.res.stringResource
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableIntStateOf
import com.khcompany.yorijorirun.game.classifyNetworkError
import com.khcompany.yorijorirun.game.messageRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.khcompany.yorijorirun.ui.components.WATER_ITEM_COLOR
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.khcompany.yorijorirun.ads.AdManager
import com.khcompany.yorijorirun.audio.SoundManager
import com.khcompany.yorijorirun.game.CarOption
import com.khcompany.yorijorirun.game.CityTheme
import com.khcompany.yorijorirun.game.GameStatus
import kotlin.math.ceil
import com.khcompany.yorijorirun.ui.components.drawShieldItem
import com.khcompany.yorijorirun.ui.components.drawShieldBubble
import com.khcompany.yorijorirun.ui.components.drawMagnetItem
import com.khcompany.yorijorirun.ui.components.drawMagnetAura
import com.khcompany.yorijorirun.ui.components.drawWaterBottleItem
import com.khcompany.yorijorirun.ui.components.SHIELD_ITEM_COLOR
import com.khcompany.yorijorirun.ui.components.MAGNET_ITEM_COLOR
import com.khcompany.yorijorirun.game.ItemType
import com.khcompany.yorijorirun.game.GameOverReason
import com.khcompany.yorijorirun.game.LeaderboardRepository
import com.khcompany.yorijorirun.game.Board
import com.khcompany.yorijorirun.game.BoardKind
import com.khcompany.yorijorirun.game.DailyChallenge
import com.khcompany.yorijorirun.game.DailyView
import com.khcompany.yorijorirun.game.LeaderboardRules
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.khcompany.yorijorirun.game.highway.HW_DRAW_DISTANCE
import com.khcompany.yorijorirun.game.highway.HW_HORIZON_FRACTION
import com.khcompany.yorijorirun.game.highway.HW_PLAYER_T
import com.khcompany.yorijorirun.game.highway.fadeForDz
import com.khcompany.yorijorirun.game.highway.patternBlur
import com.khcompany.yorijorirun.game.highway.roadHalfWidth
import com.khcompany.yorijorirun.game.highway.tForDz
import com.khcompany.yorijorirun.game.highway.HighwayEngine
import com.khcompany.yorijorirun.game.highway.RoadStrips
import com.khcompany.yorijorirun.game.highway.TrafficKind
import com.khcompany.yorijorirun.game.highway.skylineScroll
import com.khcompany.yorijorirun.haptics.HapticsManager
import com.khcompany.yorijorirun.ui.components.GameIcon
import com.khcompany.yorijorirun.ui.components.PlayFieldFrame
import com.khcompany.yorijorirun.ui.components.fillMaxWidthCapped
import com.khcompany.yorijorirun.ui.AdaptiveLayout
import androidx.compose.runtime.saveable.rememberSaveable
import com.khcompany.yorijorirun.ui.components.SpriteCache
import com.khcompany.yorijorirun.ui.components.drawCitySkylineSprite
import com.khcompany.yorijorirun.ui.components.drawGroundShadow
import com.khcompany.yorijorirun.ui.components.drawRoadHaze
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

// Long enough that the light/dark bands pass slowly: a full light+dark cycle is twice this, so at the
// 25..31 units/s cruise they pass about 4-5 times a second (with 1 it was 13-15, a tiring flicker).
private const val STRIPE_LENGTH = 3f

/** Speedometer scale: world units per second to the KM/H shown in the HUD. */
// Path speeds, not car speeds: the steady 28-unit cruise reads as about 21 km/h (25..31 units by ride).
private const val KMH_PER_UNIT = 0.75f

// The path has no lane markings (a walking path, not a road); the five lanes are only in the game
// logic. The light/dark bands across the path still show the speed.

/** Scale applied to the road layer so its vibration never exposes an empty edge. */
private const val SHAKE_ZOOM = 1.02f
private const val MAX_LEAN_DEGREES = 4f
private const val VIGNETTE_MAX_ALPHA = 0.5f

/** The left/right lane buttons are big: they are the main controls, tapped constantly. */
private val LANE_BUTTON_SIZE = 84.dp

/** How long the "LEVEL UP" notice stays up when the late game begins. */
private const val LEVEL_UP_SECONDS = 3f

/** Pickup badge radius, in road half-widths at the same depth. */
private const val ITEM_RADIUS = 0.17f
private val ROAD_GRASS = Color(0xFF2E7D32)
// The path's edge is a pale stone curb in two shades (Lane Dash had red-and-white racing kerbs).
private val CURB_SHADE = Color(0xFFB9B0A1)
private val CURB_LIGHT = Color(0xFFDCD5C8)

/**
 * The game: a behind-the-car "OutRun" road. Lane buttons (or a sideways swipe) move one lane per
 * press. Portrait only (the manifest locks the activity to portrait).
 */
@Composable
fun HighwayScreen(
    city: CityTheme,
    car: CarOption,
    /** The daily challenge being played (fixed city, character and dice), or null for a normal run. */
    daily: DailyChallenge?,
    /** The best to beat: the player's high score, or today's best in the daily challenge. */
    highScore: Int,
    /** The character's own best (normal runs; null in the daily challenge). */
    rideBest: Int?,
    /** Called whenever a run starts or restarts (registers it for the leaderboard). */
    onRunStarted: () -> Unit,
    /** Whether the current run reached the server (only then can it go on the weekly or daily board). */
    runIsRegistered: () -> Boolean,
    /** The boards this run is ranked on. */
    boards: List<Board>,
    playsToday: Int,
    adManager: AdManager,
    onScoreFinal: (Int) -> Unit,
    onGameOverAndShouldShowInterstitial: () -> Boolean,
    /** Counts the finished run toward today's goal and the streak (after the run is counted for today). */
    onRecordRun: (score: Int, seconds: Int, nearMisses: Int, water: Int) -> Unit,
    goals: DailyView,
    goalJustDone: Boolean,
    leaderboardRepository: LeaderboardRepository,
    onSubmitScore: (name: String, boards: List<Board>, onFailed: (Throwable) -> Unit) -> Unit,
    onViewLeaderboard: () -> Unit,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val soundManager = remember { SoundManager(context) }
    val haptics = remember { HapticsManager(context) }
    val engine = remember {
        HighwayEngine(onSfx = {
            soundManager.play(it)
            haptics.onEvent(it)
        })
    }
    val strips = remember { RoadStrips() }
    var skyline by remember { mutableStateOf<ImageBitmap?>(null) }
    var playerSprite by remember { mutableStateOf<ImageBitmap?>(null) }
    var trafficSprites by remember { mutableStateOf<Map<TrafficKind, ImageBitmap?>>(emptyMap()) }
    // Second animation frames ("<name>_b"), for the riders that have one; null otherwise.
    var playerSpriteB by remember { mutableStateOf<ImageBitmap?>(null) }
    var trafficSpritesB by remember { mutableStateOf<Map<TrafficKind, ImageBitmap?>>(emptyMap()) }
    var ready by remember { mutableStateOf(false) }
    // First launch ever: explain the controls before the first run starts.
    var showTutorial by remember { mutableStateOf(!FirstRunTutorial.seen(context)) }
    var showSound by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val startRun = {
        engine.start(car.id, daily?.seed)
        onRunStarted()
    }

    // Reused every frame: one batched path per color instead of hundreds of separate rects.
    val oddBands = remember { Path() }
    val roadShape = remember { Path() }
    val curbShape = remember { Path() }
    val roadside = remember { RoadsideBatch() }

    DisposableEffect(Unit) {
        onDispose { soundManager.release() }
    }

    DisposableEffect(activity) {
        val lifecycle = (activity as? ComponentActivity)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) engine.pause()
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    // System back during a run pauses it; back again on the pause screen leaves the run.
    BackHandler(enabled = engine.status == GameStatus.RUNNING) {
        if (engine.paused) onExit() else engine.pause()
    }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(engine.paused) {
        if (engine.paused) soundManager.pauseBgm() else soundManager.resumeBgm()
    }

    LaunchedEffect(Unit) {
        skyline = SpriteCache.load(context, city.spriteName)
        playerSprite = SpriteCache.load(context, car.rearSpriteName)
        trafficSprites = TrafficKind.entries.associateWith { SpriteCache.load(context, it.spriteName) }
        playerSpriteB = SpriteCache.load(context, car.rearSpriteName + "_b")
        trafficSpritesB = TrafficKind.entries.associateWith { SpriteCache.load(context, it.spriteName + "_b") }
        ready = true
        if (!showTutorial) startRun()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            soundManager.startBgm()
        }
    }

    LaunchedEffect(engine.status) {
        if (engine.status == GameStatus.RUNNING) {
            var lastFrameNanos = -1L
            while (engine.status == GameStatus.RUNNING) {
                androidx.compose.runtime.withFrameNanos { frameNanos ->
                    if (lastFrameNanos >= 0L) engine.tick((frameNanos - lastFrameNanos) / 1_000_000_000f)
                    lastFrameNanos = frameNanos
                }
            }
        } else if (engine.status == GameStatus.GAME_OVER) {
            onScoreFinal(engine.score)
            // Interstitials are gated to roughly every Nth game (see
            // GameSessionViewModel.onGameOverAndShouldShowInterstitial), not shown after every
            // short run. A rewarded continue resumes the same run, so it counts once, when the
            // run finally ends.
            if (!engine.usedContinue && onGameOverAndShouldShowInterstitial() && activity != null) {
                adManager.showInterstitial(activity) {}
            }
            // After the run is counted for today, so a "play 3 runs" goal sees this one.
            onRecordRun(engine.score, engine.elapsedSeconds.toInt(), engine.nearMissCount, engine.fuelCollected)
        }
    }

    // Wider than a portrait tablet (landscape tablets, unfolded foldables): the field keeps its shape in the
    // middle, so the art isn't stretched and no one sees more road; the sides get the city's colors, dimmed.
    PlayFieldFrame(
        sideFill = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to city.skyTop,
                            HW_HORIZON_FRACTION to city.skyBottom,
                            HW_HORIZON_FRACTION + 0.001f to lerp(ROAD_GRASS, city.haze, 0.2f),
                            1f to Color(0xFF1B4D1E),
                        ),
                    )
                    .background(Color.Black.copy(alpha = 0.55f)),
            )
        },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // Road sway: a slow, small rise and fall (about twice a second at cruise). A fast jitter of
                // the whole picture tires the eyes. The slight zoom keeps the shifted frame from showing an
                // empty edge.
                .graphicsLayer {
                    val speedRatio = (engine.speed / HighwayEngine.MAX_SPEED).coerceIn(0f, 1f)
                    val amplitude = size.height * 0.0004f * speedRatio * speedRatio
                    scaleX = SHAKE_ZOOM
                    scaleY = SHAKE_ZOOM
                    translationY = sin(engine.z * 0.45f) * amplitude
                },
        ) {
            if (!ready) {
                drawRect(Color.Black)
                return@Canvas
            }
            val w = size.width
            val h = size.height
            val horizonY = h * HW_HORIZON_FRACTION
            val roadH = h - horizonY
            val rowH = max(3f, roadH / 110f)

            // The road first: the skyline reads its bend (see skylineScroll).
            strips.compute(engine.z, w, horizonY, h, rowH, STRIPE_LENGTH)

            val sky = skyline
            if (sky != null) {
                drawCitySkylineSprite(sky, horizonY, skylineScroll(strips, w), 1f)
            } else {
                drawRect(
                    brush = Brush.verticalGradient(listOf(city.skyTop, city.skyBottom), endY = horizonY),
                    size = Size(w, horizonY),
                )
            }

            val grassLight = lerp(ROAD_GRASS, city.haze, 0.2f)
            val grassDark = lerp(Color(0xFF276B2A), city.haze, 0.2f)
            // The bands blend toward their average color if they would ever pass fast enough to flicker.
            val bandBlur = patternBlur(engine.speed, STRIPE_LENGTH * 2f) * 0.5f
            drawRect(lerp(grassLight, grassDark, bandBlur), Offset(0f, horizonY), Size(w, roadH))

            // The path and its curbs are smooth polygons through the strip centers (a rectangle per strip
            // stair-stepped the edges), and the alternating bands are horizontal rectangles clipped to
            // them. Mirrors the road drawing in web/js/highway-render.js.
            oddBands.reset(); roadShape.reset(); curbShape.reset()
            for (i in 0 until strips.count) {
                if (strips.band[i] == 1) oddBands.addRect(Rect(0f, strips.yTop[i], w, strips.yBottom[i] + 0.5f))
            }
            roadShape.addRoadBand(strips, -1f, 1f)
            curbShape.addRoadBand(strips, -1.14f, -1f)
            curbShape.addRoadBand(strips, 1f, 1.14f)
            drawPath(oddBands, lerp(grassDark, grassLight, bandBlur))
            drawPath(curbShape, lerp(CURB_SHADE, CURB_LIGHT, bandBlur))
            clipPath(curbShape) { drawPath(oddBands, lerp(CURB_LIGHT, CURB_SHADE, bandBlur)) }
            drawPath(roadShape, lerp(city.roadColor, Color.White, 0.10f - 0.05f * bandBlur))
            clipPath(roadShape) { drawPath(oddBands, lerp(city.roadColor, Color.White, 0.05f + 0.05f * bandBlur)) }
            drawRoadside(
                batch = roadside,
                strips = strips,
                cameraZ = engine.z,
                horizonY = horizonY,
                rowHeight = rowH,
                postColor = lerp(Color(0xFF3A3F4B), city.haze, 0.15f),
                lampColor = Color(0xFFFFE9A8),
                bushColor = lerp(Color(0xFF1F5E27), city.haze, 0.2f),
            )
            // No speed-line streaks: at the steady path speed they would fly past the edge of view all run.
            drawRoadHaze(city, horizonY)

            // Pickups, far to near; they hover just above the road with a small shadow.
            for (item in engine.items.sortedByDescending { it.z }) {
                val dz = item.z - engine.z
                if (dz < 1f || dz > HW_DRAW_DISTANCE) continue
                val t = tForDz(dz)
                val y = horizonY + roadH * t
                val half = roadHalfWidth(t, w)
                val pulse = 1f + 0.08f * sin(engine.elapsedSeconds * 6f + item.id)
                val radius = ITEM_RADIUS * half * pulse
                val cx = strips.centerXAt(y, h, rowH) + item.lx * half
                val color = when (item.type) {
                    ItemType.FUEL -> WATER_ITEM_COLOR
                    ItemType.SHIELD -> SHIELD_ITEM_COLOR
                    ItemType.MAGNET -> MAGNET_ITEM_COLOR
                }
                // A pickup must never be mistaken for a car: a pad ringed on the road, a halo, a
                // white rim and a gentle bob — none of which a vehicle or an obstacle has.
                withFade(fadeForDz(dz), Rect(cx - radius * 3.5f, y - radius * 5.5f, cx + radius * 3.5f, y + radius)) {
                drawOval(
                    color = color.copy(alpha = 0.85f),
                    topLeft = Offset(cx - radius * 1.5f, y - radius * 0.38f),
                    size = Size(radius * 3f, radius * 0.76f),
                    style = Stroke(width = max(2f, radius * 0.14f)),
                )
                val center = Offset(cx, y - radius * 1.35f + sin(engine.elapsedSeconds * 4f + item.id) * radius * 0.12f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(color.copy(alpha = 0.6f), Color.Transparent), center = center, radius = radius * 2.3f),
                    radius = radius * 2.3f,
                    center = center,
                )
                when (item.type) {
                    ItemType.FUEL -> drawWaterBottleItem(center, radius)
                    ItemType.SHIELD -> drawShieldItem(center, radius)
                    ItemType.MAGNET -> drawMagnetItem(center, radius)
                }
                drawCircle(Color.White.copy(alpha = 0.9f), radius = radius * 1.1f, center = center, style = Stroke(width = max(1.5f, radius * 0.1f)))
                }
            }

            // Traffic, far to near so closer cars paint over farther ones.
            for (traffic in engine.traffic.sortedByDescending { it.z }) {
                val dz = traffic.z - engine.z
                if (dz < 1f || dz > HW_DRAW_DISTANCE) continue
                val t = tForDz(dz)
                val y = horizonY + roadH * t
                val half = roadHalfWidth(t, w)
                val width = traffic.kind.drawHalfWidth * 2f * half
                val cx = strips.centerXAt(y, h, rowH) + traffic.lx * half
                val trafficSprite = trafficSprites[traffic.kind]
                // The fade layer must hold the whole sprite, tall riders included.
                val top = y - width * (traffic.kind.heightFactor + 0.3f)
                withFade(fadeForDz(dz), Rect(cx - width, top, cx + width, y + width * 0.2f)) {
                    if (trafficSprite != null) {
                        val pose = riderPose(
                            motionStyleFor(traffic.kind),
                            engine.elapsedSeconds,
                            trafficCadence(traffic.speed),
                            motionPhase(traffic.id),
                        )
                        val frame = if (pose.frame == 1) trafficSpritesB[traffic.kind] ?: trafficSprite else trafficSprite
                        drawRearSprite(frame, cx = cx, bottomY = y, width = width, pose = pose)
                    } else {
                        val (body, roof) = trafficColors(traffic.kind)
                        drawRearCar(cx, y, width, traffic.kind.heightFactor, body, roof)
                    }
                }
            }

            val playerY = horizonY + roadH * HW_PLAYER_T
            // The road is fixed at the bottom of the screen: the car moves across it.
            val playerHalf = roadHalfWidth(HW_PLAYER_T, w)
            val playerCx = strips.centerXAt(playerY, h, rowH) + engine.playerX * playerHalf
            // Every ride is drawn the same height; a wide sprite is capped to its lane and keeps its shape.
            val sprite = playerSprite
            val playerAspect = if (sprite != null) sprite.height.toFloat() / sprite.width else 0.8f
            val playerWidth = minOf(
                HighwayEngine.PLAYER_DRAW_HEIGHT / playerAspect,
                HighwayEngine.PLAYER_DRAW_MAX_WIDTH,
            ) * playerHalf
            val playerHeight = playerWidth * playerAspect
            if (sprite != null) {
                val pose = riderPose(
                    motionStyleForRide(car.id),
                    engine.elapsedSeconds,
                    playerCadence(engine.speed / HighwayEngine.MAX_SPEED),
                    0f,
                )
                drawRearSprite(
                    if (pose.frame == 1) playerSpriteB ?: sprite else sprite,
                    cx = playerCx,
                    bottomY = playerY,
                    width = playerWidth,
                    leanDegrees = engine.steerLean * MAX_LEAN_DEGREES,
                    pose = pose,
                )
            } else {
                drawRearCar(
                    cx = playerCx,
                    bottomY = playerY,
                    width = playerWidth,
                    heightFactor = 0.8f,
                    body = car.bodyColor,
                    roof = car.roofColor,
                )
            }
            // Power-up effects around the car.
            val bodyCenter = Offset(playerCx, playerY - playerHeight / 2f)
            if (engine.magnetTimeLeft > 0f) {
                drawMagnetAura(bodyCenter, playerWidth * 0.62f, playerHeight * 0.95f, engine.elapsedSeconds * 60f)
            }
            if (engine.shieldTimeLeft > 0f) {
                // Blinks during the last 1.5 s so you see it about to run out.
                val ending = engine.shieldTimeLeft < 1.5f
                val alpha = if (ending && (engine.shieldTimeLeft * 8f).toInt() % 2 == 0) 0.3f else 1f
                drawShieldBubble(bodyCenter, playerWidth * 0.58f, playerHeight * 0.85f, alpha)
            }
        }

        // Tunnel vision: the screen edges darken as the speed climbs.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val brush = Brush.radialGradient(
                        0.5f to Color.Transparent,
                        1f to Color.Black,
                        center = Offset(size.width / 2f, size.height * 0.55f),
                        radius = hypot(size.width, size.height) * 0.55f,
                    )
                    onDrawBehind {
                        val speedRatio = (engine.speed / HighwayEngine.MAX_SPEED).coerceIn(0f, 1f)
                        val alpha = ((speedRatio - 0.5f) / 0.5f).coerceIn(0f, 1f) * VIGNETTE_MAX_ALPHA
                        if (alpha > 0.01f) drawRect(brush, alpha = alpha)
                    }
                },
        )

        // A sideways swipe moves one lane that way, the
        // buttons below do the same with a tap.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    var dragAccum = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccum = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragAccum += dragAmount
                            when {
                                dragAccum > 50f -> {
                                    engine.moveLane(1)
                                    dragAccum = 0f
                                }
                                dragAccum < -50f -> {
                                    engine.moveLane(-1)
                                    dragAccum = 0f
                                }
                            }
                        },
                    )
                },
        )

        HighwayHud(engine, highScore, modifier = Modifier.fillMaxSize())

        if (engine.status == GameStatus.RUNNING && !engine.paused) {
            HighwayControls(
                onLeft = { engine.moveLane(-1) },
                onRight = { engine.moveLane(1) },
                onPause = { engine.pause() },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        if (engine.status == GameStatus.RUNNING && engine.paused) {
            HighwayDialog(title = stringResource(R.string.pause_title)) {
                Button(onClick = { engine.resume() }, modifier = Modifier.fillMaxWidth()) {
                    ButtonLabel(GameIcon.PLAY, stringResource(R.string.resume))
                }
                Button(
                    onClick = { startRun() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    ButtonLabel(GameIcon.RETRY, stringResource(R.string.restart), MaterialTheme.colorScheme.onBackground)
                }
                Button(
                    onClick = { showSound = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    ButtonLabel(GameIcon.SPEAKER, stringResource(R.string.sound_settings), MaterialTheme.colorScheme.onBackground)
                }
                Button(
                    onClick = { haptics.toggle(!haptics.enabled) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    ButtonLabel(
                        GameIcon.VIBRATE,
                        if (haptics.enabled) stringResource(R.string.vibration_on) else stringResource(R.string.vibration_off),
                        MaterialTheme.colorScheme.onBackground,
                    )
                }
                // Only where the consent rules apply (EEA, UK…): a way back into the ad consent choices.
                if (adManager.privacyOptionsRequired && activity != null) {
                    Button(
                        onClick = { adManager.showPrivacyOptions(activity) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    ) {
                        ButtonLabel(GameIcon.GEAR, stringResource(R.string.privacy_options), MaterialTheme.colorScheme.onBackground)
                    }
                }
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    ButtonLabel(GameIcon.HOME, "HOME", MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        if (engine.status == GameStatus.GAME_OVER) {
            val relatedApps = rememberRelatedApps()
            HighwayDialog(title = "GAME OVER") {
                if (daily != null) {
                    HudIconText(
                        icon = GameIcon.CALENDAR,
                        text = stringResource(R.string.daily_challenge),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge,
                        iconSize = 18,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                Text(
                    text = if (engine.gameOverReason == GameOverReason.FUEL_EMPTY) stringResource(R.string.gameover_stamina) else stringResource(R.string.gameover_bumped),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                Text(
                    text = "SCORE ${engine.score}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                // Not an overall record, but this character's best (each character keeps its own).
                val rideRecord = rideBest != null && engine.score > 0 && engine.score >= rideBest && engine.score < highScore
                Text(
                    text = if (engine.score >= highScore) "NEW BEST!" else "BEST $highScore",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = if (rideRecord) 0.dp else 8.dp),
                )
                if (rideRecord) {
                    Text(
                        text = stringResource(R.string.ride_new_best, stringResource(car.nameRes)),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                val statColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                Text(
                    text = stringResource(R.string.gameover_stats, engine.elapsedSeconds.toInt(), engine.nearMissCount, engine.fuelCollected),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
                    color = statColor,
                )
                Text(
                    text = stringResource(R.string.plays_today, playsToday),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
                    color = statColor,
                )
                // Today's goal: highlighted on the run that just met it.
                DailyGoalLine(
                    view = goals,
                    color = statColor,
                    doneColor = if (goalJustDone) MaterialTheme.colorScheme.primary else statColor,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = if (goalJustDone) FontWeight.Bold else FontWeight.Normal,
                    ),
                    modifier = Modifier.padding(top = 2.dp, bottom = 14.dp),
                )
                var continueRequested by remember { mutableStateOf(false) }
                if (!engine.usedContinue && adManager.isRewardedReady && !continueRequested) {
                    Button(
                        onClick = {
                            continueRequested = true
                            activity?.let { a ->
                                adManager.showRewarded(a, onReward = { engine.continueAfterAd() }, onUnavailable = { continueRequested = false })
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                    ) {
                        ButtonLabel(GameIcon.PLAY_CIRCLE, stringResource(R.string.continue_with_ad))
                    }
                }
                HighwayRankSection(
                    score = engine.score,
                    boards = boards,
                    runIsRegistered = runIsRegistered,
                    leaderboardRepository = leaderboardRepository,
                    soundManager = soundManager,
                    snackbarHostState = snackbarHostState,
                    onSubmitScore = onSubmitScore,
                )
                Button(
                    onClick = onViewLeaderboard,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    ButtonLabel(GameIcon.RANKING, stringResource(R.string.leaderboard), MaterialTheme.colorScheme.onBackground)
                }
                Button(
                    onClick = {
                        val info = ShareCardInfo(engine.score, maxOf(highScore, engine.score), city, car, daily)
                        scope.launch { shareScoreCard(context, info) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    ButtonLabel(GameIcon.SHARE, stringResource(R.string.share), MaterialTheme.colorScheme.onBackground)
                }
                Button(onClick = { startRun() }, modifier = Modifier.fillMaxWidth()) {
                    ButtonLabel(GameIcon.RETRY, "RETRY")
                }
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    ButtonLabel(GameIcon.HOME, "HOME", MaterialTheme.colorScheme.onBackground)
                }
                // One quiet line to the sibling racing game (no popup, no reward).
                RelatedGameLink(apps = relatedApps, modifier = Modifier.padding(top = 4.dp))
            }
        }

        if (showTutorial && ready) {
            TutorialOverlay(onStart = {
                FirstRunTutorial.markSeen(context)
                showTutorial = false
                startRun()
            })
        }
        if (showSound) {
            SoundSettingsDialog(
                onDismiss = { showSound = false },
                onBgmChange = { soundManager.bgmVolume = it },
                onSfxChange = { soundManager.sfxVolume = it },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars),
        )
    }
}

/** Left / right lane buttons (one lane per tap) with a small pause button between them. */
@Composable
private fun HighwayControls(onLeft: () -> Unit, onRight: () -> Unit, onPause: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        LaneButton(icon = GameIcon.CARET_LEFT, description = stringResource(R.string.lane_left), onClick = onLeft, size = LANE_BUTTON_SIZE)
        LaneButton(icon = GameIcon.PAUSE, description = stringResource(R.string.pause_title), onClick = onPause)
        LaneButton(icon = GameIcon.CARET_RIGHT, description = stringResource(R.string.lane_right), onClick = onRight, size = LANE_BUTTON_SIZE)
    }
}

@Composable
private fun HighwayHud(engine: HighwayEngine, highScore: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.windowInsetsPadding(WindowInsets.displayCutout)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                HudIconText(
                    icon = GameIcon.GAUGE,
                    text = "${(engine.speed * KMH_PER_UNIT).roundToInt()} KM/H",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleLarge,
                    iconSize = 24,
                )
                if (engine.shieldTimeLeft > 0f) {
                    HudIconText(
                        icon = GameIcon.SHIELD,
                        text = stringResource(R.string.shield_seconds, ceil(engine.shieldTimeLeft).toInt()),
                        color = SHIELD_ITEM_COLOR,
                        style = MaterialTheme.typography.bodyLarge,
                        iconSize = 18,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (engine.magnetTimeLeft > 0f) {
                    HudIconText(
                        icon = GameIcon.MAGNET,
                        text = stringResource(R.string.magnet_seconds, ceil(engine.magnetTimeLeft).toInt()),
                        color = MAGNET_ITEM_COLOR,
                        style = MaterialTheme.typography.bodyLarge,
                        iconSize = 18,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "SCORE ${engine.score}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "BEST $highScore",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        StaminaGauge(
            staminaFraction = { engine.fuel / HighwayEngine.MAX_FUEL },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 76.dp),
        )
        if (engine.nearMissFlash > 0f) {
            Text(
                text = "NEAR MISS +${HighwayEngine.NEAR_MISS_SCORE}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 150.dp)
                    .alpha((engine.nearMissFlash / HighwayEngine.NEAR_MISS_FLASH_SECONDS * 1.6f).coerceIn(0f, 1f)),
            )
        }
        // The late game starts: a short notice that things are about to speed up.
        val sinceLate = engine.elapsedSeconds - HighwayEngine.LATE_START_SECONDS
        if (engine.status == GameStatus.RUNNING && sinceLate in 0f..LEVEL_UP_SECONDS) {
            Text(
                text = stringResource(R.string.level_up),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 150.dp)
                    .alpha((1f - sinceLate / LEVEL_UP_SECONDS).coerceIn(0f, 1f)),
            )
        }
        if (engine.status == GameStatus.RUNNING && engine.elapsedSeconds < 4f) {
            Text(
                text = stringResource(R.string.tutorial_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 140.dp),
            )
        }
    }
}

/**
 * Checks the run against its boards (all time and this week, or today's challenge) and, if it makes any TOP 10,
 * asks for a name to submit. Weekly and daily entries need the run registered on the server.
 */
@Composable
private fun HighwayRankSection(
    score: Int,
    boards: List<Board>,
    runIsRegistered: () -> Boolean,
    leaderboardRepository: LeaderboardRepository,
    soundManager: SoundManager,
    snackbarHostState: SnackbarHostState,
    onSubmitScore: (name: String, boards: List<Board>, onFailed: (Throwable) -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var qualifying by remember(score) { mutableStateOf<List<BoardKind>?>(null) }
    var pointsToTop by remember(score) { mutableStateOf<Int?>(null) }
    var fetchFailed by remember(score) { mutableStateOf(false) }
    var fetchAttempt by remember(score) { mutableIntStateOf(0) }
    var submitting by remember(score) { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(score, fetchAttempt) {
        val tops = boards.map { board ->
            board to try {
                leaderboardRepository.fetchTopScores(board, LeaderboardRules.TOP)
            } catch (e: Exception) {
                android.util.Log.e("Leaderboard", "fetchTopScores failed", e)
                null
            }
        }
        val registered = runIsRegistered()
        val made = tops.filter { (board, top) ->
            top != null && LeaderboardRules.qualifies(top, score) &&
                (registered || board.kind == BoardKind.ALL_TIME)
        }.map { it.first.kind }
        fetchFailed = tops.all { it.second == null }
        qualifying = made
        pointsToTop = if (made.isEmpty()) tops.firstOrNull()?.second?.let { LeaderboardRules.pointsToTop(it, score) } else null
        if (made.isNotEmpty()) soundManager.playNewBest()
    }

    // On failure the name stays in the field; the snackbar says why and can send it again.
    fun submit() {
        submitting = true
        // Normal runs go on both all-time and weekly boards (each keeps its own TOP 10).
        onSubmitScore(name, boards) { e ->
            submitting = false
            val reason = context.getString(classifyNetworkError(e).messageRes())
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = context.getString(R.string.submit_failed, reason),
                    actionLabel = context.getString(R.string.retry),
                    duration = SnackbarDuration.Long,
                )
                if (result == SnackbarResult.ActionPerformed && !submitting) submit()
            }
        }
    }

    // Without any TOP 10 list we can't tell if the run made it: say so instead of hiding the name field.
    if (fetchFailed && score > 0) {
        TextButton(
            onClick = {
                fetchFailed = false
                fetchAttempt += 1
            },
            modifier = Modifier.padding(bottom = 6.dp),
        ) {
            Text(
                text = stringResource(R.string.rank_offline_retry),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
    val isDaily = boards.any { it.kind == BoardKind.DAILY }
    pointsToTop?.let {
        Text(
            text = stringResource(if (isDaily) R.string.daily_top10_gap else R.string.top10_gap, it),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 10.dp),
        )
    }
    val made = qualifying.orEmpty()
    if (made.isNotEmpty()) {
        HudIconText(
            icon = GameIcon.TROPHY,
            text = stringResource(
                when {
                    BoardKind.DAILY in made -> R.string.daily_top10_in
                    BoardKind.ALL_TIME in made -> R.string.top10_in
                    else -> R.string.weekly_top10_in
                },
            ),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyLarge,
            iconSize = 20,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 12) name = it },
            singleLine = true,
            enabled = !submitting,
            placeholder = { Text(stringResource(R.string.name_hint)) },
            colors = TextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { submit() },
            enabled = !submitting,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
        ) {
            Text(
                text = stringResource(if (submitting) R.string.submitting else R.string.submit),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HighwayDialog(title: String, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidthCapped(0.84f, AdaptiveLayout.DIALOG_MAX_WIDTH_DP)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .semantics { heading() }
                    .padding(bottom = 12.dp),
            )
            content()
        }
    }
}

private fun trafficColors(kind: TrafficKind): Pair<Color, Color> = when (kind) {
    TrafficKind.SEDAN -> Color(0xFF8D99AE) to Color(0xFF2B2D3A)
    TrafficKind.SUV -> Color(0xFF5C6478) to Color(0xFF2B2D3A)
    TrafficKind.BUS -> Color(0xFFA7AFBF) to Color(0xFF2B2D3A)
    TrafficKind.TRUCK -> Color(0xFF7F8CA8) to Color(0xFF3B4256)
    TrafficKind.CONE -> Color(0xFFFF7A1A) to Color(0xFFFFFFFF)
    TrafficKind.BARRIER -> Color(0xFFE8E8E8) to Color(0xFFE63946)
}

/**
 * Runs [block] at [fade] opacity (things entering at the far end fade in instead of popping up). Only
 * the small [bounds] are put on a separate layer, and only while the thing is actually fading.
 */
private inline fun DrawScope.withFade(fade: Float, bounds: Rect, block: DrawScope.() -> Unit) {
    if (fade >= 0.99f) {
        block()
        return
    }
    val paint = Paint().apply { alpha = fade }
    drawIntoCanvas { it.saveLayer(bounds, paint) }
    block()
    drawIntoCanvas { it.restore() }
}

/** Draws a rear-view sprite bottom-anchored at [bottomY]; the height follows the image's own aspect. */
private fun DrawScope.drawRearSprite(
    sprite: ImageBitmap,
    cx: Float,
    bottomY: Float,
    width: Float,
    leanDegrees: Float = 0f,
    pose: RiderPose = RiderPose.STILL,
) {
    val height = width * sprite.height / sprite.width
    // The shadow stays on the ground; it shrinks and fades a little while the rider is in the air.
    val air = pose.lift.coerceIn(0f, 0.2f)
    drawGroundShadow(cx, bottomY, width * (1f - 2f * air), height, alpha = 0.38f * (1f - 4f * air))
    val pivot = Offset(cx, bottomY)
    // Leaning and the pose's rock both pivot on the contact line, so the rider rolls into the turn
    // and sways over its own feet/wheels; the hop lifts it off the shadow; the squash keeps the feet down.
    withTransform({
        rotate(leanDegrees + pose.tiltDegrees, pivot = pivot)
        translate(top = -air * height)
        scale(pose.scaleX, pose.scaleY, pivot = pivot)
    }) {
        // Whole-pixel destination plus a sub-pixel translate, so a slowly approaching walker glides
        // instead of stepping one pixel at a time.
        val left = cx - width / 2f
        val top = bottomY - height
        val ix = floor(left)
        val iy = floor(top)
        translate(left - ix, top - iy) {
            drawImage(
                image = sprite,
                srcSize = IntSize(sprite.width, sprite.height),
                dstOffset = IntOffset(ix.toInt(), iy.toInt()),
                dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                filterQuality = FilterQuality.Medium,
            )
        }
    }
}

/** Placeholder rear view: wheels, body, cabin and two tail lights — replaced by sprites later. */
private fun DrawScope.drawRearCar(cx: Float, bottomY: Float, width: Float, heightFactor: Float, body: Color, roof: Color) {
    val h = width * heightFactor
    drawGroundShadow(cx, bottomY, width, h)
    val wheel = Color(0xFF15121C)
    drawRect(wheel, Offset(cx - width * 0.54f, bottomY - h * 0.22f), Size(width * 0.16f, h * 0.22f))
    drawRect(wheel, Offset(cx + width * 0.38f, bottomY - h * 0.22f), Size(width * 0.16f, h * 0.22f))
    drawRoundRect(body, Offset(cx - width / 2f, bottomY - h * 0.66f), Size(width, h * 0.6f), CornerRadius(width * 0.1f))
    drawRoundRect(roof, Offset(cx - width * 0.37f, bottomY - h), Size(width * 0.74f, h * 0.42f), CornerRadius(width * 0.1f))
    val tail = Color(0xFFFF3B3B)
    drawRect(tail, Offset(cx - width * 0.44f, bottomY - h * 0.5f), Size(width * 0.2f, h * 0.1f))
    drawRect(tail, Offset(cx + width * 0.24f, bottomY - h * 0.5f), Size(width * 0.2f, h * 0.1f))
}

/**
 * Adds the strip between two offsets from the road center (in road half-widths) as one polygon:
 * up the inner edge through the bottom edge, the middle of every strip and the top of the last one,
 * then back down the outer edge.
 */
private fun Path.addRoadBand(strips: RoadStrips, inner: Float, outer: Float) {
    val n = strips.count
    if (n == 0) return
    fun x(i: Int, k: Float) = strips.centerX[i] + k * strips.halfWidth[i]
    moveTo(x(0, inner), strips.yBottom[0])
    for (i in 0 until n) lineTo(x(i, inner), (strips.yTop[i] + strips.yBottom[i]) / 2f)
    lineTo(x(n - 1, inner), strips.yTop[n - 1])
    lineTo(x(n - 1, outer), strips.yTop[n - 1])
    for (i in n - 1 downTo 0) lineTo(x(i, outer), (strips.yTop[i] + strips.yBottom[i]) / 2f)
    lineTo(x(0, outer), strips.yBottom[0])
    close()
}
