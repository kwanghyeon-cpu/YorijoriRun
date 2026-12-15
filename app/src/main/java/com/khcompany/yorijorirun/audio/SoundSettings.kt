package com.khcompany.yorijorirun.audio

import android.content.Context

/**
 * Music and effect volumes (0..1), kept across launches. Both start at 50%, like the web build's sliders
 * (web/js/audio.js), and the settings dialog changes them.
 */
object SoundSettings {
    private const val PREFS_NAME = "yorijori_run_prefs"
    private const val KEY_BGM = "bgm_volume"
    private const val KEY_SFX = "sfx_volume"
    const val DEFAULT_VOLUME = 0.5f

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun bgmVolume(context: Context): Float = prefs(context).getFloat(KEY_BGM, DEFAULT_VOLUME).coerceIn(0f, 1f)

    fun sfxVolume(context: Context): Float = prefs(context).getFloat(KEY_SFX, DEFAULT_VOLUME).coerceIn(0f, 1f)

    fun setBgmVolume(context: Context, volume: Float) {
        prefs(context).edit().putFloat(KEY_BGM, volume.coerceIn(0f, 1f)).apply()
    }

    fun setSfxVolume(context: Context, volume: Float) {
        prefs(context).edit().putFloat(KEY_SFX, volume.coerceIn(0f, 1f)).apply()
    }
}
