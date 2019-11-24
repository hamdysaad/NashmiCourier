package com.mnasat.nashmi.courier.ui.supportChat.ui.sessionFragment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.model.chat_support.chat_sessions.ChatSessionsResponse
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Response


class SupportChatSessionsRepo {
    private var repository: SupportChatSessionsRepo? = null


    var _chatSessionsListLiveData: MutableLiveData<ChatSessionsResponse> = MutableLiveData()
    var chatSessionsLiveData: LiveData<ChatSessionsResponse> = _chatSessionsListLiveData

    fun getChatSessionsList() {
        ApiManager().networkInterface.getChatSessions()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<ChatSessionsResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {

                    }

                    override fun onNext(response: Response<ChatSessionsResponse>) {
                        val chatSessionsResponse = response.body()
                        _chatSessionsListLiveData.postValue(chatSessionsResponse)

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }
                })

    }


}