package com.khcompany.yorijorirun.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.khcompany.yorijorirun.MainActivity
import com.khcompany.yorijorirun.R
import com.khcompany.yorijorirun.game.DailyChallenge
import com.khcompany.yorijorirun.game.DailyPrefs
import com.khcompany.yorijorirun.game.GameCatalog
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * The daily challenge reminder: off unless the player turns it on (home → settings). Once a day around
 * [REMIND_HOUR]:00 local time it says what today's challenge is, unless the player already ran it today.
 * A plain inexact repeating alarm (no exact-alarm or boot permission): the app schedules it again every
 * time it starts, so after a phone restart it comes back once the game is opened.
 */
object DailyReminder {
    const val REMIND_HOUR = 19
    private const val KEY_ENABLED = "daily_reminder"
    private const val CHANNEL_ID = "daily_challenge"
    private const val NOTIFICATION_ID = 1001
    private const val REQUEST_CODE = 7

    /** Same keys GameSessionViewModel keeps today's challenge best under. */
    private const val KEY_DAILY_DAY = "daily_day"
    private const val KEY_DAILY_BEST = "daily_best"

    fun isEnabled(context: Context): Boolean = DailyPrefs.prefs(context).getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        DailyPrefs.prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) schedule(context) else cancel(context)
    }

    /** Call when the app starts: puts the alarm back if the reminder is on (alarms don't survive a restart). */
    fun restore(context: Context) {
        if (isEnabled(context)) schedule(context)
    }

    /** Android 13+ needs the notification permission; older versions always may post. */
    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** The next [hour]:00 in [zone] strictly after [nowMillis]. */
    fun nextReminderAt(nowMillis: Long, zone: ZoneId, hour: Int = REMIND_HOUR): Long {
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zone)
        var at = now.with(LocalTime.of(hour, 0))
        if (!at.isAfter(now)) at = at.plusDays(1)
        return at.toInstant().toEpochMilli()
    }

    /** True when the reminder has something to say: the player hasn't run [dayKey]'s challenge yet. */
    fun shouldRemind(playedDayKey: String?, playedBest: Int, dayKey: String): Boolean =
        !(playedDayKey == dayKey && playedBest > 0)

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, DailyReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun schedule(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        alarms.setInexactRepeating(
            AlarmManager.RTC,
            nextReminderAt(System.currentTimeMillis(), ZoneId.systemDefault()),
            AlarmManager.INTERVAL_DAY,
            pendingIntent(context),
        )
    }

    private fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    internal fun notifyIfDue(context: Context) {
        if (!isEnabled(context) || !canPost(context)) return
        val prefs = DailyPrefs.prefs(context)
        val today = DailyChallenge.today()
        if (!shouldRemind(prefs.getString(KEY_DAILY_DAY, null), prefs.getInt(KEY_DAILY_BEST, 0), today.dayKey)) return

        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = context.getString(R.string.reminder_channel_description)
            },
        )
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val city = context.getString(GameCatalog.cityById(today.cityId).nameRes)
        val ride = context.getString(GameCatalog.carById(today.rideId).nameRes)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_daily)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(context.getString(R.string.reminder_text, city, ride))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // The permission was taken away between the check and the post: nothing to show.
        }
    }
}

/** Fired by the daily alarm (not exported: only this app's own PendingIntent reaches it). */
class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        DailyReminder.notifyIfDue(context)
    }
}
