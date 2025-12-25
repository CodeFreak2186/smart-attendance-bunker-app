package com.atb.smartattendance.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.atb.smartattendance.data.repository.AttendanceRepository
import com.atb.smartattendance.ui.screens.analytics.AnalyticsScreen
import com.atb.smartattendance.ui.screens.analytics.AnalyticsViewModel
import com.atb.smartattendance.ui.screens.dashboard.DashboardScreen
import com.atb.smartattendance.ui.screens.dashboard.DashboardViewModel
import com.atb.smartattendance.ui.screens.settings.SettingsScreen
import com.atb.smartattendance.ui.screens.subjects.*
import com.atb.smartattendance.ui.screens.timetable.TimetableScreen
import com.atb.smartattendance.ui.screens.timetable.TimetableViewModel

/**
 * Main navigation graph for the app.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    repository: AttendanceRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        // Dashboard
        composable(Screen.Dashboard.route) {
            val viewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModel.Factory(repository)
            )
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToSubjects = { navController.navigate(Screen.SubjectList.route) },
                onNavigateToAddSubject = { navController.navigate(Screen.AddSubject.route) },
                onNavigateToSubjectDetail = { id -> 
                    navController.navigate(Screen.SubjectDetail.createRoute(id))
                },
                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateToTimetable = { navController.navigate(Screen.Timetable.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        
        // Subject List
        composable(Screen.SubjectList.route) {
            val viewModel: SubjectListViewModel = viewModel(
                factory = SubjectListViewModel.Factory(repository)
            )
            SubjectListScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.SubjectDetail.createRoute(id))
                },
                onNavigateToAdd = { navController.navigate(Screen.AddSubject.route) }
            )
        }
        
        // Subject Detail
        composable(
            route = Screen.SubjectDetail.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getLong("subjectId") ?: return@composable
            val viewModel: SubjectDetailViewModel = viewModel(
                factory = SubjectDetailViewModel.Factory(repository, subjectId)
            )
            SubjectDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditSubject.createRoute(id))
                }
            )
        }
        
        // Add Subject
        composable(Screen.AddSubject.route) {
            val viewModel: AddEditSubjectViewModel = viewModel(
                factory = AddEditSubjectViewModel.Factory(repository)
            )
            AddEditSubjectScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Edit Subject
        composable(
            route = Screen.EditSubject.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getLong("subjectId") ?: return@composable
            val viewModel: AddEditSubjectViewModel = viewModel(
                factory = AddEditSubjectViewModel.Factory(repository, subjectId)
            )
            AddEditSubjectScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Analytics
        composable(Screen.Analytics.route) {
            val viewModel: AnalyticsViewModel = viewModel(
                factory = AnalyticsViewModel.Factory(repository)
            )
            AnalyticsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Timetable
        composable(Screen.Timetable.route) {
            val viewModel: TimetableViewModel = viewModel(
                factory = TimetableViewModel.Factory(repository)
            )
            TimetableScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Settings
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
