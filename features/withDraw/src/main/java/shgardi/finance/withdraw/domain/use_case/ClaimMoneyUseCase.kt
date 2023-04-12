package shgardi.finance.withdraw.domain.use_case

import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import shgardi.finance.withdraw.domain.entity.UserClaimModel
import shgardi.finance.withdraw.domain.entity.UserClaimRequest
import shgardi.finance.withdraw.domain.repository.WithDrawRepository
import javax.inject.Inject

class ClaimMoneyUseCase @Inject constructor(
    val repository: WithDrawRepository
) {
    fun invoke(
        request: UserClaimRequest,
        dispatcher: CoroutineDispatcher
    ): Flow<NetworkResource<UserClaimModel>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.claimMoney(request))
        }.flowOn(dispatcher)
    }
}
