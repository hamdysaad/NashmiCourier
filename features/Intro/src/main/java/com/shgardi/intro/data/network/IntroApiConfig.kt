package com.shgardi.intro.data.network

import com.shgardi.network.BaseApiServiceConfig

class IntroApiConfig(): BaseApiServiceConfig<IntroApiService>() {

    override fun getApiService(): Class<IntroApiService> {
        return IntroApiService::class.java
    }

}