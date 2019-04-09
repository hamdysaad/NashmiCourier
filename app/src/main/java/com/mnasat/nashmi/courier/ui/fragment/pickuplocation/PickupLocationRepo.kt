package com.mnasat.nashmi.courier.ui.fragment.pickuplocation


import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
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
    //    fun getDriverStatus(): DriverStatusResponse {
    fun getDriverStatus(): MutableLiveData<DriverStatusResponse> {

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
                        if (statusCode != 400 && statusCode != 401) {
                            driverStatusResponse = response.body() as DriverStatusResponse
                            mLDDriverStatusResponse.postValue(driverStatusResponse)
                        } else {
                            if (count < 2)
                                getDriverStatus()
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                        isError = true
                    }

                })

//        return driverStatusResponse

        return mLDDriverStatusResponse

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
//                        refreshToken(type, driverStatusModel)
                        mldIsDriverStatusChanged.postValue(false)
                    }

                })

        return driverStatusResponse

    }

    fun getDriverStatusChange():MutableLiveData<Boolean>{
        return mldIsDriverStatusChanged
    }


    /*fun refreshToken(type: Int, driverStatusModel: ChangeDriverStatusModel?): DriverStatusResponse {
        val refreshTokenModel = RefreshTokenModel()
        refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")

        ApiManager().networkInterface.refreshUserToken(refreshTokenModel)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<LoginResponse> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)

                    }

                    override fun onNext(loginResponse: LoginResponse) {

                        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, loginResponse?.response?.access_token)
                        FastSave.getInstance().saveString(REFRESH_TOKEN, loginResponse?.response?.refreshToken)

                        if (type == 1) {
                            if (driverStatusModel != null)
                                changeDriverStatus(driverStatusModel, type)
                        } else
                            getDriverStatus()

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

        return driverStatusResponse

    }*/

    fun clearDisposables() {
        disposables.dispose()
    }


}

