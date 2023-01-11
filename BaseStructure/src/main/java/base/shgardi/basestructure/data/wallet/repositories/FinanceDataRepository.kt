package base.shgardi.basestructure.data.wallet.repositories

import base.shgardi.basestructure.wallet.WalletValueDto
import base.shgardi.basestructure.data.chat.datasources.RemoteFinanceDataSource
import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.MoneyTransferConfigurationsDto
import base.shgardi.basestructure.data.service.response.MoneyTransferConfigurationsListDto
import base.shgardi.basestructure.data.service.response.PaymentResponseDto
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.repositories.FinanceRepository


class FinanceDataRepository(val apiService: RemoteFinanceDataSource) : FinanceRepository {


    override suspend fun getAvailableWalletAmount(): Resource<WalletValueDto?> {
        return apiService.getWalletAmount()
    }

    override suspend fun getCheckoutProvider(request: PaymentRequestDto): Resource<PaymentResponseDto?> {
        return apiService.addPaymentOperation(request)
    }



}
