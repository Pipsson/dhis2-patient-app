package com.example.dhis2patientapp.data.models

data class OrganisationUnitModel(
    val id: String,
    val name: String,
    val code: String?,
    val parentId: String?,
    val level: Int
)