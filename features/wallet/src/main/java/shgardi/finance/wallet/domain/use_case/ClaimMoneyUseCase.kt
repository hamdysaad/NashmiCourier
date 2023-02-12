package shgardi.finance.wallet.domain.use_case

import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class ClaimMoneyUseCase @Inject constructor(
    val repository: WalletRepository
) {
    fun invoke(
        request: UserClaimRequest,
        dispatcher: CoroutineDispatcher
    ): Flow<NetworkResource<UserClaimModel?>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.claimMoney(request))
        }.flowOn(dispatcher)
    }
}
