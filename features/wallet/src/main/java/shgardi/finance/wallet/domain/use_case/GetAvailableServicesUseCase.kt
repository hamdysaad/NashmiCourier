package shgardi.finance.wallet.domain.use_case

import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class GetAvailableServicesUseCase @Inject constructor(
    val repository: WalletRepository
) {
    fun invoke(
        dispatcher: CoroutineDispatcher
    ): Flow<NetworkResource<AvailableClaimsResponse?>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.getAvailableClaims())
        }.flowOn(dispatcher)
    }
}
