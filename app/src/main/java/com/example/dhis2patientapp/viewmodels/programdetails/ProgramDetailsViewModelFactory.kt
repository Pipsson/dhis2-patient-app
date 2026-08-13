package com.example.dhis2patientapp.viewmodels.programdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dhis2patientapp.data.repository.ProgramRepository

class ProgramDetailsViewModelFactory(
    private val repository: ProgramRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(ProgramDetailsViewModel::class.java)) {
            return ProgramDetailsViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}