package com.mnasat.nashmi.courier.ui.activity.main

import android.arch.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.observers.DisposableSingleObserver
import io.reactivex.schedulers.Schedulers
import retrofit2.Response

class MainActivityRepo {
    private val mDisposable = CompositeDisposable()
    var driverStateResponse = GetDriverOrderStatesResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse>()


     fun getDriverStates(): MutableLiveData<GetDriverOrderStatesResponse> {

        mDisposable.add(ApiManager().networkInterface.getDriverState()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableSingleObserver<Response<GetDriverOrderStatesResponse>>() {
                    override fun onSuccess(responseDriver: Response<GetDriverOrderStatesResponse>) {
                        if (responseDriver.code() == 200) {
                            driverStateResponse = responseDriver.body() as GetDriverOrderStatesResponse
                            mLDDriverStateResponse.postValue(driverStateResponse)
                        }/*else if(responseDriver.code() == 400 || responseDriver.code() == 401){
                            getDriverStates()
                        }*/
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }

                }))

        return mLDDriverStateResponse
    }

}
