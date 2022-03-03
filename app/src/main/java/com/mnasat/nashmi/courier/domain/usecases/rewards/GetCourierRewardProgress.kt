package com.mnasat.nashmi.courier.domain.usecases.rewards

import android.util.Log
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.mapToRewardUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class GetCourierRewardProgress(private val repository: FinanceRepository) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default): Flow<Resource<CourierRewardItemUiState>> {
        return flow {
            emit(Resource.loading())
            val result = repository.getCourierRewardProgress()
            Log.e("invoke", "invoke: ${result.response}")
            emit(
                Resource(
                    status = Status.SUCCESS,
                    data = result.response?.mapToRewardUiState(),
                    message = result.getMessageError()
                )
            )
        }.flowOn(dispatcher)
    }

}