package com.khcompany.yorijorirun.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import com.khcompany.yorijorirun.reminder.DailyReminder
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.khcompany.yorijorirun.R
import com.khcompany.yorijorirun.audio.SoundSettings
import com.khcompany.yorijorirun.ui.components.GameIcon
import kotlin.math.roundToInt

/**
 * Music and effect volume sliders (like the web build's settings panel). Values are saved as they change;
 * [onBgmChange] / [onSfxChange] let a playing game apply them at once.
 */
@Composable
fun SoundSettingsDialog(
    onDismiss: () -> Unit,
    /** Home only: also shows the daily challenge reminder switch (DailyReminder). */
    showReminder: Boolean = false,
    onBgmChange: (Float) -> Unit = {},
    onSfxChange: (Float) -> Unit = {},
) {
    val context = LocalContext.current
    var bgm by remember { mutableFloatStateOf(SoundSettings.bgmVolume(context)) }
    var sfx by remember { mutableFloatStateOf(SoundSettings.sfxVolume(context)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            ButtonLabel(GameIcon.SPEAKER, stringResource(R.string.sound_settings), MaterialTheme.colorScheme.secondary)
        },
        text = {
            Column {
                VolumeRow(stringResource(R.string.bgm), bgm) {
                    bgm = it
                    SoundSettings.setBgmVolume(context, it)
                    onBgmChange(it)
                }
                VolumeRow(stringResource(R.string.sfx), sfx) {
                    sfx = it
                    SoundSettings.setSfxVolume(context, it)
                    onSfxChange(it)
                }
                if (showReminder) ReminderRow()
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close), fontWeight = FontWeight.Bold)
            }
        },
    )
}

/**
 * The daily challenge reminder switch (off by default). Turning it on asks for the notification permission
 * on Android 13+; if the player says no, it stays off and says where to turn notifications on.
 */
@Composable
private fun ReminderRow() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(DailyReminder.isEnabled(context) && DailyReminder.canPost(context)) }
    var denied by remember { mutableStateOf(false) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        enabled = granted
        DailyReminder.setEnabled(context, granted)
    }
    val onChange: (Boolean) -> Unit = { on ->
        denied = false
        if (on && !DailyReminder.canPost(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            enabled = on
            DailyReminder.setEnabled(context, on)
        }
    }
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.toggleable(value = enabled, role = Role.Switch, onValueChange = onChange),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ButtonLabel(GameIcon.BELL, stringResource(R.string.reminder_setting), MaterialTheme.colorScheme.onSurface)
                Text(
                    text = stringResource(R.string.reminder_setting_hint),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
            Switch(checked = enabled, onCheckedChange = null, modifier = Modifier.padding(start = 8.dp))
        }
        if (denied) {
            Text(
                text = stringResource(R.string.reminder_denied),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun VolumeRow(label: String, value: Float, onChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Text("${(value * 100).roundToInt()}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), modifier = Modifier.width(36.dp))
        }
        Slider(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}
