package com.khcompany.yorijorirun

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.khcompany.yorijorirun.ads.AdManager
import com.khcompany.yorijorirun.game.BoardKind
import com.khcompany.yorijorirun.game.GameCatalog
import com.khcompany.yorijorirun.game.GameSessionViewModel
import com.khcompany.yorijorirun.ui.screens.CarSelectScreen
import com.khcompany.yorijorirun.ui.screens.CitySelectScreen
import com.khcompany.yorijorirun.ui.screens.HighwayScreen
import com.khcompany.yorijorirun.ui.screens.HomeScreen
import com.khcompany.yorijorirun.ui.screens.LeaderboardScreen

private object Routes {
    const val HOME = "home"
    const val CITIES = "cities"
    const val CARS = "cars"
    const val GAME = "game"
    const val LEADERBOARD = "leaderboard"
}

@Composable
fun YorijoriRunApp(adManager: AdManager, modifier: Modifier = Modifier) {
    val navController: NavHostController = rememberNavController()
    val session: GameSessionViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME, modifier = modifier) {
        composable(Routes.HOME) {
            val today = session.todaysChallenge()
            LaunchedEffect(Unit) { session.refreshGoals() }
            HomeScreen(
                goals = session.goals,
                savedRideId = if (session.hasSavedRide) session.selectedCarId else null,
                rideBests = session.rideBests,
                highScore = session.highScore,
                daily = today,
                dailyBest = session.dailyBest(today.dayKey),
                // First time: pick a city and character. After that PLAY starts with the saved ones.
                onPlay = {
                    session.startNormal()
                    navController.navigate(if (session.hasSavedRide) Routes.GAME else Routes.CITIES)
                },
                onChangeRide = if (session.hasSavedRide) {
                    {
                        session.startNormal()
                        navController.navigate(Routes.CITIES)
                    }
                } else {
                    null
                },
                onDaily = {
                    session.startDaily()
                    navController.navigate(Routes.GAME)
                },
            )
        }
        composable(Routes.CITIES) {
            CitySelectScreen(
                selectedCityId = session.selectedCityId,
                onSelect = { session.selectedCityId = it },
                onNext = { navController.navigate(Routes.CARS) },
            )
        }
        composable(Routes.CARS) {
            CarSelectScreen(
                selectedCarId = session.selectedCarId,
                rideBests = session.rideBests,
                onSelect = { session.selectedCarId = it },
                onStart = {
                    session.saveRide()
                    navController.navigate(Routes.GAME)
                },
            )
        }
        composable(Routes.GAME) {
            val daily = session.daily
            HighwayScreen(
                city = GameCatalog.cityById(daily?.cityId ?: session.selectedCityId),
                car = GameCatalog.carById(daily?.rideId ?: session.selectedCarId),
                daily = daily,
                highScore = if (daily != null) session.dailyBest(daily.dayKey) else session.highScore,
                rideBest = if (daily != null) null else session.rideBests[session.selectedCarId] ?: 0,
                onRunStarted = { session.onRunStarted() },
                runIsRegistered = { session.runIsRegistered },
                boards = session.boardsForCurrentRun(),
                playsToday = session.playsToday,
                adManager = adManager,
                onScoreFinal = { session.reportScore(it) },
                onGameOverAndShouldShowInterstitial = { session.onGameOverAndShouldShowInterstitial() },
                onRecordRun = { score, seconds, nearMisses, water -> session.recordRun(score, seconds, nearMisses, water) },
                goals = session.goals,
                goalJustDone = session.goalJustDone,
                leaderboardRepository = session.leaderboardRepository,
                onSubmitScore = { name, boards, onFailed ->
                    session.submitToLeaderboard(
                        name,
                        boards,
                        onDone = { navController.navigate(Routes.LEADERBOARD) },
                        onFailed = onFailed,
                    )
                },
                onViewLeaderboard = {
                    session.clearJustSubmitted()
                    navController.navigate(Routes.LEADERBOARD)
                },
                onExit = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(
                repository = session.leaderboardRepository,
                initialKind = if (session.daily != null) BoardKind.DAILY else BoardKind.ALL_TIME,
                highlightName = session.justSubmittedName,
                highlightScore = session.lastRunScore,
                myBest = { session.myBest(it) },
                onHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
    }
}
