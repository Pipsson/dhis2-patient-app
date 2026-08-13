package com.example.dhis2patientapp.data.dhis2

import android.content.Context
import org.hisp.dhis.android.core.D2
import org.hisp.dhis.android.core.D2Configuration
import org.hisp.dhis.android.core.D2Manager
import com.example.dhis2patientapp.configuration.AppConfig
object D2Initializer {
    fun init(context: Context) : D2? {
        val configuration  = D2Configuration.builder()
            .context(context.applicationContext)
            .appName(AppConfig.SERVER_URL)
            .appVersion(AppConfig.APP_VERSION)
            .build()
        return D2Manager.blockingInstantiateD2(configuration)
    }
}