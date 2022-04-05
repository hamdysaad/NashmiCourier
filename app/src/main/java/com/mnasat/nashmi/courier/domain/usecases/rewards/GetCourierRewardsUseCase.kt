package com.mnasat.nashmi.courier.domain.usecases.rewards

import android.util.Log
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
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

class GetCourierRewardsUseCase(
    private val repository: FinanceRepository
) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default): Flow<Resource<List<CourierRewardItemUiState>>> =
        flow {
            emit(Resource.loading())
            val result = repository.getCourierRewards()
            Log.e("invoke", "invoke: ${result.toString()}", )
            emit(
                Resource(
                    status = Status.SUCCESS,
                    data = RewardItemsUiState().fromRewardDto(result.response).rewardsList,
                    message = result.getMessageError()
                )
            )
        }.catch {
            emit(Resource.error(null))
        }.flowOn(dispatcher)

}
