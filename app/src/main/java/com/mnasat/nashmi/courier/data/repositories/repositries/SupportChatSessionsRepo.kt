package com.mnasat.nashmi.courier.data.repositories.repositries

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import kotlinx.coroutines.Deferred
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class SupportChatSessionsRepo @Inject constructor(private val apiServices: ApiServices) {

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