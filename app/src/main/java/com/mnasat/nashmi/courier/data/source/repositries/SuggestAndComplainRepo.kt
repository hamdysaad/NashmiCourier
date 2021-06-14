package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.model.complain_reasons.ComplainReasonsResponse
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.withTimeout
import retrofit2.Response
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException


class SuggestAndComplainRepo {

    private var repository: SuggestAndComplainRepo? = null

    val instance: SuggestAndComplainRepo?
        get() {
            if (repository == null) {
                repository = SuggestAndComplainRepo()
            }
            return repository
        }

    suspend fun sendComplain(complainsRequest: ComplainsRequest, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result =
                        ApiManager().networkInterface.complains(complainsRequest).await()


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
                val result = ApiManager().networkInterface.suggest(complainsRequest).await()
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
                val result = ApiManager().networkInterface.getOrdersId().await()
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


    var _complainReasonsListLiveData: MutableLiveData<ComplainReasonsResponse> = MutableLiveData()
    var complainReasonsLiveData: LiveData<ComplainReasonsResponse> = _complainReasonsListLiveData

    fun getComplainReasonsList(orderType: Int) {
        ApiManager().networkInterface.getComplainReasonsList(orderType)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<ComplainReasonsResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        //    disposables.add(d)
                    }

                    override fun onNext(response: Response<ComplainReasonsResponse>) {
                        val banksListResponse = response.body()
                        _complainReasonsListLiveData.postValue(banksListResponse)

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }
                })
    }


}