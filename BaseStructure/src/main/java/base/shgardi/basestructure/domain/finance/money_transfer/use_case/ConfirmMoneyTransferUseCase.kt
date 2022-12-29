package base.shgardi.basestructure.domain.finance.money_transfer.use_case

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.money_transfer.entity.ConfirmTransferRequest
import base.shgardi.basestructure.domain.finance.money_transfer.repository.MoneyTransferRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class ConfirmMoneyTransferUseCase @Inject constructor(
    private val repository: MoneyTransferRepository
) {
    operator fun invoke(request: ConfirmTransferRequest, dispatcher: CoroutineDispatcher) =
        flow {
            emit(Resource.loading())
            val result = repository.confirmMoneyTransfer(request)
            emit(
                Resource(
                    status = result.status,
                    data = result.data,
                    message = result.message
                )
            )
        }.flowOn(dispatcher)

}