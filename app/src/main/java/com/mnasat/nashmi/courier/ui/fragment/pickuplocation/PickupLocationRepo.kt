package com.mnasat.nashmi.courier.ui.fragment.pickuplocation


import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.DriverStatusResponse

import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import io.reactivex.disposables.CompositeDisposable
import retrofit2.Response


class PickupLocationRepo {

    var driverStatusResponse = DriverStatusResponse()
    var mLDDriverStatusResponse = MutableLiveData<DriverStatusResponse>()
    private val disposables = CompositeDisposable()
    var isError = false
    var mldIsDriverStatusChanged = MutableLiveData<Boolean>()

    var count = 0
    fun getDriverStatus(responseListener: ResponseListener)/*: MutableLiveData<DriverStatusResponse>*/ {

        ApiManager().networkInterface.getDriverStatus()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<DriverStatusResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<DriverStatusResponse>) {
                        val statusCode = response.code()
                        if (statusCode == 200) {
                            driverStatusResponse = response.body() as DriverStatusResponse
                            mLDDriverStatusResponse.postValue(driverStatusResponse)
                            responseListener.onSuccess(response)
                        }
                        else if(statusCode != 400 && statusCode != 401) {
                            if (count < 2)
                                getDriverStatus(responseListener)
                        }else{
                            responseListener.onFailure(response)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                        isError = true
                    }

                })

//        return mLDDriverStatusResponse

    }


    /*
     * type = 1 --> change driver status
     * type = 2 --> get driver status
     */

    fun getDriverStatusError():Boolean{
        return isError
    }


    fun changeDriverStatus(driverStatusModel: ChangeDriverStatusModel, type: Int): DriverStatusResponse {
        ApiManager().networkInterface.postDriverStatus(driverStatusModel)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<DriverStatusResponse>> {
                    override fun onComplete() {
                        mldIsDriverStatusChanged.postValue(true)
                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)

                    }

                    override fun onNext(response: Response<DriverStatusResponse>) {
                        val statusCode = response.code()
                        if (statusCode != 400 && statusCode != 401) {
                            driverStatusResponse = response.body() as DriverStatusResponse
                            mldIsDriverStatusChanged.postValue(false)
                        } else {
                            changeDriverStatus(driverStatusModel, type)
                            mldIsDriverStatusChanged.postValue(true)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                        mldIsDriverStatusChanged.postValue(false)
                    }

                })

        return driverStatusResponse

    }

    fun getDriverStatusChange():MutableLiveData<Boolean>{
        return mldIsDriverStatusChanged
    }


    fun clearDisposables() {
        disposables.dispose()
    }


}

