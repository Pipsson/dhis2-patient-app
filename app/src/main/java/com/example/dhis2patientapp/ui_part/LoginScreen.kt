package com.example.dhis2patientapp.ui_part

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.viewmodels.logins.LoginViewModel
import com.example.dhis2patientapp.viewmodels.logins.LoginViewModelFactory

@Composable
fun LoginScreen(
    onSuccess: () -> Unit,
) {
    val application =
        LocalContext.current.applicationContext as DHIS2Application

    val factory = LoginViewModelFactory(
        application.authRepository
    )

    val loginViewModel: LoginViewModel = viewModel(
        factory = factory
    )
    val state by loginViewModel.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Login ")


        OutlinedTextField(
            value = state.username,
            onValueChange = {
                loginViewModel.updateUsername(it)
            },
            label = {
                Text("Username")
            }

        )
        OutlinedTextField(
            value = state.password,
            onValueChange = {
                loginViewModel.updatePassword(it)
            },
            label = {
                Text("Password")
            }
        )


        Spacer(
            modifier = Modifier.height(10.dp)
        )


        Button(
            onClick = {
                loginViewModel.login()
            },
            enabled = !state.isLoading
        ) {
            if (state.isLoading) {

                CircularProgressIndicator(
                    modifier =  Modifier.height(20.dp)
                )

            } else {

                Text("Login")

            }
        }
        state.errorMessage?.let {

            Text(it)

        }

        LaunchedEffect(state.isLoggedIn){

            if(state.isLoggedIn){

                onSuccess()

            }

        }

    }


}