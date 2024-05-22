package com.mnasat.nashmi.courier.data.remote.configrations

import com.mnasat.nashmi.courier.data.remote.PermitService
import com.shgardi.basecore.data.utils.DebugEnvPrefs
import com.shgardi.basecore.data.utils.FlavorType
import com.shgardi.network.BaseApiServiceConfig

class PermitConfig(private val debugEnvPrefs: DebugEnvPrefs) : BaseApiServiceConfig<PermitService>() {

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
}