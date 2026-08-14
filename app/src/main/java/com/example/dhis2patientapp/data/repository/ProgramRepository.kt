package com.example.dhis2patientapp.data.repository

import com.example.dhis2patientapp.data.models.ProgramModel
import com.example.dhis2patientapp.data.models.RegistrationField
import com.example.dhis2patientapp.data.models.RegistrationFieldType
import org.hisp.dhis.android.core.D2

class ProgramRepository(
    private val d2: D2
) {
    fun getPrograms(): List<ProgramModel> {
        return d2.programModule().programs().blockingGet().map { program ->
            ProgramModel(
                id = program.uid(),
                name = program.name() ?: "no program",
                shortName = program.shortName() ?: "no shortname",
                description = program.description() ?: "no description"

            )

        }
    }

    fun getProgram(programId: String): ProgramModel {
        val program =
            d2.programModule().programs().byUid().eq(programId).blockingGet().firstOrNull()
                ?: throw IllegalStateException("Program not found")
        return ProgramModel(
            id = program.uid(),
            name = program.name() ?: " ",
            shortName = program.shortName() ?: "",
            description = program.description() ?: ""

        )
    }

    fun getProgramTrackedEntityAttributes(programId: String) =
        d2.programModule().programTrackedEntityAttributes().byProgram().eq(programId).blockingGet()


    fun getRegistrationFields(
        programId: String
    ): List<RegistrationField> {

        return getProgramTrackedEntityAttributes(programId).map { attribute ->

                RegistrationField(
                    attributeUid = attribute.trackedEntityAttribute()?.uid() ?: "null",
                    label = attribute.displayShortName() ?: attribute.displayName() ?: "",
                    valueType = RegistrationFieldType.TEXT,
                    mandatory = attribute.mandatory() ?: false,
                )
            }
    }
}