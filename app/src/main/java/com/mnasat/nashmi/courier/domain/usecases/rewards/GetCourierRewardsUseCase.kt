package com.mnasat.nashmi.courier.domain.usecases.rewards

import android.util.Log
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardItemsUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.fromRewardDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetCourierRewardsUseCase  @Inject constructor(
    private val repository: FinanceRepository
) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default): Flow<NetworkResource<List<CourierRewardItemUiState>>> =
        flow {
            emit(NetworkResource.loading())
            val result = repository.getCourierRewards()
            emit(
                NetworkResource(
                    status = Status.SUCCESS,
                    data = RewardItemsUiState().fromRewardDto(result.response).rewardsList,
                    message = result.getMessageError()
                )
            )
        }.catch {
            emit(NetworkResource.error(null))
        }.flowOn(dispatcher)

}
