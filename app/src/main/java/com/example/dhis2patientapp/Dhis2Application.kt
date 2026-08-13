package com.example.dhis2patientapp

import android.app.Application
import com.example.dhis2patientapp.data.dhis2.D2Initializer
import com.example.dhis2patientapp.data.repository.AuthRepository
import com.example.dhis2patientapp.data.repository.MetadataRepository
import com.example.dhis2patientapp.data.repository.ProgramRepository
import com.example.dhis2patientapp.data.repository.SessionRepository
import org.hisp.dhis.android.core.D2

class DHIS2Application : Application() {

    lateinit var d2: D2
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var sessionRepository: SessionRepository
        private set
    lateinit var metadataRepository: MetadataRepository
        private set
    lateinit var programRepository: ProgramRepository
        private set

    override fun onCreate() {
        super.onCreate()

        d2 = D2Initializer.init(this)
            ?: throw IllegalStateException("Unable to initialize DHIS2 SDK")
        authRepository = AuthRepository(d2)
        sessionRepository = SessionRepository(d2)
        metadataRepository = MetadataRepository(d2)
        programRepository = ProgramRepository(d2)
    }
}