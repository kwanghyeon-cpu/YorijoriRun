package com.khcompany.yorijorirun.ui.screens

import com.khcompany.yorijorirun.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import com.khcompany.yorijorirun.ui.AdaptiveLayout
import com.khcompany.yorijorirun.ui.components.CenteredContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.khcompany.yorijorirun.game.CarOption
import com.khcompany.yorijorirun.game.GameCatalog
import com.khcompany.yorijorirun.ui.components.rememberOptionalSprite

@Composable
fun CarSelectScreen(
    selectedCarId: String,
    /** Best normal run per character (0 = none yet). */
    rideBests: Map<String, Int>,
    onSelect: (String) -> Unit,
    onStart: () -> Unit,
) {
    // Two columns on phones; tablets and other wide windows get more, up to one row, and the content stops
    // growing at a readable width in the middle (see AdaptiveLayout).
    CenteredContent(background = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val fontScale = LocalDensity.current.fontScale
            val largeWidth = AdaptiveLayout.isLargeWidth(maxWidth.value)
            val columns = AdaptiveLayout.gridColumns(
                availableWidthDp = maxWidth.value - 32f,
                availableHeightDp = maxHeight.value - AdaptiveLayout.PICKER_CHROME_DP * fontScale,
                itemCount = GameCatalog.cars.size,
                textHeightDp = AdaptiveLayout.CAR_CARD_TEXT_DP * fontScale,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.select_character),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .semantics { heading() }
                        .padding(bottom = 10.dp),
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    // Tablets: cards that don't fill the height sit in the middle of it (phones keep them at the top).
                    verticalArrangement = Arrangement.spacedBy(
                        12.dp,
                        if (largeWidth) Alignment.CenterVertically else Alignment.Top,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .selectableGroup(),
                ) {
                    items(GameCatalog.cars) { car ->
                        CarCard(
                            car = car,
                            best = rideBests[car.id] ?: 0,
                            selected = car.id == selectedCarId,
                            onClick = { onSelect(car.id) },
                        )
                    }
                }
                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .height(52.dp),
                ) {
                    Text(text = stringResource(R.string.start_game), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CarCard(car: CarOption, best: Int, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp),
            )
            // A radio choice for TalkBack: reads the name and "selected" / "not selected".
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(8.dp),
    ) {
        // The card shows the face (front view) where there is one; the game itself only ever sees backs.
        val sprite = rememberOptionalSprite(car.frontSpriteName.ifEmpty { car.rearSpriteName })
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.3f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.background),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (sprite != null) {
                    // The rear view, bottom-anchored, scaled to fit the card.
                    val boxH = size.height * 0.8f
                    val aspect = sprite.width.toFloat() / sprite.height.toFloat()
                    val drawH = if (boxH * aspect > size.width * 0.8f) size.width * 0.8f / aspect else boxH
                    val drawW = drawH * aspect
                    drawImage(
                        image = sprite,
                        dstOffset = IntOffset(((size.width - drawW) / 2f).toInt(), (size.height * 0.92f - drawH).toInt()),
                        dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1)),
                    )
                } else {
                    drawRect(car.bodyColor, Offset(size.width * 0.3f, size.height * 0.4f), Size(size.width * 0.4f, size.height * 0.45f))
                }
            }
        }
        val name = stringResource(car.nameRes)
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (!name.equals(car.englishName, ignoreCase = true)) {
            Text(
                text = car.englishName,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
            )
        }
        // Strengths and weaknesses (the engine side is RideTraits.forRide).
        Column(modifier = Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            StatRow(stringResource(R.string.stat_speed), car.stats.speed)
            StatRow(stringResource(R.string.stat_agility), car.stats.agility)
            StatRow(stringResource(R.string.stat_stamina), car.stats.stamina)
        }
        Text(
            text = "+ " + stringResource(car.stats.strength),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
            color = StrengthColor,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "− " + stringResource(car.stats.weakness),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
            color = WeaknessColor,
        )
        if (best > 0) {
            Text(
                text = stringResource(R.string.ride_best, best),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

private val StrengthColor = Color(0xFF7BD88F)
private val WeaknessColor = Color(0xFFFF9F68)

/** One 1..5 stat as a label and five pips; TalkBack reads it as "Speed 3 of 5". */
@Composable
private fun StatRow(label: String, value: Int) {
    val description = stringResource(R.string.stat_value_desc, label, value)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = description },
    ) {
        // The label takes the room it needs (longer words, larger font settings); the pips follow it.
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            modifier = Modifier
                .weight(1f)
                .padding(end = 4.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(5) { i ->
                Box(
                    modifier = Modifier
                        .size(width = 12.dp, height = 6.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (i < value) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                        ),
                )
            }
        }
    }
}
