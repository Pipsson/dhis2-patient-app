package com.example.dhis2patientapp.viewmodels.organisationunit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dhis2patientapp.data.models.OrganisationUnitModel
import com.example.dhis2patientapp.data.repository.MetadataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class OrganisationUnitState(
    val organisationUnits: List<OrganisationUnitModel> = emptyList(),
    val selectedOrganisationUnit: OrganisationUnitModel? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class OrganisationUnitViewModel(private val repository: MetadataRepository) : ViewModel() {
    private val _state = MutableStateFlow(OrganisationUnitState())
    val state: StateFlow<OrganisationUnitState> = _state

    fun loadOrganisationUnits() {
        _state.value = _state.value.copy(
            isLoading = true, errorMessage = null
        )
       viewModelScope.launch{
           try {
               val organisationUnits = repository.getOrganisationUnits()
               _state.value = _state.value.copy(
                   organisationUnits = organisationUnits, isLoading = false
               )
           } catch (e: Exception) {
               _state.value = _state.value.copy(
                   isLoading = false, errorMessage = e.message
               )
           }
       }

    }
    fun selectOrganisationUnit(
        organisationUnit: OrganisationUnitModel
    ){
        _state.value = _state.value.copy(
            selectedOrganisationUnit = organisationUnit
        )
    }
    fun clearOrganisationUnit() {
        _state.value = _state.value.copy(
            selectedOrganisationUnit = null
        )
    }

}