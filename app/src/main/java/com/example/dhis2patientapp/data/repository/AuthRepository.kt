package com.example.dhis2patientapp.data.repository

import com.example.dhis2patientapp.configuration.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.hisp.dhis.android.core.D2
import org.hisp.dhis.android.core.maintenance.D2Error

class AuthRepository(
    private val d2: D2
) {

    suspend fun login(
        username: String, password: String
    ): Result<Unit> {

        return withContext(Dispatchers.IO) {

            try {
                println("Already logged in: ${d2.userModule().blockingIsLogged()}")
                d2.userModule().blockingLogIn(
                    username, password, AppConfig.SERVER_URL
                )

                Result.success(Unit)

            }catch (e: Exception) {

                if (e is D2Error) {
                    println("Error code: ${e.errorCode()}")
                    println("Error description: ${e.errorDescription()}")
                    println("Error component: ${e.errorComponent()}")
                }

                e.printStackTrace()

                Result.failure(e)
            }

        }
    }

    fun logout() {
        d2.userModule().blockingLogOut()
    }

    fun isLoggedIn(): Boolean {
        return d2.userModule().blockingIsLogged()
    }
}