package com.example.dhis2patientapp.viewmodels.logins

import androidx.lifecycle.ViewModel
import com.example.dhis2patientapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class LoginState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state
    fun updateUsername(value: String) {
        _state.value = _state.value.copy(username = value)
    }
    fun updatePassword(value: String) {
        _state.value = _state.value.copy(password = value)
    }


    fun login() {

        viewModelScope.launch {

            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = repository.login(
                _state.value.username,
                _state.value.password
            )

            result.fold(

                onSuccess = {

                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true
                    )

                },

                onFailure = { error ->

                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = error.toString()
                    )

                }

            )

        }

    }
}