package com.team9.fitness.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.team9.fitness.ui.screens.auth.LoginScreen
import com.team9.fitness.ui.screens.auth.RegisterScreen
import com.team9.fitness.ui.screens.home.HomeScreen
import com.team9.fitness.ui.screens.profile.ProfileScreen
import com.team9.fitness.ui.screens.exercise.ExerciseScreen
import com.team9.fitness.ui.screens.diet.DietScreen
import com.team9.fitness.ui.screens.community.CommunityScreen

@Composable
fun FitnessNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToHome = { navController.navigate("home") }
            )
        }
        
        composable("register") {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate("home") }
            )
        }
        
        composable("home") {
            HomeScreen(
                onNavigateToExercise = { navController.navigate("exercise") },
                onNavigateToDiet = { navController.navigate("diet") },
                onNavigateToCommunity = { navController.navigate("community") },
                onNavigateToProfile = { navController.navigate("profile") }
            )
        }
        
        composable("exercise") {
            ExerciseScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("diet") {
            DietScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("community") {
            CommunityScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("profile") {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
