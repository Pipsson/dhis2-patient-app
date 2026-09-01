package com.example.dhis2patientapp.data.repository

import android.util.Log
import com.example.dhis2patientapp.configuration.ProgramMetadata
import com.example.dhis2patientapp.data.models.ProgramModel
import com.example.dhis2patientapp.data.models.RegisteredClient
import com.example.dhis2patientapp.data.models.RegistrationField
import org.hisp.dhis.android.core.D2
import org.hisp.dhis.android.core.common.ValueType
import org.hisp.dhis.android.core.enrollment.EnrollmentCreateProjection
import org.hisp.dhis.android.core.trackedentity.TrackedEntityInstanceCreateProjection

class ProgramRepository(
    private val d2: D2
) {

    fun getPrograms(): List<ProgramModel> {

        return d2.programModule()
            .programs()
            .blockingGet()
            .map { program ->

                ProgramModel(
                    id = program.uid(),
                    name = program.name() ?: "No program",
                    shortName = program.shortName() ?: "No short name",
                    description = program.description() ?: "No description"
                )
            }
    }

    fun getProgram(programId: String): ProgramModel {

        val program = d2.programModule()
            .programs()
            .byUid()
            .eq(programId)
            .blockingGet()
            .firstOrNull()
            ?: throw IllegalStateException("Program not found")

        return ProgramModel(
            id = program.uid(),
            name = program.name() ?: "",
            shortName = program.shortName() ?: "",
            description = program.description() ?: ""
        )
    }

    fun getProgramTrackedEntityAttributes(programId: String) =
        d2.programModule()
            .programTrackedEntityAttributes()
            .byProgram()
            .eq(programId)
            .blockingGet()

    fun getRegistrationFields(
        programId: String
    ): List<RegistrationField> {

        return getProgramTrackedEntityAttributes(programId)
            .map { programTrackedEntityAttribute ->
                val attributeId =programTrackedEntityAttribute.trackedEntityAttribute()?.uid() ?: "null"

                val attribute =  d2.trackedEntityModule().trackedEntityAttributes().byUid().eq(attributeId).blockingGet().first()
                 RegistrationField(
                    attributeUid = attributeId,

                    label =
                        programTrackedEntityAttribute.displayShortName()
                            ?: programTrackedEntityAttribute.displayName()
                            ?: "",

                    valueType =attribute.valueType() ?: ValueType.TEXT,

                    mandatory =
                        programTrackedEntityAttribute.mandatory() ?: false
                )



            }
    }

    fun registerClient(
        programId: String,
        organisationUnit: String,
        fields: List<RegistrationField>
    ) {

        Log.d(
            "ProgramRepository",
            "===== REGISTER STARTED ====="
        )

        try {

            Log.d(
                "ProgramRepository",
                "Getting program: $programId"
            )

            val program = d2.programModule()
                .programs()
                .byUid()
                .eq(programId)
                .blockingGet()
                .firstOrNull()
                ?: throw IllegalStateException(
                    "Program not found"
                )

            val trackedEntityTypeUid =
                program.trackedEntityType()?.uid()
                    ?: throw IllegalStateException(
                        "Program has no tracked entity type"
                    )

            Log.d(
                "ProgramRepository",
                "Tracked Entity Type: $trackedEntityTypeUid"
            )

            // ----------------------------------------------------
            // 2. Create TEI
            // ----------------------------------------------------

            Log.d(
                "ProgramRepository",
                "Creating TEI..."
            )

            val teiUid = d2.trackedEntityModule()
                .trackedEntityInstances()
                .add(
                    TrackedEntityInstanceCreateProjection.create(
                        organisationUnit,
                        trackedEntityTypeUid
                    )
                )
                .blockingGet()

            Log.d(
                "ProgramRepository",
                "TEI CREATED: $teiUid"
            )

            testCreatedTei(teiUid)

            fields.forEach { field ->

                if (field.value.isNotBlank()) {

                    Log.d(
                        "ProgramRepository",
                        "Saving attribute: " +
                                "${field.attributeUid} = ${field.value}"
                    )

                    d2.trackedEntityModule()
                        .trackedEntityAttributeValues()
                        .value(
                            field.attributeUid,
                            teiUid
                        )
                        .set(field.value)
                }
            }

            Log.d(
                "ProgramRepository",
                "ATTRIBUTE VALUES SAVED"
            )

            verifyAttributes(teiUid)


            Log.d(
                "ProgramRepository",
                "Creating enrollment..."
            )

            val enrollmentUid =
                d2.enrollmentModule()
                    .enrollments()
                    .add(
                        EnrollmentCreateProjection.create(
                            organisationUnit,
                            programId,
                            teiUid
                        )
                    )
                    .blockingGet()

            Log.d(
                "ProgramRepository",
                "ENROLLMENT CREATED: $enrollmentUid"
            )

            Log.d(
                "ProgramRepository",
                "===== REGISTRATION COMPLETED ====="
            )

        } catch (e: Exception) {

            Log.e(
                "ProgramRepository",
                "===== REGISTRATION FAILED =====",
                e
            )

            throw e
        }
    }


    private fun testCreatedTei(
        teiUid: String
    ) {

        Log.d(
            "ProgramRepository",
            "Looking for TEI: $teiUid"
        )

        val tei = d2.trackedEntityModule()
            .trackedEntityInstances()
            .byUid()
            .eq(teiUid)
            .blockingGet()
            .firstOrNull()

        if (tei == null) {

            Log.e(
                "ProgramRepository",
                "TEI NOT FOUND"
            )

        } else {

            Log.d(
                "ProgramRepository",
                "TEI FOUND: ${tei.uid()}"
            )

            Log.d(
                "ProgramRepository",
                "Organisation Unit: ${tei.organisationUnit()}"
            )

            Log.d(
                "ProgramRepository",
                "Tracked Entity Type: ${tei.trackedEntityType()}"
            )
        }
    }

    private fun verifyAttributes(
        teiUid: String
    ) {

        Log.d(
            "ProgramRepository",
            "===== VERIFY ATTRIBUTES ====="
        )

        Log.d(
            "ProgramRepository",
            "TEI: $teiUid"
        )

        val attributes = d2.trackedEntityModule()
            .trackedEntityAttributeValues()
            .byTrackedEntityInstance()
            .eq(teiUid)
            .blockingGet()

        Log.d(
            "ProgramRepository",
            "ATTRIBUTE COUNT: ${attributes.size}"
        )

        attributes.forEach { attribute ->

            Log.d(
                "ProgramRepository",
                "ATTRIBUTE OBJECT: $attribute"
            )

            Log.d(
                "ProgramRepository",
                "ATTRIBUTE VALUE: ${attribute.value()}"
            )
        }

        Log.d(
            "ProgramRepository",
            "===== END VERIFY ATTRIBUTES ====="
        )
    }


    fun getRegisteredClients(
        programId: String
    ): List<RegisteredClient> {

        Log.d(
            "ProgramRepository",
            "===== GET REGISTERED CLIENTS ====="
        )

        Log.d(
            "ProgramRepository",
            "Program ID: $programId"
        )

        val trackedEntities =
            d2.trackedEntityModule()
                .trackedEntityInstances()
                .blockingGet()

        Log.d(
            "ProgramRepository",
            "ALL TEIs FOUND: ${trackedEntities.size}"
        )

        return trackedEntities.map { tei ->

            val teiUid = tei.uid()


            Log.d(
                "ProgramRepository",
                "TEI UID: $teiUid"
            )

            Log.d(
                "ProgramRepository",
                "Organisation Unit: ${tei.organisationUnit()}"
            )

            val attributes =
                d2.trackedEntityModule()
                    .trackedEntityAttributeValues()
                    .byTrackedEntityInstance()
                    .eq(teiUid)
                    .blockingGet()

            Log.d(
                "ProgramRepository",
                "ATTRIBUTE COUNT: ${attributes.size}"
            )

            attributes.forEach { attribute ->

                Log.d(
                    "ProgramRepository",
                    "ATTRIBUTE VALUE: ${attribute.value()}"
                )
            }

            val firstNameAttribute =
                attributes.firstOrNull {
                    it.trackedEntityAttribute() == ProgramMetadata.firstName
                }

            val lastNameAttribute =
                attributes.firstOrNull {
                    it.trackedEntityAttribute() == ProgramMetadata.lastName
                }

            val genderAttribute =
                attributes.firstOrNull {
                    it.trackedEntityAttribute() == ProgramMetadata.gender
                }

            val uniqueIdAttribute =
                attributes.firstOrNull {
                    it.trackedEntityAttribute() == ProgramMetadata.uniqueID
                }

            val firstName =
                firstNameAttribute?.value() ?: ""

            val lastName =
                lastNameAttribute?.value() ?: ""

            val gender =
                genderAttribute?.value() ?: ""

            val uniqueId =
                uniqueIdAttribute?.value() ?: ""

            Log.d(
                "ProgramRepository",
                "FIRST NAME: $firstName"
            )

            Log.d(
                "ProgramRepository",
                "LAST NAME: $lastName"
            )

            Log.d(
                "ProgramRepository",
                "GENDER: $gender"
            )

            Log.d(
                "ProgramRepository",
                "UNIQUE ID: $uniqueId"
            )

            RegisteredClient(
                teiUid = teiUid,
                caseSystemId = uniqueId,
                caseFirstName = firstName,
                caseLastName = lastName,
                gender = gender,
                organisationUnit =""
            )
        }
    }
}