package com.example.dhis2patientapp.navigations

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dhis2patientapp.ui_part.HomeScreen
import com.example.dhis2patientapp.ui_part.LoginScreen
import com.example.dhis2patientapp.ui_part.MetadataScreen
import com.example.dhis2patientapp.ui_part.ProgramDetailsScreen
import com.example.dhis2patientapp.ui_part.ProgramsScreen
import com.example.dhis2patientapp.ui_part.RegisterClientScreen
import com.example.dhis2patientapp.ui_part.RegisteredClientsScreen
import com.example.dhis2patientapp.ui_part.SplashScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController, startDestination = "splash"
    ) {

        composable("splash") {

            SplashScreen(

                onNavigateToHome = {

                    navController.navigate("programs") {
                        popUpTo("splash") {
                            inclusive = true
                        }
                    }

                },

                onNavigateToLogin = {

                    navController.navigate("login") {
                        popUpTo("splash") {
                            inclusive = true
                        }
                    }

                }

            )

        }
        composable("registrations/{programId}") { backStackEntry ->
            Log.d(
                "Navigation00",
                "REGISTRATIONS DESTINATION REACHED"
            )

            val programId =
                backStackEntry.arguments
                    ?.getString("programId")
                    ?: return@composable

            RegisteredClientsScreen(
                programId = programId,
                onBackClick = {
                    navController.popBackStack()
                },
                onRegisterClient = {
                    navController.navigate(
                        "register/$programId"
                    )
                }
            )
        }
        composable("programs") {
            ProgramsScreen(
                onProgramSelected = { program ->
                    navController.navigate(
                        "program/${program.id}"
                    )
                }
            )
        }
        composable("metadata") {
            MetadataScreen(
                onCompleted = {
                    navController.navigate("organisationUnits") {
                        popUpTo("metadata") {
                            inclusive = true
                        }

                    }

                }

            )

        }
        composable("program/{programId}") { backStackEntry ->

            val programId = backStackEntry.arguments?.getString("programId") ?: return@composable
            ProgramDetailsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                programId = programId,
                onRegisteredClients = {
                    navController.navigate(
                        "registrations/$programId"
                    )
                },
                onRegisterClient = {
                    navController.navigate(
                        "register/$programId"
                    )
                }
            )
        }
        composable("register/{programId}") { backStackEntry ->

            val programId =
                backStackEntry.arguments
                    ?.getString("programId")
                    ?: return@composable

            RegisterClientScreen(
                programId = programId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable("login") {
            LoginScreen(
                onSuccess = {
                    navController.navigate("metadata") {
                        popUpTo("login") {
                            inclusive = true
                        }

                    }

                }

            )

        }
        composable("home") {
            HomeScreen()
        }
    }

}