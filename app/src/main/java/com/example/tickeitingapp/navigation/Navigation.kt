package com.example.tickeitingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.tickeitingapp.ui.screens.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object AdminDashboard : Screen("admin_dashboard")
    object TaskList : Screen("task_list")
    object TaskDetail : Screen("task_detail/{taskCode}") {
        fun createRoute(taskCode: String) = "task_detail/$taskCode"
    }
    object CreateTask : Screen("create_task/{projectCode}") {
        fun createRoute(projectCode: String) = "create_task/$projectCode"
    }
    object ProjectList : Screen("project_list")
    object ProjectDetail : Screen("project_detail/{projectCode}") {
        fun createRoute(projectCode: String) = "project_detail/$projectCode"
    }
    object CreateProject : Screen("create_project")
    object UsersList : Screen("users_list")
    object CreateUser : Screen("create_user")
    object UserDetail : Screen("user_detail/{userName}") {
        fun createRoute(userName: String) = "user_detail/$userName"
    }
}

fun homeRouteForRole(role: String): String = when (role) {
    "Admin" -> Screen.AdminDashboard.route
    "Manager" -> Screen.ProjectList.route
    else -> Screen.TaskList.route
}

@Composable
fun TaskFlowNavHost(navController: NavHostController) {
    var homeRoute by rememberSaveable { mutableStateOf(Screen.TaskList.route) }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    homeRoute = homeRouteForRole(role)
                    navController.navigate(homeRoute) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.AdminDashboard.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.TaskList.route) {
            TaskListScreen(
                onTaskClick = { taskCode ->
                    navController.navigate(Screen.TaskDetail.createRoute(taskCode))
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(homeRoute) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.TaskDetail.route,
            arguments = listOf(navArgument("taskCode") { type = NavType.StringType })
        ) {
            TaskDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CreateTask.route,
            arguments = listOf(navArgument("projectCode") { type = NavType.StringType })
        ) {
            CreateTaskScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ProjectList.route) {
            ProjectListScreen(
                onProjectClick = { projectCode ->
                    navController.navigate(Screen.ProjectDetail.createRoute(projectCode))
                },
                onCreateProject = { navController.navigate(Screen.CreateProject.route) },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(homeRoute) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(
            route = Screen.ProjectDetail.route,
            arguments = listOf(navArgument("projectCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectCode = backStackEntry.arguments?.getString("projectCode") ?: ""
            ProjectDetailScreen(
                onBack = { navController.popBackStack() },
                onAddTask = { navController.navigate(Screen.CreateTask.createRoute(projectCode)) }
            )
        }

        composable(Screen.CreateProject.route) {
            CreateProjectScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.UsersList.route) {
            UsersListScreen(
                onCreateUser = { navController.navigate(Screen.CreateUser.route) },
                onUserClick = { userName ->
                    navController.navigate(Screen.UserDetail.createRoute(userName))
                },
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(homeRoute) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(Screen.CreateUser.route) {
            CreateUserScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.UserDetail.route,
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) {
            UserDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
