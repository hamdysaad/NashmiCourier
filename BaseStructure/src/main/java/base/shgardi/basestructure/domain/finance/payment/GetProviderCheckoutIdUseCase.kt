package base.shgardi.basestructure.domain.finance.payment

import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.repositories.FinanceRepository
import base.shgardi.basestructure.online_payment.PaymentTypeEnum
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetProviderIdForChargeWalletUseCase @Inject constructor(
    private val financeRepository: FinanceRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        amount: Float,
        paymentType: Int
    ): Flow<Resource<Pair<String?, String?>>> {
        return flow {
            emit(Resource.loading(null))
            val requestDto = PaymentRequestDto(
                amount = amount,
                paymentType = PaymentTypeEnum.Online.value,
                methodType = paymentType,
                balanceClaimType = ProvidersTypeEnum.HYPER_PAY.value
            )
            val response = financeRepository.getCheckoutProvider(requestDto)
            emit(
                Resource(
                    data = response.data?.response?.let {
                        Pair(it.providerCheckoutId, it.checkoutId)
                    },
                    status = Status.SUCCESS,
                    message = response.message
                )
            )
        }.flowOn(dispatcher)
    }


}