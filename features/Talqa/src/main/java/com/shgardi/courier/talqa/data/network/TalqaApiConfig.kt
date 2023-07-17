package com.shgardi.courier.talqa.data.network

import android.content.Context
import com.shgardi.basecore.App
import com.shgardi.network.APIConfig

class TalqaApiConfig(
    private val app: App
): APIConfig<TalqaApiService>() {
    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }

    override fun getApiService(): Class<TalqaApiService> {
        return TalqaApiService::class.java
    }

    override fun getContext(): Context {
        return app
    }

    override fun getIsDebugBuild(): Boolean {
        return app.getIsDebugBuild()
    }
}