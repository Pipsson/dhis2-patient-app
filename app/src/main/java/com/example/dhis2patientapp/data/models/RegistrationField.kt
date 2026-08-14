package com.example.dhis2patientapp.data.models

enum class RegistrationFieldType{
    TEXT,
    DATE,
    INTEGER,
    BOOLEAN,
    OPTION_SET,
    GEOLOCATION
}

data class RegistrationField (
    val attributeUid: String,
    val label: String,
    val valueType: RegistrationFieldType,
    val mandatory: Boolean,
    val value: String = ""
)