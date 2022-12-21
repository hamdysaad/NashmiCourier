package base.shgardi.basestructure.data.finance.wallet.dto.walletconfig

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class WalletChargeConfigurationsDto  (  val response: WalletConfigurationResponse
) : AppBaseResponse()

class WalletConfigurationResponse(
    val minimumAmount: String,
    val maximumAmount: String
)