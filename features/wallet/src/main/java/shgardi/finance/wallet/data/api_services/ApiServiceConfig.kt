package shgardi.finance.wallet.data.api_services

import android.content.Context
import com.shgardi.network.APIConfig
import com.shgardi.network.NetworkModule

open class ApiServiceConfig : APIConfig<WalletServices>() {

    override fun getIsDebugBuild(): Boolean {
        return NetworkModule.getAppNetwork().getIsDebugBuild()
    }

    override fun getContext(): Context? {
        return NetworkModule.getAppNetwork().getContext()
    }


    override fun getApiService(): Class<WalletServices> {
        return WalletServices::class.java
    }

    override fun getBaseUrl(): String {
        return NetworkModule.getAppNetwork().getBaseUrl()
    }
}