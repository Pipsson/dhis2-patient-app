package com.example.dhis2patientapp.viewmodels.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dhis2patientapp.data.repository.SessionRepository

class SplashViewModelFactory(
    private val sessionRepository: SessionRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(SplashViewModel::class.java)) {
            return SplashViewModel(sessionRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}