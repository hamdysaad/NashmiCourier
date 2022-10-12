package com.mnasat.nashmi.courier.presentation.supportchat

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.domain.models.requests.SendMessageRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class SupportSocketViewModel @Inject constructor() : ViewModel() {

    val receivedMessage = MutableLiveData<JsonObject>()
    val closedSession = MutableLiveData<String>()


    fun listenReceiveMessage() {
    }

    fun sendMessage(request: SendMessageRequest) {
    }


    fun listenCloseSession() {
    }
}