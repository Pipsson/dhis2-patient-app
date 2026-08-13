package com.example.dhis2patientapp.data.repository

import com.example.dhis2patientapp.data.models.ProgramModel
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
}