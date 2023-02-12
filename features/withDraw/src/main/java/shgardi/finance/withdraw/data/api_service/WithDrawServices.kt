package shgardi.finance.withdraw.data.api_service

import retrofit2.http.*
import shgardi.finance.withdraw.data.dto.GetUserClaimResponse
import shgardi.finance.withdraw.domain.entity.UserClaimRequest

interface WithDrawServices {

    @POST("payments/api/1/BalanceClaim/UserClaimRequest")
    suspend fun claimMoney(@Body request: UserClaimRequest): GetUserClaimResponse

}
