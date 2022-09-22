package com.mnasat.nashmi.courier.presentation.supportchatlist

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.repositories.repositries.SupportChatSessionsRepo
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SupportChatSessionsViewModel @Inject constructor(
    val chatRepo: SupportChatSessionsRepo
) : ViewModel() {

    val chatSessionsLiveData = MutableLiveData<Resource<List<ChatSessionsResponse>?>>()
    fun getChatSessionsList() {
        chatSessionsLiveData.postValue(Resource(Status.LOADING))
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val chatSessionsResponse = chatRepo.getChatSessionsListAsync().await()
                if (chatSessionsResponse.status.equals(STATUS_SUCCESS, true))
                    chatSessionsLiveData.postValue(
                        Resource(
                            Status.SUCCESS,
                            data = chatSessionsResponse.response
                        )
                    )
                else
                    chatSessionsLiveData.postValue(
                        Resource(
                            Status.ERROR,
                            message = chatSessionsResponse.message
                        )
                    )
            } catch (e: Exception) {
                chatSessionsLiveData.postValue(Resource(Status.ERROR))

            }
        }
    }
}