package com.mnasat.nashmi.courier.ui.fragment.orderprocess

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.direction.Step
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.GOOGLE_MAPS_DIRECTIONS_API
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.DriverStatusResponse
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderProcessRepo {

    private val disposables = CompositeDisposable()
    private var getOrderStatusResponse = GetOrderStatusResponse()

    companion object {
        var orderStatusCounter = 0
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
                                getOrderStatus()*/
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

        return getOrderStatusResponse
    }


}