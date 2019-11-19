package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Response


class NearbyOrdersRepo {
    private var repository: NearbyOrdersRepo? = null


   /* var _nearbyOrdersLiveData: MutableLiveData<ChatSessionsResponse> = MutableLiveData()
    var nearbyOrdersLiveData: LiveData<ChatSessionsResponse> = _chatSessionsListLiveData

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
                        _nearbyOrdersLiveData.postValue(chatSessionsResponse)

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }
                })

    }*/


}