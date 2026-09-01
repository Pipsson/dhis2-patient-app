package com.example.dhis2patientapp.viewmodels.registeredclients

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dhis2patientapp.data.models.RegisteredClient
import com.example.dhis2patientapp.data.repository.ProgramRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.Dispatcher


data class RegisteredClientsState(
    val clients :List<RegisteredClient> = emptyList(),
    val loading: Boolean = false,
    val errorMessages:String? = null,
)
class RegisteredClientsViewModel(
    private val  repository : ProgramRepository
): ViewModel() {

    private val _state = MutableStateFlow(RegisteredClientsState())
    val state : MutableStateFlow<RegisteredClientsState> = _state

    fun loadRegisteredClients(programId: String) {
        Log.d(
            "RegisteredClientsVM",
            "Loading clients for program: $programId"
        )
        _state.value = _state.value.copy(
            loading =  true,
            errorMessages = null
        )
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val clients = repository.getRegisteredClients(programId = programId)
                Log.d(
                    "RegisteredClientsVM",
                    "Clients returned: ${clients.size}"
                )
                    _state.value = _state.value.copy(
                        clients = clients,
                        loading = false,
                        errorMessages = null
                    )

            }
            catch (e : Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    errorMessages = e.message
                )
            }
        }



    }
}
