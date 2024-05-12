package com.shgardi.courier.talqa.data.network

import com.shgardi.network.BaseApiServiceConfig

class TalqaApiConfig(): BaseApiServiceConfig<TalqaApiService>() {

    override fun getApiService(): Class<TalqaApiService> {
        return TalqaApiService::class.java
    }

}