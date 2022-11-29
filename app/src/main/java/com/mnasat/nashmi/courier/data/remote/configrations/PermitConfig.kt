package com.mnasat.nashmi.courier.data.remote.configrations

import android.content.Context
import com.mnasat.nashmi.courier.data.remote.PermitService
import com.shgardi.basecore.App
import com.shgardi.basecore.data.utils.DebugEnvPrefs
import com.shgardi.basecore.data.utils.FlavorType
import com.shgardi.network.APIConfig

class PermitConfig(
    private val app: App, private val debugEnvPrefs: DebugEnvPrefs
) : APIConfig<PermitService>() {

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