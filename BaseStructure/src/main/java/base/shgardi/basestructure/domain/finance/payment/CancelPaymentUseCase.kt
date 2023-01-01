package base.shgardi.basestructure.domain.finance.payment

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.online_payment.PaymentRepo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import timber.log.Timber

class CancelPaymentUseCase @Inject constructor(
    private val paymentRepo: PaymentRepo) {

    fun invoke(
        checkoutId: String,
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) =
        flow {
            emit(Resource.loading())
            val result = paymentRepo.cancelCheckPaymentResult(checkoutId)
            Timber.e("responseResource : $result")
            emit(
                Resource(
                    status = result.status,
                    data = result.status == Status.SUCCESS,
                    dataLayerError = result.dataLayerError
                )
            )
        }.flowOn(dispatcher)

}