package com.example.dhis2patientapp.data.repository

import android.util.Log
import com.example.dhis2patientapp.configuration.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.hisp.dhis.android.core.D2
import org.hisp.dhis.android.core.maintenance.D2Error

class AuthRepository(
    private val d2: D2
) {

    suspend fun login(
        username: String,
        password: String
    ): Result<Unit> {

        return withContext(Dispatchers.IO) {

            try {

                Log.d("AuthRepository", "LOGIN STARTED")
                Log.d("AuthRepository", "Username: $username")
                Log.d("AuthRepository", "Server: ${AppConfig.SERVER_URL}")

                d2.userModule().blockingLogIn(
                    username,
                    password,
                    AppConfig.SERVER_URL
                )

                Log.d(
                    "AuthRepository",
                    "LOGIN SUCCESS"
                )

                Result.success(Unit)

            } catch (e: Exception) {

                Log.e(
                    "AuthRepository",
                    "LOGIN FAILED",
                    e
                )

                val d2Error = when {
                    e is D2Error -> e
                    e.cause is D2Error -> e.cause as D2Error
                    else -> null
                }

                if (d2Error != null) {

                    Log.e(
                        "AuthRepository",
                        "D2 ERROR COMPONENT: ${d2Error.errorComponent()}"
                    )

                    Log.e(
                        "AuthRepository",
                        "D2 ERROR CODE: ${d2Error.errorCode()}"
                    )

                    Log.e(
                        "AuthRepository",
                        "D2 HTTP CODE: ${d2Error.httpErrorCode()}"
                    )

                    Log.e(
                        "AuthRepository",
                        "D2 DESCRIPTION: ${d2Error.errorDescription()}"
                    )

                    Result.failure(d2Error)

                } else {

                    Log.e(
                        "AuthRepository",
                        "ERROR TYPE: ${e::class.java.name}"
                    )

                    Log.e(
                        "AuthRepository",
                        "ERROR MESSAGE: ${e.message}"
                    )

                    Result.failure(e)
                }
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