package com.shgardi.intro.data.network

import android.content.Context
import com.shgardi.basecore.App
import com.shgardi.network.APIConfig

class IntroApiConfig(
    private val app: App
):APIConfig<IntroApiService>() {
    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }

    override fun getApiService(): Class<IntroApiService> {
        return IntroApiService::class.java
    }

    override fun getContext(): Context {
        return app
    }

    override fun getIsDebugBuild(): Boolean {
        return app.getIsDebugBuild()
    }
}