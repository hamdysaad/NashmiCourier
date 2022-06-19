package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

data class BankAccountsResponse(
    val response: BankAccountsMainData? = null
) : AppBaseResponse()