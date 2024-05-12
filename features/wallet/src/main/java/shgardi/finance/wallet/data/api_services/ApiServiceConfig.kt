package shgardi.finance.wallet.data.api_services

import com.shgardi.network.BaseApiServiceConfig

open class ApiServiceConfig : BaseApiServiceConfig<WalletServices>() {
    override fun getApiService(): Class<WalletServices> {
        return WalletServices::class.java
    }
}