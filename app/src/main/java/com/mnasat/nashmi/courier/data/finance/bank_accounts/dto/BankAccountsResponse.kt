package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto

import com.shgardi.network.AppBaseResponse

data class BankAccountsResponse(
    val response: BankAccountsMainData? = null
) : AppBaseResponse()