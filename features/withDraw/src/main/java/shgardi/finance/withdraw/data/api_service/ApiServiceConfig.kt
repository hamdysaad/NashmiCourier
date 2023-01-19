package shgardi.finance.withdraw.data.api_service

import android.content.Context
import com.shgardi.network.APIConfig
import com.shgardi.network.NetworkModule

open class ApiServiceConfig : APIConfig<WithDrawServices>() {

    override fun getIsDebugBuild(): Boolean {
        return NetworkModule.getAppNetwork().getIsDebugBuild()
    }

    override fun getContext(): Context? {
        return NetworkModule.getAppNetwork().getContext()
    }


    override fun getApiService(): Class<WithDrawServices> {
        return WithDrawServices::class.java
    }

    override fun getBaseUrl(): String {
        return NetworkModule.getAppNetwork().getBaseUrl()
    }
}