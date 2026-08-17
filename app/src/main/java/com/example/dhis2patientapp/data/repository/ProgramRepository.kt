package com.example.dhis2patientapp.data.repository

import com.example.dhis2patientapp.data.models.ProgramModel
import com.example.dhis2patientapp.data.models.RegistrationField
import com.example.dhis2patientapp.data.models.RegistrationFieldType
import org.hisp.dhis.android.core.D2
import org.hisp.dhis.android.core.enrollment.EnrollmentCreateProjection
import org.hisp.dhis.android.core.trackedentity.TrackedEntityInstanceCreateProjection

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
    fun registerClient(
        programId: String,
        organisationUnit: String,
        fields: List<RegistrationField>
    ) {
        // 1. Get the tracked entity type for this program
        val program = d2.programModule()
            .programs()
            .byUid()
            .eq(programId)
            .blockingGet()
            .firstOrNull()
            ?: throw IllegalStateException("Program not found")

        val trackedEntityTypeUid = program
            .trackedEntityType()
            ?.uid()
            ?: throw IllegalStateException(
                "Program has no tracked entity type"
            )

        // 2. Create TEI
        val teiUid = d2.trackedEntityModule()
            .trackedEntityInstances()
            .add(
                TrackedEntityInstanceCreateProjection.create(
                    organisationUnit,
                    trackedEntityTypeUid
                )
            ).blockingGet()

        // 3. Save attribute values
        fields.forEach { field ->
            if (field.value.isNotBlank()) {
                d2.trackedEntityModule()
                    .trackedEntityAttributeValues()
                    .value(
                        teiUid,
                        field.attributeUid
                    )
                    .set(field.value)
            }
        }

        // 4. Create enrollment
        d2.enrollmentModule().enrollments()
            .add(
                EnrollmentCreateProjection.create(
                    organisationUnit,
                    programId,
                    teiUid
                )
            )
    }
}