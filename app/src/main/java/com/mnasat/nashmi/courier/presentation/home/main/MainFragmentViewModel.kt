package com.mnasat.nashmi.courier.presentation.home.main


import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.repositories.repositries.HitMapRepository
import com.mnasat.nashmi.courier.domain.models.responses.GetIsActiveResponse
import com.mnasat.nashmi.courier.presentation.models.SelectedTabModel
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainFragmentViewModel @Inject constructor(
    val socket: CourierSocket,
    val repo: HitMapRepository
) : ViewModel() {

    val selectedTab = MutableLiveData<SelectedTabModel>()

    val isDriverActiveLiveData = MutableLiveData<GetIsActiveResponse>()
    val isDriveActiveError = MutableLiveData<Int>()

    val errorMessage = MutableLiveData<String>()

    fun listenSocketMethods() {
    }

    fun refresh() {
        selectedTab.value = SelectedTabModel(selectedTab.value?.tab ?: 0)
    }
}