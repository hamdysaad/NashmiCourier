package com.mnasat.nashmi.courier.ui.supportChat.ui.sessionFragment

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ui.supportChat.ui.sessionFragment.SupportChatSessionsRepo
import com.mnasat.nashmi.model.chat_support.chat_sessions.ChatSessionsResponse

class SupportChatSessionsViewModel : ViewModel(){

    private var chatRepo = SupportChatSessionsRepo()

    var chatSessionsLiveData : LiveData<ChatSessionsResponse> = chatRepo.chatSessionsLiveData
    fun getChatSessionsList(){
        chatRepo.getChatSessionsList()
    }
}