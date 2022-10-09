package com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class RedeemPointResponse(
    val response: RedeemPointAmount
) : AppBaseResponse()

data class RedeemPointAmount(
    val amount: Int
)

