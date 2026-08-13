package com.example.dhis2patientapp.data.repository

import com.example.dhis2patientapp.data.models.OrganisationUnitModel
import com.example.dhis2patientapp.data.models.MetadataProgress
import io.reactivex.Observable
import org.hisp.dhis.android.core.D2

class MetadataRepository(
    private val d2: D2
) {

     fun downloadMetadata(): Observable<MetadataProgress> {
         return d2.metadataModule()
             .download()
             .map { progress ->

                 MetadataProgress(

                     percentage = progress.percentage() ?: 0.0,

                     currentTask = progress.lastCall() ?: "",

                     completed = progress.isComplete

                 )

             }
    }
    
    fun getOrganisationUnits (): List<OrganisationUnitModel> {
        return d2.organisationUnitModule().organisationUnits().blockingGet().map {
            organisationUnit ->
            OrganisationUnitModel(
                id = organisationUnit.uid(),
                name = organisationUnit.displayName() ?: "",
                code = organisationUnit.code(),
                parentId = organisationUnit.parent()?.uid(),
                level = organisationUnit.level() ?: 0
            )
        }
    }
    
}