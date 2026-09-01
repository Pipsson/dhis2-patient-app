package com.example.dhis2patientapp.data.models

import org.hisp.dhis.android.core.common.ValueType

data class RegistrationField (
    val attributeUid: String,
    val label: String,
    val valueType: ValueType,
    val mandatory: Boolean,
    val value: String = ""
)