package com.mnasat.nashmi.courier.presentation.supportchatlist

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.repositories.repositries.SupportChatSessionsRepo
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SupportChatSessionsViewModel @Inject constructor(
    val chatRepo: SupportChatSessionsRepo
) : ViewModel() {

    val chatSessionsLiveData = MutableLiveData<NetworkResource<List<ChatSessionsResponse>?>>()
    fun getChatSessionsList() {
        chatSessionsLiveData.postValue(NetworkResource(Status.LOADING))
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val chatSessionsResponse = chatRepo.getChatSessionsListAsync().await()
                if (chatSessionsResponse.status.equals(STATUS_SUCCESS, true))
                    chatSessionsLiveData.postValue(
                        NetworkResource(
                            Status.SUCCESS,
                            data = chatSessionsResponse.response
                        )
                    )
                else
                    chatSessionsLiveData.postValue(
                        NetworkResource(
                            Status.ERROR,
                            message = chatSessionsResponse.message
                        )
                    )
            } catch (e: Exception) {
                chatSessionsLiveData.postValue(NetworkResource(Status.ERROR))

            }
        }
    }
}