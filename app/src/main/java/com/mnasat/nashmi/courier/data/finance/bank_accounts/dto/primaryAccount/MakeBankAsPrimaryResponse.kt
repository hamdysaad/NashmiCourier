package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.primaryAccount

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


data class MakeBankAsPrimaryResponse(
    val response: PrimaryAccountMainData? = null
) : AppBaseResponse()