package shgardi.finance.wallet.domain.models

import com.shgardi.network.AppBaseResponse

data class MakeBankAsPrimaryResponse(
    val response: PrimaryAccountMainData? = null
) : AppBaseResponse()