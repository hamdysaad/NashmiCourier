package base.shgardi.basestructure.data.service.response

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class ChargeWalletWithCodeDto(
        val response: ChargeWalletWithCodeAmountDto?,
) : AppBaseResponse()

data class ChargeWalletWithCodeAmountDto(val amount: String?)