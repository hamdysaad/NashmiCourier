package base.shgardi.basestructure.data.chat.datasources

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.PaymentResponseDto
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import base.shgardi.basestructure.wallet.WalletValueDto
import javax.inject.Inject

class RemoteFinanceDataSource @Inject constructor(
    private val apiService: BaseApiService
) {

    suspend fun getWalletAmount(): Resource<WalletValueDto?> =
        remoteDataLayerOf {
            apiService.getWalletValueV2()
        }.run()


    suspend fun addPaymentOperation(request: PaymentRequestDto): Resource<PaymentResponseDto?> =
        remoteDataLayerOf {
            apiService.paymentOnLine(request)
        }.run()


}