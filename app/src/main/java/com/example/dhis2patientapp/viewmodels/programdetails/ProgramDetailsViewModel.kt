package com.example.dhis2patientapp.viewmodels.programdetails

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.dhis2patientapp.data.models.ProgramModel
import com.example.dhis2patientapp.data.repository.ProgramRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


data class ProgramDetailsState(
    val program: ProgramModel? = null,
    val loading: Boolean = false,
    val errorMessage: String? = null
)

class ProgramDetailsViewModel(
    private val repository: ProgramRepository
) : ViewModel() {
    private val _state = MutableStateFlow(ProgramDetailsState())
    val state: StateFlow<ProgramDetailsState> = _state

    fun loadProgram(
        programId: String
    ) {
        _state.value = _state.value.copy(
            loading = true, errorMessage = null
        )
        try {
             val program = repository.getProgram(programId)
            _state.value = _state.value.copy(
                program = program,
                loading = false
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                loading = false, errorMessage = e.message
            )

        }
    }
    fun loadRegistrationAttributes(programId: String) {

        try {

            val attributes =
                repository.getProgramTrackedEntityAttributes(programId)

            attributes.forEach { attribute ->

                Log.d(
                    "ProgramAttributes",
                    "Program attribute: ${attribute.displayName()}"
                )

                Log.d(
                    "ProgramAttributes",
                    "Tracked attribute UID: ${attribute.trackedEntityAttribute()?.uid()}"
                )
            }

        } catch (e: Exception) {

            Log.e(
                "ProgramAttributes",
                "Failed to load attributes",
                e
            )
        }
    }
}