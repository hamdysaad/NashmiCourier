package com.mnasat.nashmi.courier.presentation.notifications

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.models.responses.NotificationsItem
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.source.repositries.NotificationsRepo
import com.mnasat.nashmi.courier.presentation.utiles.groupNotificationsByDate
import com.mnasat.nashmi.courier.domain.models.responses.NotificationsResponse
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
@Deprecated("")
class NotificationsViewModel : ViewModel() {

    private var page = 0
    private val size = 10
    val hasNextPage: MutableLiveData<Boolean> = MutableLiveData()

    val isRequesting = MutableLiveData<Boolean>()
    private var repo = NotificationsRepo()

    internal val extractedItems =
            SingleLiveEvent<MutableMap<String, MutableList<NotificationsItem>>>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    fun getNotifications(pageIndex: Int = page, pageSize: Int = size) {
        Timber.d( "getNotifications viewModel triggered")

        page = pageIndex
        viewModelScope.launch {
            when (val response = repo.getNotifications(pageIndex, pageSize)) {
                is APICallResult.Success<*> -> {
                    Timber.d( "response success")
                    isRequesting.postValue(false)
                    extractedItems.postValue(
                            groupNotificationsByDate(
                                    (response.data as NotificationsResponse?)?.response?.items,page)
                    )
                    hasNextPage.value =
                            (response.data as NotificationsResponse?)?.response?.hasNextPage
                }

                is APICallResult.Error<*> -> {
                    Timber.d( "response error")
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