package com.mnasat.nashmi.courier.ui.fragment.chat


import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository


class ChatFragmentRepo : BaseRepository() {
    suspend fun getChat(orderId: String): Any {
        return callApi(call = {
            ApiManager().networkInterface.getChats(orderId).await()
        })
    }
}
