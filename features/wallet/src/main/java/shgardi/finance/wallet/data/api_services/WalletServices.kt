package shgardi.finance.wallet.data.api_services

import retrofit2.http.*
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse

interface WalletServices {

    @GET("payments/api/1/PaymentSetting/ClaimRequestType")
    suspend fun getAvailableClaims(): AvailableClaimsResponse

}
