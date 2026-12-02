package com.khcompany.yorijorirun.game

import com.khcompany.yorijorirun.R
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color

enum class GameStatus { READY, RUNNING, GAME_OVER }

enum class GameOverReason { COLLISION, FUEL_EMPTY }

/** Gameplay sound cues the engine fires; the UI layer maps these to actual audio playback. */
enum class SfxEvent { COIN, CRASH, FUEL_EMPTY, LANE_CHANGE, FUEL_LOW_WARNING, NEAR_MISS, POWERUP, SHIELD_HIT }

/** What a pickup does: refuel, a timed invincibility shield, or a timed fuel magnet. */
enum class ItemType { FUEL, SHIELD, MAGNET }

data class CityTheme(
    val id: String,
    /** Localized name (res/values and values-ko strings.xml). */
    @StringRes val nameRes: Int,
    val englishName: String,
    val skyTop: Color,
    val skyBottom: Color,
    val roadColor: Color,
    /** Drawable name (no extension) of the tileable skyline backdrop, e.g. "city_seoul". */
    val spriteName: String = "",
    /**
     * Horizon color of the skyline sprite (the sky gradient colors above are only a fallback and
     * do not match the sprites) — tints the road haze. Mirrors `haze` in the web catalog.js.
     */
    val haze: Color = Color(0xFF8E83B5),
)

data class CarOption(
    val id: String,
    /** Localized name (res/values and values-ko strings.xml). */
    @StringRes val nameRes: Int,
    val englishName: String,
    val bodyColor: Color,
    val roofColor: Color,
    /** Behind-the-car sprite (drawable name, no extension); empty falls back to a placeholder drawing. */
    val rearSpriteName: String = "",
    /** Front view for the character card (drawable name); empty falls back to the rear view. */
    val frontSpriteName: String = "",
    /** What the character screen shows; the engine side is RideTraits.forRide(id) in HighwayEngine.kt. */
    val stats: RideStats = RideStats(3, 3, 3, 0, 0),
)

/**
 * A ride's strengths as the character screen shows them: speed, agility (side-steps) and stamina on a
 * 1..5 scale, plus one strength and one weakness line. Keep in step with RideTraits.forRide and the web
 * CARS table in web/js/catalog.js.
 */
data class RideStats(
    val speed: Int,
    val agility: Int,
    val stamina: Int,
    @StringRes val strength: Int,
    @StringRes val weakness: Int,
)

object GameCatalog {

    val cities = listOf(
        CityTheme(
            id = "seoul",
            nameRes = R.string.city_seoul,
            englishName = "SEOUL",
            skyTop = Color(0xFF2E1A47),
            skyBottom = Color(0xFFFF8C69),
            roadColor = Color(0xFF7A3B2E),
            spriteName = "city_seoul",
            haze = Color(0xFFD39A8E),
        ),
        CityTheme(
            id = "tokyo",
            nameRes = R.string.city_tokyo,
            englishName = "TOKYO",
            skyTop = Color(0xFF05021A),
            skyBottom = Color(0xFF1B0F3D),
            roadColor = Color(0xFF232B45),
            spriteName = "city_tokyo",
            haze = Color(0xFFA3B8DA),
        ),
        CityTheme(
            id = "newyork",
            nameRes = R.string.city_newyork,
            englishName = "NEW YORK",
            skyTop = Color(0xFFFF9A56),
            skyBottom = Color(0xFFFFD56B),
            roadColor = Color(0xFF55606B),
            spriteName = "city_newyork",
            haze = Color(0xFF9DCBE6),
        ),
        CityTheme(
            id = "paris",
            nameRes = R.string.city_paris,
            englishName = "PARIS",
            skyTop = Color(0xFFBFE3FF),
            skyBottom = Color(0xFFF6E7D8),
            roadColor = Color(0xFFA08A68),
            spriteName = "city_paris",
            haze = Color(0xFF2B556B),
        ),
    )

    val cars = listOf(
        CarOption(
            id = "jogging",
            nameRes = R.string.ride_jogging,
            englishName = "JOGGING",
            bodyColor = Color(0xFFE63946),
            roofColor = Color(0xFF1D1D2C),
            rearSpriteName = "car_rear_1",
            frontSpriteName = "car_front_1",
            stats = RideStats(speed = 2, agility = 5, stamina = 4, strength = R.string.ride_jogging_strength, weakness = R.string.ride_jogging_weakness),
        ),
        CarOption(
            id = "bicycle",
            nameRes = R.string.ride_bicycle,
            englishName = "BICYCLE",
            bodyColor = Color(0xFFFFA23C),
            roofColor = Color(0xFF2B2B2B),
            rearSpriteName = "car_rear_2",
            frontSpriteName = "car_front_2",
            stats = RideStats(speed = 5, agility = 2, stamina = 3, strength = R.string.ride_bicycle_strength, weakness = R.string.ride_bicycle_weakness),
        ),
        CarOption(
            id = "inline",
            nameRes = R.string.ride_inline,
            englishName = "INLINE SKATES",
            bodyColor = Color(0xFF3D8BFF),
            roofColor = Color(0xFF1A2340),
            rearSpriteName = "car_rear_3",
            frontSpriteName = "car_front_3",
            stats = RideStats(speed = 3, agility = 3, stamina = 2, strength = R.string.ride_inline_strength, weakness = R.string.ride_inline_weakness),
        ),
        CarOption(
            id = "kickboard",
            nameRes = R.string.ride_kickboard,
            englishName = "KICKBOARD",
            bodyColor = Color(0xFF4CAF50),
            roofColor = Color(0xFF22331F),
            rearSpriteName = "car_rear_4",
            frontSpriteName = "car_front_4",
            stats = RideStats(speed = 3, agility = 3, stamina = 3, strength = R.string.ride_kickboard_strength, weakness = R.string.ride_kickboard_weakness),
        ),
    )

    fun cityById(id: String?): CityTheme = cities.firstOrNull { it.id == id } ?: cities.first()
    fun carById(id: String?): CarOption = cars.firstOrNull { it.id == id } ?: cars.first()
}
