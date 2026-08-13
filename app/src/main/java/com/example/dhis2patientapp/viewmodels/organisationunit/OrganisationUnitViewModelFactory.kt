package com.example.dhis2patientapp.viewmodels.organisationunit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dhis2patientapp.data.repository.MetadataRepository

class OrganisationUnitViewModelFactory(
    private val repository: MetadataRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                OrganisationUnitViewModel::class.java
            )
        ) {
            return OrganisationUnitViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}