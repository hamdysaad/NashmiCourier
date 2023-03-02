package com.mnasat.nashmi.courier.data.repositories.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.domain.models.responses.ComplainResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetComplainReasonsResponse
import com.mnasat.nashmi.courier.presentation.home.main.ResponseListener
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.withTimeout
import retrofit2.Response
import java.net.ConnectException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException


class SuggestAndComplainRepo @Inject constructor(private val apiService: ApiServices) {


    suspend fun sendComplain(
        complainsRequest: ComplainsRequest,
        responseListener: ResponseListener
    ) {
        try {
            withTimeout(TIMEOUT) {
                val result = apiService.complainsAsync(complainsRequest).await()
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

            //old suggestion is deleted
//    suspend fun sendSuggest(
//        complainsRequest: ComplainsRequest,
//        responseListener: ResponseListener
//    ) {
//        try {
//            withTimeout(TIMEOUT) {
//                val result = apiService.suggestAsync(complainsRequest).await()
//                when {
//                    result.code() == 200 -> responseListener.onSuccess(result)
//                    result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
//                    else -> responseListener.onFailure(result)
//                }
//            }
//        } catch (e: RuntimeException) {
//            e.printStackTrace()
//        } catch (e: Throwable) {
//            e.printStackTrace()
//        } catch (e: SSLHandshakeException) {
//            e.printStackTrace()
//        } catch (e: UnknownHostException) {
//            e.printStackTrace()
//        } catch (e: SSLException) {
//            e.printStackTrace()
//        } catch (e: ConnectException) {
//            e.printStackTrace()
//        } catch (e: KotlinNullPointerException) {
//            e.printStackTrace()
//        }
//
//    }
//
//    suspend fun getOrdersIds(responseListener: ResponseListener) {
//        try {
//            withTimeout(TIMEOUT) {
//                val result = apiService.getOrdersIdAsync().await()
//                when {
//                    result.code() == 200 -> responseListener.onSuccess(result)
//                    result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
//                    else -> responseListener.onFailure(result)
//                }
//            }
//        } catch (e: RuntimeException) {
//            e.printStackTrace()
//        } catch (e: Throwable) {
//            e.printStackTrace()
//        } catch (e: SSLHandshakeException) {
//            e.printStackTrace()
//        } catch (e: UnknownHostException) {
//            e.printStackTrace()
//        } catch (e: SSLException) {
//            e.printStackTrace()
//        } catch (e: ConnectException) {
//            e.printStackTrace()
//        } catch (e: KotlinNullPointerException) {
//            e.printStackTrace()
//        }
//
//    }


    var _Get_complainReasonsListLiveData: MutableLiveData<GetComplainReasonsResponse> =
        MutableLiveData()
    var getComplainReasonsLiveData: LiveData<GetComplainReasonsResponse> =
        _Get_complainReasonsListLiveData

    fun getComplainReasonsListAsync(orderType: Int): Deferred<Response<ComplainResponse?>> {
        return apiService.getComplainReasonsListAsync(orderType)
    }


}