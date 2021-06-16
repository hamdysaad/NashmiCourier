package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.GetChatSessionsResponse
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Response


class SupportChatSessionsRepo {

    var _Get_chatSessionsListLiveData: MutableLiveData<GetChatSessionsResponse> = MutableLiveData()
    var getChatSessionsLiveData: LiveData<GetChatSessionsResponse> = _Get_chatSessionsListLiveData

    fun getChatSessionsList() {
        ApiManager().networkInterface.getChatSessions()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<Response<GetChatSessionsResponse>> {
                override fun onComplete() {

                }

                override fun onSubscribe(d: Disposable) {

                }

                override fun onNext(responseGet: Response<GetChatSessionsResponse>) {
                    val chatSessionsResponse = responseGet.body()
                    _Get_chatSessionsListLiveData.postValue(chatSessionsResponse)

                }

                override fun onError(e: Throwable) {
                    e.printStackTrace()
                }
            })

    }


}