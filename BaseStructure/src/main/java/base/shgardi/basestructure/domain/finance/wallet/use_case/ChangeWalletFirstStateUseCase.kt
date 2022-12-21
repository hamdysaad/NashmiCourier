package base.shgardi.basestructure.domain.finance.wallet.use_case

import base.shgardi.basestructure.data.service.response.WalletFirstStat
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class ChangeWalletFirstStateUseCase @Inject constructor(
    val repository: WalletRepository
) {
    fun invoke(request: WalletFirstStat, dispatcher: CoroutineDispatcher): Flow<Resource<Boolean>> {
        return flow {
            emit(Resource.loading())
            val result = repository.updateEnableWalletFirst(request)
            emit(
                Resource(
                    status = if (result.data != null) Status.SUCCESS else Status.ERROR,
                    data = result.data?.response?.enableWalletFirst,
                    message = result.message
                )
            )
        }.flowOn(dispatcher)
    }
}