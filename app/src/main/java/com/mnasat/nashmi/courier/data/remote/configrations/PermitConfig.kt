package com.mnasat.nashmi.courier.data.remote.configrations

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.base.authentication.config.DebugEnvPrefs
import base.shgardi.basestructure.data_layer.APIConfig
import com.mnasat.nashmi.courier.data.remote.PermitService

class PermitConfig(
    private val app: App,
    auth: ShgardiAuthenticate,
    private val debugEnvPrefs: DebugEnvPrefs
) : APIConfig<PermitService>(auth) {

    override fun getApiService(): Class<PermitService> {
        return PermitService::class.java
    }

    override fun getBaseUrl(): String {
        return when (debugEnvPrefs.getFlavorEnv()) {
            FlavorType.DEV.value -> "https://permit-dev.shgardi.app/"
            FlavorType.STAGING.value -> "https://permit-staging.shgardi.app/"
            FlavorType.PROD.value -> "https://permit.shgardi.app/"
            else -> "https://permit.shgardi.app/" //must never happen
        }
    }

    override fun getContext(): Context? {
        return app.applicationContext
    }

    override fun getIsDebugBuild(): Boolean {
       return app.getIsDebugBuild()
    }
}