package com.mnasat.nashmi.courier.presentation.home.main


import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.APICallResult
import base.shgardi.basestructure.domain.usecaes.socket.SocketErrorListenerUseCase
import base.shgardi.basestructure.data_layer.toErrorMessage
import com.mnasat.nashmi.courier.data.repositories.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.responses.GetIsActiveResponse
import com.mnasat.nashmi.courier.presentation.models.SelectedTabModel
import com.mnasat.nashmi.courier.socket.CourierSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainFragmentViewModel(
    val socket: CourierSocket,
    val repo: MainFragmentRepo,
    val socketErrorListenerUseCase: SocketErrorListenerUseCase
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

    fun listenSocketMethods() {
        listenSocketError()
    }

    private fun listenSocketError() {
       /* socket.socketErrorHandler.asLiveData().observeForever {
            socketErrorLiveData.postValue(it?.getMessage())
        }

        socketErrorListenerUseCase.subscribe{
            socket.socketErrorHandler.tryEmit(it)
        }*/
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
}