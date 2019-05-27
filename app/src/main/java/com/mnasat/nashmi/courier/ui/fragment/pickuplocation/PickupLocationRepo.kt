package com.mnasat.nashmi.courier.ui.fragment.pickuplocation


import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.direction.Step
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.DriverStatusResponse

import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import io.reactivex.disposables.CompositeDisposable
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class PickupLocationRepo {

    var driverStatusResponse = DriverStatusResponse()
    var mLDDriverStatusResponse = MutableLiveData<DriverStatusResponse>()
    private val disposables = CompositeDisposable()
    var isError = false
    var mldIsDriverStatusChanged = MutableLiveData<Boolean>()

    var count = 0
    fun getDriverStatus(responseListener: ResponseListener) {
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


    fun changeDriverStatus(driverStatusModel: ChangeDriverStatusModel, type: Int,responseListener: ResponseListener)/*: DriverStatusResponse*/ {
        ApiManager().networkInterface.postDriverStatus(driverStatusModel)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<DriverStatusResponse>> {
                    override fun onComplete() {
//                        mldIsDriverStatusChanged.postValue(true)
                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)

                    }

                    override fun onNext(response: Response<DriverStatusResponse>) {
                        when (response.code()) {
                            400, 401 -> {
                                driverStatusResponse = response.body() as DriverStatusResponse
/*
                                mldIsDriverStatusChanged.postValue(false)
*/
                                changeDriverStatus(driverStatusModel, type,responseListener)
                                responseListener.onFailure(response)

                            }
                            200 -> {
                               /* mldIsDriverStatusChanged.postValue(true)*/
                                responseListener.onSuccess(response)
                            }
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                        responseListener.onFailure()
                       /* mldIsDriverStatusChanged.postValue(false)*/
                    }

                })

        /*return driverStatusResponse*/

    }

    fun getDriverStatusChange():MutableLiveData<Boolean>{
        return mldIsDriverStatusChanged
    }




    fun getDirectionsTo(origin: String, destination: String, key: String): LiveData<Direction> {
        val data = MutableLiveData<Direction>()
        ApiManager().networkInterface.getDirectionTo(ApiUrls.GOOGLE_MAPS_DIRECTIONS_API,origin, destination, key)
                .enqueue(object : Callback<Direction> {
                    override fun onResponse(call: Call<Direction>, response: Response<Direction>) {
                        if (response.isSuccessful) {
                            data.value = response.body()
                        }
                    }

                    override fun onFailure(call: Call<Direction>, t: Throwable) {
                        data.value = null
                    }
                })
        return data
    }


    fun getPolyline(direction: Direction?): LiveData<ArrayList<String>> {
        val list = ArrayList<Step>()
        val polyline = MutableLiveData<ArrayList<String>>()
        var polylineArray: ArrayList<String>? = null

        if (direction != null && direction.status.equals("OK")) {
            val count = direction.routes[0].legs[0].steps.size
            val array = arrayOfNulls<Step>(direction.routes[0].legs[0].steps.size)
            list.addAll(direction.routes[0].legs[0].steps)
            val steps = list.toArray(array)

            polylineArray = ArrayList(count)
            for (i in 0 until count) {
                polylineArray[i] = steps[i]?.polyline!!.points
            }
        }
        polyline.value = polylineArray
        return polyline
    }


    fun clearDisposables() {
        disposables.dispose()
    }


}

