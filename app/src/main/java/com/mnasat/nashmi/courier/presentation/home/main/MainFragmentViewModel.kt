package com.mnasat.nashmi.courier.presentation.home.main


import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.responses.DriverOrderResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetIsActiveResponse
import com.mnasat.nashmi.courier.presentation.models.SelectedTabModel
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.presentation.utiles.SOCKET_ERROR
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainFragmentViewModel(
    val signalRService: SignalRService,
    val repo: MainFragmentRepo
) : ViewModel() {

    val selectedTab = MutableLiveData<SelectedTabModel>()

    fun setSelectedTab(pos: Int) {
        selectedTab.value = SelectedTabModel(pos)
    }

    val isDriverActiveLiveData = MutableLiveData<GetIsActiveResponse>()
    val isDriveActiveError = MutableLiveData<Int>()


    val errorMessage = MutableLiveData<String>()

    //socket observers
    val socketErrorLiveData = MutableLiveData<String>()


    val orderReceivedLiveData = MutableLiveData<DriverOrderResponse>()

    val orderStatusResponse = MutableLiveData<JsonObject>()
    var isOrderCanceled = MutableLiveData<Boolean>()

    fun listenSocketMethods() {
        listenSocketError()
    }

    private fun listenSocketError() {
        signalRService.subscribe<JsonObject>(SOCKET_ERROR, Action1 {
            val errorMessage = it.get("message").asString
            socketErrorLiveData.postValue(errorMessage)
        })
    }

    fun isDriverActive() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.isDriverActive()) {
                is APICallResult.Success<*> -> {
                    isDriverActiveLiveData.postValue(response.data as GetIsActiveResponse)
                }

                is APICallResult.Error<*> -> {
                    isDriveActiveError.postValue(response.toErrorMessage())
                }
            }

        }
    }


    fun refresh() {
        selectedTab.value = SelectedTabModel(selectedTab.value?.tab ?: 0)

    }

    fun initViewPagerSelection() {

        viewModelScope.launch {

            val count = repo.getNewRunningOrdersCount()

            if (count > 0) {
                if (NotificationPrefs.getNotificationType() == NotificationType.NEW_ORDER) {
                    NotificationPrefs.clear()
                    return@launch
                }
                setSelectedTab(1)
                return@launch
            }

            if (getAppLanguage() == "en-US") {
                setSelectedTab(0)
            } else {
                setSelectedTab(2)
            }
        }


    }
}