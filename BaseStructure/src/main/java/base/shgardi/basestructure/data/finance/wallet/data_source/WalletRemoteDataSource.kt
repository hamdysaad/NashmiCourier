package base.shgardi.basestructure.data.finance.wallet.data_source

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data.finance.FinanceServices
import base.shgardi.basestructure.data.finance.wallet.dto.transaction.TransactionHistoryResponse
import base.shgardi.basestructure.data.finance.wallet.dto.walletconfig.WalletChargeConfigurationsDto
import base.shgardi.basestructure.data.service.requests.ChargeWalletWithCodeRequest
import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.*
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import javax.inject.Inject

class WalletRemoteDataSource @Inject constructor(
    private val apiServices: FinanceServices,
    private val baseApiService: BaseApiService
) {

    suspend fun addPaymentTransAction(paymentRequest: PaymentRequestDto): Resource<PaymentResponseDto?> =
        remoteDataLayerOf { apiServices.paymentOnLine(paymentRequest) }.run()

    suspend fun getWalletTransaction(
        pageIndex: Int,
        pageSize: Int
    ): Resource<TransactionHistoryResponse?> =
        remoteDataLayerOf { apiServices.getWalletTransaction(pageIndex, pageSize) }.run()


    suspend fun getWalletConfigurations(): Resource<WalletChargeConfigurationsDto?> =
        remoteDataLayerOf { apiServices.getWalletChargingConfigurations() }.run()


    suspend fun chargeWalletWithCode(code: ChargeWalletWithCodeRequest): Resource<ChargeWalletWithCodeDto?> =
        remoteDataLayerOf { apiServices.chargeWalletWithCode(code) }.run()

    suspend fun updateWalletFirstState(request: WalletFirstStat): Resource<WalletFirstStateDto?> =
        remoteDataLayerOf { apiServices.updateWalletFirstState(request) }.run()

    suspend fun getWalletFirstState(): Resource<WalletFirstStateDto?> =
        remoteDataLayerOf { apiServices.getWalletFirstState() }.run()

    suspend fun getTransferAmountConfigurations(): Resource<MoneyTransferConfigurationsListDto?> =
        remoteDataLayerOf { baseApiService.getMoneyTransferConfigurations() }.run()
    suspend fun addMoneyTransferRequest(request: WalletTransferRequest): Resource<AddWalletTransferRequestDto?> =
        remoteDataLayerOf { baseApiService.addWalletTransferRequest(request) }.run()


}
