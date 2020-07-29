package com.mnasat.nashmi.courier.ui.fragment.notifications

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.utilis.groupNotificationsByDate
import com.mnasat.nashmi.repo.remote.retrofit.dto.Notifications.NotificationsResponse
import kotlinx.coroutines.launch

class NotificationsViewModel : ViewModel() {

    private var page = 0
    private val size = 10
    val hasNextPage: MutableLiveData<Boolean> = MutableLiveData()

    val isRequesting = MutableLiveData<Boolean>()
    private var repo = NotificationsRepo()

    internal val extractedItems =
            MutableLiveData<MutableMap<String, MutableList<NotificationsItem>>>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    fun getNotifications(pageIndex: Int = page, pageSize: Int = size) {
        Log.d("TestingNotify ", "getNotifications viewModel triggered")

        page = pageIndex
        viewModelScope.launch {
            when (val response = repo.getNotifications(pageIndex, pageSize)) {
                is APICallResult.Success<*> -> {
                    Log.d("TestingNotify ", "response success")
                    isRequesting.postValue(false)
                    extractedItems.postValue(
                            groupNotificationsByDate(
                                    (response.data as NotificationsResponse?)?.response?.items,
                                    page
                            )
                    )
                    hasNextPage.value =
                            (response.data as NotificationsResponse?)?.response?.hasNextPage
                }

                is APICallResult.Error<*> -> {
                    Log.d("TestingNotify ", "response error")

                    isRequesting.postValue(false)
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }

    fun findNextNotifications() {
        getNotifications(page + 1)
    }


}