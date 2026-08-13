package com.example.dhis2patientapp.viewmodels.metadata

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dhis2patientapp.data.repository.MetadataRepository

class MetadataViewModelFactory(
    private val repository: MetadataRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(MetadataDownloadViewModel::class.java)) {
            return MetadataDownloadViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}