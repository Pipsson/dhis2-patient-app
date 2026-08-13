package com.example.dhis2patientapp.ui_part

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.viewmodels.splash.SplashViewModel
import com.example.dhis2patientapp.viewmodels.splash.SplashViewModelFactory

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit
) {

    val application =
        LocalContext.current.applicationContext as DHIS2Application

    val factory = SplashViewModelFactory(
        application.sessionRepository
    )

    val viewModel: SplashViewModel = viewModel(
        factory = factory
    )

    LaunchedEffect(Unit) {

        viewModel.checkSession(
            onLoggedIn = onNavigateToHome,
            onLoginRequired = onNavigateToLogin
        )

    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Text("DHIS2 Patient App")

    }
}


