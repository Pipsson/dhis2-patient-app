package com.example.dhis2patientapp.data.models

data class RegisteredClient (
    val teiUid: String,
    val caseFirstName : String,
    val caseLastName : String,
    val caseSystemId : String,
    val gender : String,
    val organisationUnit : String,
)