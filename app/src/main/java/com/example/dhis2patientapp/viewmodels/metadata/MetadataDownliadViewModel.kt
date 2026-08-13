package com.example.dhis2patientapp.viewmodels.metadata

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.dhis2patientapp.data.repository.MetadataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import io.reactivex.disposables.CompositeDisposable


data class  MetadataState (
    val progress : Double = 0.0,
    val currentMetadata: String = "",
    val errorMessage: String? = null,
    val status : MetadataDownloadStatus = MetadataDownloadStatus.PREPARING
)
class MetadataDownloadViewModel(
    private val metaRepository : MetadataRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MetadataState())
    val state: StateFlow<MetadataState> = _state
    private val disposables = CompositeDisposable()

    fun downloadMetadata() {

        _state.value = _state.value.copy(
            status = MetadataDownloadStatus.PREPARING,
            progress = 0.0,
            currentMetadata = "",
            errorMessage = null
        )
        disposables.add(
            metaRepository.downloadMetadata().subscribe(

                { progress ->
                    _state.value = _state.value.copy(
                        status = MetadataDownloadStatus.DOWNLOADING,
                        progress = progress.percentage,
                        currentMetadata = progress.currentTask
                    )

                },

                { error ->

                    _state.value = _state.value.copy(
                        status = MetadataDownloadStatus.ERROR,
                        errorMessage = error.message
                    )

                },

                {
                    _state.value = _state.value.copy(
                        status = MetadataDownloadStatus.COMPLETED,
                        progress = 100.0
                    )

                }

            )
        )
    }
    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}