package base.shgardi.basestructure.domain.repositories

import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.MoneyTransferConfigurationsDto
import base.shgardi.basestructure.data.service.response.MoneyTransferConfigurationsListDto
import base.shgardi.basestructure.data.service.response.PaymentResponseDto
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.wallet.WalletValueDto


interface FinanceRepository {

    suspend  fun  getAvailableWalletAmount(): Resource<WalletValueDto?>

    suspend  fun getCheckoutProvider (request: PaymentRequestDto) : Resource<PaymentResponseDto?>

}
