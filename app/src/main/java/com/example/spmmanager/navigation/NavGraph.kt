package com.example.spmmanager.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.spmmanager.ui.screen.*

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object ProjectList : Screen("project_list")
    object CreateProject : Screen("create_project")
    object AIChat : Screen("ai_chat")
    object Calculations : Screen("calculations")
    data class CalculationsWithProject(val projectId: Long = 0L) : Screen("calculations/{projectId}") {
        fun createRoute(projectId: Long) = "calculations/$projectId"
    }
    data class TaskDetail(val taskId: Long = 0L, val projectId: Long = 0L) : Screen("task_detail/{taskId}/{projectId}") {
        fun createRoute(taskId: Long, projectId: Long) = "task_detail/$taskId/$projectId"
    }
    data class ProjectDetail(val projectId: Long = 0L) : Screen("project_detail/{projectId}") {
        fun createRoute(projectId: Long) = "project_detail/$projectId"
    }
    data class TaskList(val projectId: Long = 0L) : Screen("task_list/{projectId}") {
        fun createRoute(projectId: Long) = "task_list/$projectId"
    }
    data class RiskList(val projectId: Long = 0L) : Screen("risk_list/{projectId}") {
        fun createRoute(projectId: Long) = "risk_list/$projectId"
    }
    data class ProcurementList(val projectId: Long = 0L) : Screen("procurement_list/{projectId}") {
        fun createRoute(projectId: Long) = "procurement_list/$projectId"
    }
    data class TeamMemberList(val projectId: Long = 0L) : Screen("team_member_list/{projectId}") {
        fun createRoute(projectId: Long) = "team_member_list/$projectId"
    }
    data class CommunicationLogList(val projectId: Long = 0L) : Screen("communication_log_list/{projectId}") {
        fun createRoute(projectId: Long) = "communication_log_list/$projectId"
    }
    data class QualityChecklistList(val projectId: Long = 0L) : Screen("quality_checklist_list/{projectId}") {
        fun createRoute(projectId: Long) = "quality_checklist_list/$projectId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToMain = {
                    navController.navigate(Screen.ProjectList.route) {
                        popUpTo(Screen.Splash.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        
        composable(Screen.ProjectList.route) {
            ProjectListScreen(
                onNavigateToCreateProject = {
                    navController.navigate(Screen.CreateProject.route)
                },
                onNavigateToProjectDetail = { projectId ->
                    navController.navigate(Screen.ProjectDetail().createRoute(projectId))
                }
            )
        }

        composable(Screen.CreateProject.route) {
            CreateProjectScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AIChat.route) {
            AIChatScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Calculations.route) {
            CalculationsScreen(
                onNavigateBack = { navController.popBackStack() },
                initialProjectId = 0L
            )
        }
        
        composable(Screen.CalculationsWithProject().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            CalculationsScreen(
                onNavigateBack = { navController.popBackStack() },
                initialProjectId = projectId
            )
        }

        composable(Screen.TaskDetail().route) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")?.toLongOrNull() ?: 0L
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            TaskDetailScreen(
                taskId = taskId,
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCalculations = {
                    navController.navigate(Screen.CalculationsWithProject().createRoute(projectId))
                }
            )
        }

        composable(Screen.ProjectDetail().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            ProjectDetailScreen(
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToTaskList = {
                    navController.navigate(Screen.TaskList().createRoute(projectId))
                },
                onNavigateToRiskList = {
                    navController.navigate(Screen.RiskList().createRoute(projectId))
                },
                onNavigateToProcurementList = {
                    navController.navigate(Screen.ProcurementList().createRoute(projectId))
                },
                onNavigateToTeamMemberList = {
                    navController.navigate(Screen.TeamMemberList().createRoute(projectId))
                },
                onNavigateToCommunicationLogList = {
                    navController.navigate(Screen.CommunicationLogList().createRoute(projectId))
                },
                onNavigateToQualityChecklistList = {
                    navController.navigate(Screen.QualityChecklistList().createRoute(projectId))
                }
            )
        }

        composable(Screen.TaskList().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            TaskListScreen(
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToTaskDetail = { taskId ->
                    navController.navigate(Screen.TaskDetail().createRoute(taskId, projectId))
                },
                onNavigateToCalculations = {
                    navController.navigate(Screen.Calculations.route)
                }
            )
        }

        composable(Screen.RiskList().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            RiskListScreen(
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.ProcurementList().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            ProcurementListScreen(
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.TeamMemberList().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            TeamMemberListScreen(
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CommunicationLogList().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            CommunicationLogListScreen(
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.QualityChecklistList().route) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            QualityChecklistListScreen(
                projectId = projectId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

