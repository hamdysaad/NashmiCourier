package com.mnasat.nashmi.courier.ui.fragment.notifications

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.repo.remote.retrofit.dto.Notifications.NotificationsResponse

class NotificationsViewModel : ViewModel() {

    private val PageIndex = 0
    private val PageSize = 20

    val notificationsResponse = MutableLiveData<NotificationsResponse>()
    val errorMesage = MutableLiveData<String>()

    suspend fun getNotifications() {
        if (NetworkingUtils.isNetworkConnected) {
            val response = ApiManager().networkInterface.getNotifications(/*PageIndex, PageSize*/).await()
            if (response.isSuccessful) {
                notificationsResponse.postValue(response.body())
            } else {
                errorMesage.postValue(response.message())
            }
        }
    }

}