package shgardi.finance.wallet.domain.models

import com.shgardi.network.AppBaseResponse

data class BankAccountsResponse(
    val response: BankAccountsMainData? = null
) : AppBaseResponse()