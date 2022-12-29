package base.shgardi.basestructure.domain.base_donation.use_case

import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import base.shgardi.basestructure.online_payment.PaymentTypeEnum
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetOnlinePaymentProviderCheckout @Inject constructor(
    private val financeRepository: WalletRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        amount: Float,
        methodType: Int,
        partnerId: String
    ): Flow<Resource<String>> {
        return flow {
            emit(Resource.loading(null))
            val requestDto = PaymentRequestDto(
                amount = amount,
                donationPartnerId = partnerId,
                methodType = methodType,
                paymentType = PaymentTypeEnum.Online.value,
                balanceClaimType = 4
            )
            val response = financeRepository.getCheckoutProvider(requestDto)
            emit(
                Resource(
                    data = response.data?.response?.providerCheckoutId,
                    status = Status.SUCCESS,
                    message = response.message
                )
            )
        }.flowOn(dispatcher)
    }


}