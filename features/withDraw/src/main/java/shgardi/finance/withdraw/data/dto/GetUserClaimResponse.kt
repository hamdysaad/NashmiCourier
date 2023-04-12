package shgardi.finance.withdraw.data.dto

import com.shgardi.network.AppBaseResponse

data class GetUserClaimResponse(
    val response: UserClaimResponse?,
) : AppBaseResponse()
