package base.shgardi.basestructure.domain.finance.wallet.use_case

import base.shgardi.basestructure.data.service.requests.ChargeWalletWithCodeRequest
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class ChargeWalletWithCodeUseCase @Inject constructor(
    private val repository: WalletRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        code: String
    ): Flow<Resource<ChargeWalletWithCodeModel?>> =
        flow {
            emit(Resource.loading(null))
            val result = repository.chargeWalletWithCode(ChargeWalletWithCodeRequest(code))
            emit(result)
        }.flowOn(dispatcher)
}