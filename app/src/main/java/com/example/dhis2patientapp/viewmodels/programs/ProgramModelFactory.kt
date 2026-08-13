package com.example.dhis2patientapp.viewmodels.programs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dhis2patientapp.data.repository.ProgramRepository

class ProgramViewModelFactory(
    private val repository: ProgramRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(ProgramViewModel::class.java)) {
            return ProgramViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}