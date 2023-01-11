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

class GetWalletPaymentStatuesUseCase @Inject constructor(
    private val financeRepository: WalletRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        partnerId: String,
        amount: Float
    ): Flow<Resource<Boolean>> {
        return flow {
            emit(Resource.loading(null))
            val requestDto = PaymentRequestDto(
                amount = amount,
                paymentType = PaymentTypeEnum.NWallet.value,
                donationPartnerId = partnerId
            )
            val response = financeRepository.getCheckoutProvider(requestDto)
            emit(
                Resource(
                    data = response.status == Status.SUCCESS,
                    status = Status.SUCCESS,
                    message = response.message
                )
            )
        }.flowOn(dispatcher)
    }


}