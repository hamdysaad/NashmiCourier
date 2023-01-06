package base.shgardi.basestructure.domain.finance.wallet.use_case

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.wallet.entity.MoneyTransferConfigModel
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetMoneyTransferConfigurationsUseCase @Inject constructor(
    private val repository: WalletRepository
) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default): Flow<Resource<MoneyTransferConfigModel?>> =
        flow<Resource<MoneyTransferConfigModel?>> {
            emit(Resource.loading(null))
            val response = repository.getWalletMoneyTransferConfig()
            emit(Resource.success(response.data))
        }.flowOn(dispatcher)

}