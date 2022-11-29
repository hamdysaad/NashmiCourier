package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.primaryAccount

import com.shgardi.network.AppBaseResponse


data class MakeBankAsPrimaryResponse(
    val response: PrimaryAccountMainData? = null
) : AppBaseResponse()