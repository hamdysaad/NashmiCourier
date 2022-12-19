package com.mnasat.nashmi.courier.presentation.confirmOrderWasReady

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.useCases.GetCourierWaitingTimeUseCase
import com.mnasat.nashmi.courier.data.models.responses.CourierWaitingTimeResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConfirmOrderWasReadyViewModel @Inject constructor(private val getCourierWaitingTimeUseCase: GetCourierWaitingTimeUseCase) :
    ViewModel() {

    private val _waitingTimeList =
        MutableStateFlow<Resource<List<UiState>?>>(Resource.loading())
    val waitingTimeList = _waitingTimeList.asStateFlow()

    init {
        viewModelScope.launch {
            getCourierWaitingTimeUseCase.invoke().collect { res ->
                _waitingTimeList.value = res.map { item ->
                    item?.response?.map {
                        UiState(it)
                    }
                }
            }
        }
    }
}