package com.mnasat.nashmi.courier.revamp.order.order_process

import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import retrofit2.Response
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class OrderProcessRepo: BaseRepository() {

    private val disposables = CompositeDisposable()
    private var getOrderStatusResponse = GetOrderStatusResponse()

    companion object {
        var orderStatusCounter = 0
    }
    suspend fun getSettings(storeId: String, type: Int): Any {
        return callApi(call = {
            ApiManager().networkInterface.getSettings(storeId, type).await()
        })
    }
    fun getOrderStatus(): GetOrderStatusResponse {
        ApiManager().networkInterface.getOrderStatus()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetOrderStatusResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<GetOrderStatusResponse>) {
                        val statusCode = response.code()
                        if (statusCode != 400 && statusCode != 401) {
                            getOrderStatusResponse = response.body() as GetOrderStatusResponse
                            orderStatusCounter = 0
                        } else {
                            orderStatusCounter++
                            /*  if (orderStatusCounter < 2)
                                  getOrdersPerYear()*/
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

        return getOrderStatusResponse
    }


    suspend fun rateUser(rateUserModel: RateUserModel, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.rateUser(rateUserModel).await()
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
        } catch (e: TimeoutCancellationException) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        }

    }

}