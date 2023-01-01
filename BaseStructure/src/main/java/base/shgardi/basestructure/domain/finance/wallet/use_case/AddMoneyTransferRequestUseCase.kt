package base.shgardi.basestructure.domain.finance.wallet.use_case

import base.shgardi.basestructure.data.service.response.WalletTransferRequest
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.finance.wallet.entity.AddMoneyTransferRequestModel
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class AddMoneyTransferRequestUseCase @Inject constructor(
    val repository: WalletRepository
) {
    fun invoke(
        request: WalletTransferRequest,
        dispatcher: CoroutineDispatcher
    ): Flow<Resource<AddMoneyTransferRequestModel>> {
        return flow {
            emit(Resource.loading())
            val result = repository.addMoneyTransferRequest(request)
            emit(
                Resource(
                    status = if (result.data != null) Status.SUCCESS else Status.ERROR,
                    data = result.data,
                    message = result.message
                )
            )
        }.flowOn(dispatcher)
    }
}
