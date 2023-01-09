package shgardi.finance.wallet.data.api_services

import retrofit2.http.*
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.domain.models.BankAccountsResponse
import shgardi.finance.wallet.domain.models.MakeBankAsPrimaryResponse
import shgardi.finance.wallet.domain.models.SetBankAccAsPrimaryModel
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.lib.wallet.domain.entity.responses.GetUserClaimResponse

interface WalletServices {

    @GET("payments/api/1/PaymentSetting/ClaimRequestType")
    suspend fun getAvailableClaims(): AvailableClaimsResponse

    @GET("payments/api/1/BankAccount/page")
    suspend fun getBankAccount(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): BankAccountsResponse

    @POST("payments/api/1.0/BankAccount/setAsPrimary")
    suspend fun setPrimaryBankAccount(@Body request: SetBankAccAsPrimaryModel): MakeBankAsPrimaryResponse

    @HTTP(method = "DELETE", path = "payments/api/1.0/BankAccount", hasBody = true)
    suspend fun deleteBankAccount(@Body request: SetBankAccAsPrimaryModel): MakeBankAsPrimaryResponse

    @POST("payments/api/1/BalanceClaim/UserClaimRequest")
    suspend fun makeClaimMoneyRequest(@Body request: UserClaimRequest): GetUserClaimResponse

}
