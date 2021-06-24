package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.data.remote.ApiEndpointInterface
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.domain.models.responses.GetComplainReasonsResponse
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.ComplainReasonsResponse
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.withTimeout
import retrofit2.Response
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException


class SuggestAndComplainRepo(private val apiService : ApiEndpointInterface) {



    suspend fun sendComplain(complainsRequest: ComplainsRequest, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result =
                        ApiManager().networkInterface.complainsAsync(complainsRequest).await()


                when {
                    result.code() == 200 -> responseListener.onSuccess(result)
                    result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
                    else -> responseListener.onFailure(result)
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        }
    }


    suspend fun sendSuggest(complainsRequest: ComplainsRequest, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.suggestAsync(complainsRequest).await()
                when {
                    result.code() == 200 -> responseListener.onSuccess(result)
                    result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
                    else -> responseListener.onFailure(result)
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        }

    }

    suspend fun getOrdersIds(responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getOrdersIdAsync().await()
                when {
                    result.code() == 200 -> responseListener.onSuccess(result)
                    result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
                    else -> responseListener.onFailure(result)
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        }

    }


    var _Get_complainReasonsListLiveData: MutableLiveData<GetComplainReasonsResponse> = MutableLiveData()
    var getComplainReasonsLiveData: LiveData<GetComplainReasonsResponse> = _Get_complainReasonsListLiveData

    fun getComplainReasonsListAsync(orderType: Int): Deferred<BaseResponse<List<ComplainReasonsResponse>?>> {
       return apiService.getComplainReasonsListAsync(orderType)


//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(object : Observer<Response<GetComplainReasonsResponse>> {
//                    override fun onComplete() {
//
//                    }
//
//                    override fun onSubscribe(d: Disposable) {
//                        //    disposables.add(d)
//                    }
//
//                    override fun onNext(responseGet: Response<GetComplainReasonsResponse>) {
//                        val banksListResponse = responseGet.body()
//                        _Get_complainReasonsListLiveData.postValue(banksListResponse)
//
//                    }
//
//                    override fun onError(e: Throwable) {
//                        e.printStackTrace()
//                    }
//                })
    }


}