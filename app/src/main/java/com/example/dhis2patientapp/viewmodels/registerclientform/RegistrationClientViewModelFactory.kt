package com.example.dhis2patientapp.viewmodels.registerclientform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dhis2patientapp.data.repository.ProgramRepository

class RegisterClientViewModelFactory(
    private val repository: ProgramRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                RegisterClientViewModel::class.java
            )
        ) {
            return RegisterClientViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}