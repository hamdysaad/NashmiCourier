package base.shgardi.basestructure.data.finance.money_transfer.data_source

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data.finance.FinanceServices
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import base.shgardi.basestructure.domain.finance.money_transfer.entity.ConfirmTransferRequest
import javax.inject.Inject

class MoneyTransferRemoteDataSource @Inject constructor(
    private val apiService: FinanceServices
) {
    suspend fun confirmTransfer(request: ConfirmTransferRequest): Resource<AppBaseResponse?> =
        remoteDataLayerOf { apiService.confirmTransfer(request) }.run()

    suspend fun resendOtpTransfer(id: String): Resource<AppBaseResponse?> =
        remoteDataLayerOf { apiService.resendOtpTransfer(id) }.run()

}