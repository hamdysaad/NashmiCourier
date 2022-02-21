package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


class GetWalletConfigurationResponse(

        val response: WalletConfigurationResponse
) : AppBaseResponse()

class WalletConfigurationResponse(
        val minimumAmount: String,
        val maximumAmount: String
)