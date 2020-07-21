package com.mnasat.nashmi.courier.ui.fragment.notifications

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository


class NotificationsRepo : BaseRepository() {

    suspend fun getNotifications(pageIndex: Int, pageSize: Int): Any {
        return callApi(call = {
            ApiManager().networkInterface.getNotifications(pageIndex, pageSize).await()
        })
    }
}