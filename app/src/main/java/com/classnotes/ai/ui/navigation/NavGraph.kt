package com.classnotes.ai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.classnotes.ai.ui.screens.history.HistoryScreen
import com.classnotes.ai.ui.screens.home.HomeScreen
import com.classnotes.ai.ui.screens.profile.ProfileScreen
import com.classnotes.ai.ui.screens.recording.RecordingScreen
import com.classnotes.ai.ui.screens.settings.SettingsScreen
import com.classnotes.ai.ui.screens.summary.SummaryScreen

object Routes {
    const val HOME = "home"
    const val PROFILE = "profile/{profileId}"
    const val NEW_PROFILE = "new_profile"
    const val RECORDING = "recording/{subjectId}"
    const val SUMMARY = "summary/{recordingId}"
    const val SETTINGS = "settings"
    const val HISTORY = "history"

    fun profile(profileId: Long) = "profile/$profileId"
    fun recording(subjectId: Long) = "recording/$subjectId"
    fun summary(recordingId: Long) = "summary/$recordingId"
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onCreateProfile = {
                    navController.navigate(Routes.NEW_PROFILE)
                },
                onEditProfile = { id ->
                    navController.navigate(Routes.profile(id))
                },
                onStartRecording = { subjectId ->
                    navController.navigate(Routes.recording(subjectId))
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
                onOpenHistory = {
                    navController.navigate(Routes.HISTORY)
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onOpenRecording = { recordingId ->
                    navController.navigate(Routes.summary(recordingId))
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.NEW_PROFILE) {
            ProfileScreen(
                profileId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.PROFILE,
            arguments = listOf(navArgument("profileId") { type = NavType.LongType })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getLong("profileId") ?: 0L
            ProfileScreen(
                profileId = profileId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.RECORDING,
            arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getLong("subjectId") ?: 0L
            RecordingScreen(
                subjectId = subjectId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSummary = { recordingId ->
                    navController.navigate(Routes.summary(recordingId))
                }
            )
        }

        composable(
            route = Routes.SUMMARY,
            arguments = listOf(navArgument("recordingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val recordingId = backStackEntry.arguments?.getLong("recordingId") ?: 0L
            SummaryScreen(
                recordingId = recordingId,
                onNavigateBack = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
    }
}
