package com.mnasat.nashmi.courier.data.repositories.repositries

import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository


class NotificationsRepo : BaseRepository() {

    suspend fun getNotifications(pageIndex: Int, pageSize: Int): Any {
        return callApi(call = {
            ApiManager().networkInterface.getNotificationsAsync(pageIndex, pageSize).await()
        })
    }
}