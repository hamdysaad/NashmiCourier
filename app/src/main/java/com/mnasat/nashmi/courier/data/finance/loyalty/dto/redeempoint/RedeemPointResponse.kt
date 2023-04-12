package com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint

import com.shgardi.network.AppBaseResponse

class RedeemPointResponse(
    val response: RedeemPointAmount
) : AppBaseResponse()

data class RedeemPointAmount(
    val amount: Int
)

