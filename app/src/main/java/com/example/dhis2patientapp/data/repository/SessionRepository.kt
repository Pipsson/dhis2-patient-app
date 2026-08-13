package com.example.dhis2patientapp.data.repository

import org.hisp.dhis.android.core.D2

class SessionRepository(
    private val d2: D2
) {
    fun isLoggedIn() : Boolean {
        return d2.userModule().blockingIsLogged()
    }


}