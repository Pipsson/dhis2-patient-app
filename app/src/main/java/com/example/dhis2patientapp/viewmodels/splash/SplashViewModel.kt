package com.example.dhis2patientapp.viewmodels.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dhis2patientapp.data.repository.SessionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashViewModel(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    fun checkSession(
        onLoggedIn: () -> Unit,
        onLoginRequired: () -> Unit
    ) {

        viewModelScope.launch {

            delay(1500)

            if (sessionRepository.isLoggedIn()) {
                onLoggedIn()
            } else {
                onLoginRequired()
            }
        }
    }
}