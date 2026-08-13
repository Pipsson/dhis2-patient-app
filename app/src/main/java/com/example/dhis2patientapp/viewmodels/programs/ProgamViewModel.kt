package com.example.dhis2patientapp.viewmodels.programs

import androidx.lifecycle.ViewModel
import com.example.dhis2patientapp.data.models.ProgramModel
import com.example.dhis2patientapp.data.repository.ProgramRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


data class ProgramState(
    val programList: List<ProgramModel> = emptyList(),
    val loading : Boolean = false,
    val errorMessage: String? = null
)


class ProgramViewModel(
    private val repository : ProgramRepository
): ViewModel() {
    private val _state = MutableStateFlow(ProgramState())
    val state: StateFlow<ProgramState> = _state

    fun loadPrograms() {
        _state.value = _state.value.copy(
            loading = true,
            errorMessage = null
        )
        try {
            val programs = repository.getPrograms()
            _state.value = _state.value.copy(
                programList = programs,
                loading = false,
                errorMessage = null

            )

        }
        catch (e : Exception)
        {
            _state.value = _state.value.copy(
                loading = false,
                errorMessage = e.message
            )
        }
    }
}