package com.mnasat.nashmi.courier.presentation.supportchatlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.domain.models.responses.GetChatSessionsResponse
import com.mnasat.nashmi.courier.data.source.repositries.SupportChatSessionsRepo

class SupportChatSessionsViewModel : ViewModel(){

    private var chatRepo = SupportChatSessionsRepo()

    var getChatSessionsLiveData : LiveData<GetChatSessionsResponse> = chatRepo.getChatSessionsLiveData
    fun getChatSessionsList(){
        chatRepo.getChatSessionsList()
    }
}