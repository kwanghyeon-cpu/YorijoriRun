package com.khcompany.yorijorirun.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.khcompany.yorijorirun.R
import com.khcompany.yorijorirun.game.CarOption
import com.khcompany.yorijorirun.game.CityTheme
import com.khcompany.yorijorirun.game.DailyChallenge
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What the score card shows. [daily] marks a daily-challenge run. */
data class ShareCardInfo(
    val score: Int,
    val best: Int,
    val city: CityTheme,
    val car: CarOption,
    val daily: DailyChallenge?,
)

private const val CARD_W = 1080
private const val CARD_H = 1350

/**
 * Shares the run as an image card (title logo, score, character, city) plus the usual text with the web
 * and Google Play links; falls back to text only if the image can't be made. Mirrors shareScoreCard in
 * web/js/share-card.js.
 */
internal suspend fun shareScoreCard(context: Context, info: ShareCardInfo) {
    val cityName = context.getString(info.city.nameRes)
    val text = if (info.daily != null) {
        context.getString(R.string.share_text_daily, info.score, cityName, DAILY_PLAY_URL, STORE_URL)
    } else {
        context.getString(R.string.share_text, info.score, cityName, info.best, WEB_PLAY_URL, STORE_URL)
    }
    val file = withContext(Dispatchers.IO) {
        runCatching { writeCard(context, info) }
            .onFailure { Log.e("ShareCard", "card image failed", it) }
            .getOrNull()
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, text)
        if (file != null) {
            val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
        }
    }
    context.startActivity(
        Intent.createChooser(send, context.getString(R.string.share_title)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

private fun writeCard(context: Context, info: ShareCardInfo): File {
    val bitmap = drawCard(context, info)
    val dir = File(context.cacheDir, "share").apply { mkdirs() }
    val file = File(dir, "yorijori_run_score.png")
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
    return file
}

private fun decodeDrawable(context: Context, name: String): Bitmap? {
    val id = context.resources.getIdentifier(name, "drawable", context.packageName)
    if (id == 0) return null
    return runCatching { BitmapFactory.decodeResource(context.resources, id) }.getOrNull()
}

private fun drawCard(context: Context, info: ShareCardInfo): Bitmap {
    val bitmap = Bitmap.createBitmap(CARD_W, CARD_H, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val res = context.resources
    val black = ResourcesCompat.getFont(context, R.font.pretendard_black) ?: Typeface.DEFAULT_BOLD
    val bold = ResourcesCompat.getFont(context, R.font.pretendard_bold) ?: Typeface.DEFAULT_BOLD
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    // Backdrop: the title scene (city skyline and the four riders), darkened so the text reads.
    canvas.drawColor(0xFF120B22.toInt())
    decodeDrawable(context, "home_portrait")?.let { scene ->
        val srcH = scene.width * CARD_H / CARD_W
        val top = ((scene.height - srcH) * 0.2f).toInt().coerceAtLeast(0)
        canvas.drawBitmap(scene, Rect(0, top, scene.width, top + srcH), Rect(0, 0, CARD_W, CARD_H), paint)
        scene.recycle()
    }
    paint.shader = LinearGradient(
        0f, 0f, 0f, CARD_H.toFloat(),
        intArrayOf(0xCC120B22.toInt(), 0x66120B22, 0xCC120B22.toInt(), 0xE6120B22.toInt()),
        floatArrayOf(0f, 0.45f, 0.7f, 1f),
        Shader.TileMode.CLAMP,
    )
    canvas.drawRect(0f, 0f, CARD_W.toFloat(), CARD_H.toFloat(), paint)
    paint.shader = null

    // Logo (localized drawable).
    BitmapFactory.decodeResource(res, R.drawable.title_logo)?.let { logo ->
        val w = 760f
        val h = w * logo.height / logo.width
        canvas.drawBitmap(logo, null, RectF((CARD_W - w) / 2f, 70f, (CARD_W + w) / 2f, 70f + h), paint)
        logo.recycle()
    }

    val center = CARD_W / 2f
    paint.textAlign = Paint.Align.CENTER

    // Mode line: the daily challenge, or the city.
    val cityName = context.getString(info.city.nameRes)
    val rideName = context.getString(info.car.nameRes)
    paint.typeface = bold
    paint.textSize = 46f
    paint.color = 0xFFFFD166.toInt()
    val modeLine = if (info.daily != null) context.getString(R.string.daily_challenge) else cityName
    canvas.drawText(modeLine, center, 440f, paint)

    // The score.
    paint.typeface = black
    paint.textSize = 54f
    paint.color = 0xCCFFFFFF.toInt()
    canvas.drawText("SCORE", center, 530f, paint)
    paint.textSize = 210f
    paint.color = 0xFFFFFFFF.toInt()
    paint.setShadowLayer(18f, 0f, 8f, 0xAA000000.toInt())
    canvas.drawText("%,d".format(info.score), center, 730f, paint)
    paint.clearShadowLayer()

    // The character, standing on a soft glow, with its name and the city.
    decodeDrawable(context, info.car.frontSpriteName.ifEmpty { info.car.rearSpriteName })?.let { rider ->
        val h = 400f
        val w = h * rider.width / rider.height
        val bottom = 1170f
        paint.shader = android.graphics.RadialGradient(
            center, bottom - 10f, 220f,
            intArrayOf(0x88FFD166.toInt(), 0x00FFD166),
            null, Shader.TileMode.CLAMP,
        )
        canvas.drawOval(RectF(center - 220f, bottom - 60f, center + 220f, bottom + 40f), paint)
        paint.shader = null
        canvas.drawBitmap(rider, null, RectF(center - w / 2f, bottom - h, center + w / 2f, bottom), paint)
        rider.recycle()
    }
    paint.typeface = bold
    paint.textSize = 42f
    paint.color = 0xFFFFFFFF.toInt()
    canvas.drawText("$rideName · $cityName", center, 1225f, paint)

    // Footer: where to get it (the share text carries the actual links).
    paint.color = 0x99000000.toInt()
    canvas.drawRect(0f, 1262f, CARD_W.toFloat(), CARD_H.toFloat(), paint)
    paint.color = 0xFFFFFFFF.toInt()
    paint.textSize = 34f
    canvas.drawText(context.getString(R.string.share_card_footer), center, 1306f, paint)
    paint.typeface = bold
    paint.textSize = 28f
    paint.color = 0xFFFFD166.toInt()
    canvas.drawText("khcompany.app/YorijoriRun/web", center, 1340f, paint)
    return bitmap
}
