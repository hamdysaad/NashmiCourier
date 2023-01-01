package base.shgardi.basestructure.domain.finance.wallet.use_case

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetWalletFirstStateUseCase @Inject constructor(
    val repository: WalletRepository
) {

    fun invoke(dispatcher: CoroutineDispatcher): Flow<Resource<Boolean>> {
        return flow {
            emit(Resource.loading())
            val result = repository.getEnableWalletFirst().data
            emit(
                Resource(
                    status = if (result != null) Status.SUCCESS else Status.ERROR,
                    data = result?.response?.enableWalletFirst,
                    message = result?.errorMessage
                )
            )
        }.flowOn(dispatcher)
    }
}