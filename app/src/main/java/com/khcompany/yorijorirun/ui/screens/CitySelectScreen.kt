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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khcompany.yorijorirun.game.CityTheme
import com.khcompany.yorijorirun.game.GameCatalog
import com.khcompany.yorijorirun.ui.components.drawCitySkylineSprite
import com.khcompany.yorijorirun.ui.components.rememberOptionalSprite

@Composable
fun CitySelectScreen(
    selectedCityId: String,
    onSelect: (String) -> Unit,
    onNext: () -> Unit,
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
                itemCount = GameCatalog.cities.size,
                textHeightDp = AdaptiveLayout.CITY_CARD_TEXT_DP * fontScale,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.select_city),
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
                    items(GameCatalog.cities) { city ->
                        CityCard(
                            city = city,
                            selected = city.id == selectedCityId,
                            onClick = { onSelect(city.id) },
                        )
                    }
                }
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .height(52.dp),
                ) {
                    Text(text = stringResource(R.string.next_select_character), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CityCard(city: CityTheme, selected: Boolean, onClick: () -> Unit) {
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
        val sprite = rememberOptionalSprite(city.spriteName)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.3f)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val horizonY = size.height * 0.82f
                if (sprite != null) {
                    drawCitySkylineSprite(
                        sprite = sprite,
                        horizonY = horizonY,
                        parallaxUnits = 0f,
                        pxPerUnit = size.width / 10f,
                    )
                } else {
                    drawRect(brush = Brush.verticalGradient(listOf(city.skyTop, city.skyBottom)))
                }
                drawRect(color = city.roadColor, topLeft = Offset(0f, horizonY), size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.18f))
            }
        }
        val name = stringResource(city.nameRes)
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (!name.equals(city.englishName, ignoreCase = true)) {
            Text(
                text = city.englishName,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
            )
        }
    }
}
