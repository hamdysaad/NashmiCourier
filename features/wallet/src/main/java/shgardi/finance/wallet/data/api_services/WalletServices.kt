package shgardi.finance.wallet.data.api_services

import retrofit2.http.*
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.domain.models.*
import shgardi.finance.wallet.domain.models.responses.CreateBankAccountRequest
import shgardi.finance.wallet.domain.models.responses.CreateBankAccountResponse
import shgardi.finance.wallet.domain.models.responses.GetActiveBanksList
import shgardi.finance.wallet.domain.models.responses.GetActiveCurrenciesList
import shgardi.lib.wallet.domain.entity.responses.GetUserClaimResponse

interface WalletServices {

    @GET("payments/api/1/PaymentSetting/ClaimRequestType")
    suspend fun getAvailableClaims(): AvailableClaimsResponse

    @GET("payments/api/1/BankAccount/page")
    suspend fun getBankAccount(
        @Query("PageIndex") PageIndex: Int=1,
        @Query("PageSize") PageSize: Int = 10000
    ): BankAccountsResponse

    @POST("payments/api/1.0/BankAccount/setAsPrimary")
    suspend fun setPrimaryBankAccount(@Body request: SetBankAccAsPrimaryModel): MakeBankAsPrimaryResponse

    @HTTP(method = "DELETE", path = "payments/api/1.0/BankAccount", hasBody = true)
    suspend fun deleteBankAccount(@Body request: SetBankAccAsPrimaryModel): MakeBankAsPrimaryResponse

    @POST("payments/api/1/BalanceClaim/UserClaimRequest")
    suspend fun makeClaimMoneyRequest(@Body request: UserClaimRequest): GetUserClaimResponse


    @POST("payments/api/1/BankAccount")
    suspend fun createBankAccount(@Body request: CreateBankAccountRequest): CreateBankAccountResponse


    @GET("payments/api/1/Bank/All")
    suspend fun getBanksList(@QueryMap map: HashMap<String, Any>): GetActiveBanksList?


    @GET("payments/api/1/Currency/GetActive")
    suspend  fun getActiveCurrencies(): GetActiveCurrenciesList?


}
