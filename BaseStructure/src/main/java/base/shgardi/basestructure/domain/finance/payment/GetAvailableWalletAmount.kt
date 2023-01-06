package base.shgardi.basestructure.domain.finance.payment

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.repositories.FinanceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetAvailableWalletAmount @Inject constructor(
    private val financeRepository: FinanceRepository
) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default): Flow<Resource<String>> {
        return flow {
            emit(Resource.loading(null))
            val response = financeRepository.getAvailableWalletAmount()
            emit(
                Resource(
                    data = response.data?.response?.balance,
                    status = response.status,
                    message = response.message
                )
            )
        }.flowOn(dispatcher)
    }


}