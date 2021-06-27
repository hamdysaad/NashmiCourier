package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetChatSessionsResponse
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Deferred
import retrofit2.Response


class SupportChatSessionsRepo(private val apiServices: ApiServices) {

    fun getChatSessionsListAsync(): Deferred<BaseResponse<List<ChatSessionsResponse>?>> {
      return   apiServices.getChatSessionsAsync()

//            .subscribeOn(Schedulers.io())
//            .observeOn(AndroidSchedulers.mainThread())
//            .subscribe(object : Observer<Response<GetChatSessionsResponse>> {
//                override fun onComplete() {
//
//                }
//
//                override fun onSubscribe(d: Disposable) {
//
//                }
//
//                override fun onNext(responseGet: Response<GetChatSessionsResponse>) {
//                    val chatSessionsResponse = responseGet.body()
//                    _Get_chatSessionsListLiveData.postValue(chatSessionsResponse)
//
//                }
//
//                override fun onError(e: Throwable) {
//                    e.printStackTrace()
//                }
//            })

    }


}