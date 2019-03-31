package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.arch.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import io.reactivex.Observable
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import io.reactivex.disposables.CompositeDisposable



class PickupLocationRepo {

    var driverStatusResponse: DriverStatusResponse? = null
    private val disposables = CompositeDisposable()

    fun getDriverStatus(): DriverStatusResponse {

        ApiManager().networkInterface.getDriverStatus()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<DriverStatusResponse> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: DriverStatusResponse) {
                        driverStatusResponse = response
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

        return driverStatusResponse!!
    }


    /* type = 1 --> change driver status
     * type = 2 --> get driver status
     */


    fun changeDriverStatus(driverStatusModel: ChangeDriverStatusModel) {
        ApiManager().networkInterface.postDriverStatus(driverStatusModel)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<DriverStatusResponse> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)

                    }

                    override fun onNext(response: DriverStatusResponse) {
                        driverStatusResponse = response
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    fun refreshToken(type: Int, driverStatusModel: ChangeDriverStatusModel?): DriverStatusResponse {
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
                        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, loginResponse.response.access_token)
                        FastSave.getInstance().saveString(REFRESH_TOKEN, loginResponse.response.refreshToken)

                        if (type == 1) {
                            if (driverStatusModel != null)
                                changeDriverStatus(driverStatusModel)
                        } else
                            getDriverStatus()

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

        return if (driverStatusResponse != null) {
            driverStatusResponse!!
        } else {
            driverStatusResponse = DriverStatusResponse()
            driverStatusResponse!!
        }
    }

    fun clearDisposables(){
        disposables.dispose()
    }


}

