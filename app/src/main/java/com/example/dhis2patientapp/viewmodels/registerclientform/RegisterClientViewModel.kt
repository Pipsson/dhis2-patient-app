package com.example.dhis2patientapp.viewmodels.registerclientform

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dhis2patientapp.data.models.RegistrationField
import com.example.dhis2patientapp.data.repository.ProgramRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.hisp.dhis.android.core.enrollment.EnrollmentCreateProjection
import org.hisp.dhis.android.core.trackedentity.TrackedEntityInstanceCreateProjection
import org.hisp.dhis.android.core.trackedentity.TrackedEntityInstanceObjectRepository

data class RegistrationFormState(
    val fields: List<RegistrationField> = emptyList(),
    val loading: Boolean = false,
    val errorMessage: String? = null,
    val saving: Boolean = false,
    val saved: Boolean = false
)


class RegisterClientViewModel(
    private val repository: ProgramRepository
) : ViewModel() {
    private val _state = MutableStateFlow(RegistrationFormState())
    val state: StateFlow<RegistrationFormState> = _state

    fun loadRegistrationFields(programId: String) {
        _state.value = _state.value.copy(
            loading = true, errorMessage = null
        )
        try {
            val fields = repository.getRegistrationFields(programId)
            Log.d(
                "RegisterClientVM", "Fields returned: ${fields.size}"
            )
            _state.value = _state.value.copy(
                fields = fields, loading = false, errorMessage = null
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                loading = false, errorMessage = e.message
            )
        }

    }

    fun registerClient(
        programId: String,
        organisationUnit: String
    ) {
        Log.d(
            "RegisterClientVM",
            "Starting registration"
        )

        Log.d(
            "RegisterClientVM",
            "Program ID: $programId"
        )

        Log.d(
            "RegisterClientVM",
            "Organisation Unit: $organisationUnit"
        )

        Log.d(
            "RegisterClientVM",
            "Fields count: ${_state.value.fields.size}"
        )

        _state.value = _state.value.copy(
            saving = true,
            errorMessage = null
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.registerClient(
                    programId = programId,
                    organisationUnit = organisationUnit,
                    fields = _state.value.fields
                )

                _state.value = _state.value.copy(
                    saving = false,
                    saved = true
                )

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    saving = false,
                    errorMessage = e.message
                )
            }
        }


    }
    fun updateFieldValue(
        attributeUid: String, value: String
    ) {
        _state.value = _state.value.copy(
            fields = _state.value.fields.map { field ->
                Log.d(
                    "RegisterClientVM",
                    "Field: ${field.label} | UID: ${field.attributeUid} | Value: ${field.value}"
                )
                if (field.attributeUid == attributeUid) {
                    field.copy(value = value)
                } else {
                    field
                }
            }

        )

    }


}