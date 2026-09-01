package com.example.dhis2patientapp.viewmodels.registeredclients
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dhis2patientapp.data.repository.ProgramRepository

class RegisteredClientsViewModelFactory(
    private val repository: ProgramRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                RegisteredClientsViewModel::class.java
            )
        ) {
            return RegisteredClientsViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}