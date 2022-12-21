package base.shgardi.basestructure.data.finance

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data.finance.wallet.dto.transaction.TransactionHistoryResponse
import base.shgardi.basestructure.data.finance.wallet.dto.walletconfig.WalletChargeConfigurationsDto
import base.shgardi.basestructure.data.service.requests.ChargeWalletWithCodeRequest
import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.ChargeWalletWithCodeDto
import base.shgardi.basestructure.data.service.response.PaymentResponseDto
import base.shgardi.basestructure.data.service.response.WalletFirstStat
import base.shgardi.basestructure.data.service.response.WalletFirstStateDto
import base.shgardi.basestructure.domain.finance.money_transfer.entity.ConfirmTransferRequest
import retrofit2.http.*

interface FinanceServices {
    //// make all payment operations (charge wallet , payment online and payment wallet
    @POST("/npay/api/1/Checkout/Pay")
    suspend fun paymentOnLine(@Body paymentRequest: PaymentRequestDto): PaymentResponseDto?

    @GET("/nwallet/api/1/NWallet/TransactionsByYearMonth")
    suspend fun getWalletTransaction(
            @Query("PageIndex") PageIndex: Int,
            @Query("PageSize") PageSize: Int
    ): TransactionHistoryResponse


    /// get available wallet range
    @GET("npay/api/1/WalletChargingConfigurations/UserType")
    suspend fun getWalletChargingConfigurations(): WalletChargeConfigurationsDto

    @POST("/loyalty/api/2/WalletChargingCodes/charge")
    suspend fun chargeWalletWithCode(
            @Body code: ChargeWalletWithCodeRequest
    ): ChargeWalletWithCodeDto

    @GET("npay/api/1/WalletChargingConfigurations/userWalletFirst")
    suspend fun getWalletFirstState(): WalletFirstStateDto

    @PUT("npay/api/1/WalletChargingConfigurations/userWalletFirst")
    suspend fun updateWalletFirstState(@Body request: WalletFirstStat): WalletFirstStateDto

    @POST("payments/api/1/WalletMoneyTransfers/Confirm")
    suspend fun confirmTransfer(@Body request: ConfirmTransferRequest): AppBaseResponse

    @POST("payments/api/1/WalletMoneyTransfers/ReSendOTPTokenn/{id}")
    suspend fun resendOtpTransfer(@Path("id") id: String): AppBaseResponse


}
