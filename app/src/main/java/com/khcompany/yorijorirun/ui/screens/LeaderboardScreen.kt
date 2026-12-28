package com.khcompany.yorijorirun.ui.screens

import com.khcompany.yorijorirun.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import com.khcompany.yorijorirun.ui.AdaptiveLayout
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khcompany.yorijorirun.game.Board
import com.khcompany.yorijorirun.game.BoardKind
import com.khcompany.yorijorirun.game.BoardRank
import com.khcompany.yorijorirun.game.LeaderboardRules
import com.khcompany.yorijorirun.game.DailyChallenge
import com.khcompany.yorijorirun.game.GameCatalog
import com.khcompany.yorijorirun.game.LeaderboardEntry
import com.khcompany.yorijorirun.game.LeaderboardRepository
import com.khcompany.yorijorirun.game.NetworkErrorKind
import com.khcompany.yorijorirun.game.classifyNetworkError
import com.khcompany.yorijorirun.game.messageRes
import com.khcompany.yorijorirun.ui.components.rememberOptionalSprite

/**
 * TOP 10 with three tabs: all time, this week, and today's challenge. Each row shows the character the
 * run was played with (entries from app 1.1.1 and older have none).
 */
@Composable
fun LeaderboardScreen(
    repository: LeaderboardRepository,
    initialKind: BoardKind,
    highlightName: String?,
    highlightScore: Int?,
    /** The player's best on a board on this device (0 = none), for the rank line outside the TOP 10. */
    myBest: (Board) -> Int,
    onHome: () -> Unit,
) {
    var kind by rememberSaveable { mutableStateOf(initialKind) }
    val today = remember { DailyChallenge.today() }
    val board = when (kind) {
        BoardKind.ALL_TIME -> Board.ALL_TIME
        BoardKind.WEEKLY -> Board.weekly()
        BoardKind.DAILY -> Board.daily(today.dayKey)
    }

    var entries by remember(board) { mutableStateOf<List<LeaderboardEntry>?>(null) }
    var loadError by remember(board) { mutableStateOf<NetworkErrorKind?>(null) }
    var attempt by remember(board) { mutableIntStateOf(0) }
    val best = myBest(board)
    var myRank by remember(board) { mutableStateOf<BoardRank?>(null) }
    LaunchedEffect(board, attempt) {
        entries = null
        loadError = null
        myRank = null
        val top = try {
            repository.fetchTopScores(board, LeaderboardRules.TOP)
        } catch (e: Exception) {
            android.util.Log.e("Leaderboard", "fetchTopScores failed", e)
            loadError = classifyNetworkError(e)
            emptyList()
        }
        entries = top
        // Outside the TOP 10: where the player's best on this board stands ("#57 · top 12%").
        if (LeaderboardRules.showsMyRank(top, best)) {
            myRank = try {
                repository.rankOf(board, best)
            } catch (e: Exception) {
                android.util.Log.w("Leaderboard", "rankOf failed", e)
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Tablets: the board stops growing at a readable width, in the middle (phones are narrower).
            .wrapContentWidth()
            .widthIn(max = AdaptiveLayout.CONTENT_MAX_WIDTH_DP.dp)
            .fillMaxWidth()
            .padding(20.dp),
    ) {
        Text(
            text = "TOP 10",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        val tabs = listOf(
            BoardKind.ALL_TIME to stringResource(R.string.tab_all_time),
            BoardKind.WEEKLY to stringResource(R.string.tab_weekly),
            BoardKind.DAILY to stringResource(R.string.daily_challenge),
        )
        SecondaryTabRow(
            selectedTabIndex = tabs.indexOfFirst { it.first == kind },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp),
        ) {
            for ((tabKind, label) in tabs) {
                Tab(
                    selected = tabKind == kind,
                    onClick = { kind = tabKind },
                    text = { Text(label, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    unselectedContentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                )
            }
        }
        Text(
            text = when (kind) {
                BoardKind.ALL_TIME -> stringResource(R.string.leaderboard_title)
                BoardKind.WEEKLY -> stringResource(R.string.weekly_subtitle)
                BoardKind.DAILY -> stringResource(
                    R.string.daily_board_subtitle,
                    stringResource(GameCatalog.cityById(today.cityId).nameRes),
                    stringResource(GameCatalog.carById(today.rideId).nameRes),
                )
            },
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
        )
        val currentEntries = entries
        if (currentEntries == null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.loading),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                )
            }
        } else if (currentEntries.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val error = loadError
                if (error != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.leaderboard_failed_title) + "\n" + stringResource(error.messageRes()),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                        )
                        OutlinedButton(onClick = { attempt += 1 }, modifier = Modifier.padding(top = 16.dp)) {
                            Text(text = stringResource(R.string.retry), fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.leaderboard_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(currentEntries.size) { index ->
                    val entry = currentEntries[index]
                    val isHighlighted = kind == initialKind && highlightName != null &&
                        entry.name == highlightName &&
                        entry.score == highlightScore
                    LeaderboardRow(rank = index + 1, entry = entry, highlighted = isHighlighted)
                }
            }
        }

        myRank?.let { rank ->
            Text(
                text = if (rank.capped) {
                    stringResource(R.string.my_rank_capped, best, LeaderboardRules.RANK_COUNT_CAP)
                } else {
                    val percent = LeaderboardRules.topPercent(rank)
                    if (percent != null) {
                        stringResource(R.string.my_rank, best, rank.rank, percent)
                    } else {
                        stringResource(R.string.my_rank_no_percent, best, rank.rank)
                    }
                },
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }

        // KH Company's sibling apps (Lane Dash for this game), below the scores.
        RelatedAppsCard(apps = rememberRelatedApps(), modifier = Modifier.padding(top = 12.dp))

        Button(
            onClick = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(52.dp),
        ) {
            Text(text = stringResource(R.string.go_home), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LeaderboardRow(rank: Int, entry: LeaderboardEntry, highlighted: Boolean) {
    val medalColor = when (rank) {
        1 -> Color(0xFFFFD166)
        2 -> Color(0xFFC9CDD6)
        3 -> Color(0xFFCC8A4D)
        else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    }
    val ride = entry.ride?.let { id -> GameCatalog.cars.firstOrNull { it.id == id } }
    val rideName = ride?.let { stringResource(it.nameRes) }
    // One spoken line per row instead of four fragments.
    val description = if (rideName != null) {
        stringResource(R.string.leaderboard_row_ride, rank, entry.name, rideName, entry.score)
    } else {
        stringResource(R.string.leaderboard_row, rank, entry.name, entry.score)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
            )
            .clearAndSetSemantics { contentDescription = description }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = "#$rank",
            style = MaterialTheme.typography.titleLarge,
            color = medalColor,
            modifier = Modifier.padding(end = 12.dp),
        )
        RideFace(spriteName = ride?.frontSpriteName.orEmpty())
        Text(
            text = entry.name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = 10.dp),
        )
        Text(
            text = entry.score.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** The character's face (top of its front view) in a small circle; an empty circle for older entries. */
@Composable
private fun RideFace(spriteName: String) {
    val sprite = if (spriteName.isNotEmpty()) rememberOptionalSprite(spriteName) else null
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (sprite != null) {
            Image(
                bitmap = sprite,
                contentDescription = null, // the row's description names the character
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
