package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.APICaller
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.APIFunctions
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.repo.remote.retrofit.dto.langauge.LanguageRequest
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import io.reactivex.disposables.CompositeDisposable
import retrofit2.Response
import com.jakewharton.retrofit2.adapter.rxjava2.Result.response


class PickupLocationRepo {

    var driverStatusResponse = DriverStatusResponse()
    private val disposables = CompositeDisposable()

    fun getDriverStatus(): DriverStatusResponse {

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
                        } else {
                            getDriverStatus()
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

        return driverStatusResponse
    }


    /*
     * type = 1 --> change driver status
     * type = 2 --> get driver status
     */


    fun changeDriverStatus(driverStatusModel: ChangeDriverStatusModel, type: Int): DriverStatusResponse {
        ApiManager().networkInterface.postDriverStatus(driverStatusModel)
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
                        } else {
                            changeDriverStatus(driverStatusModel, type)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
//                        refreshToken(type, driverStatusModel)
                    }

                })

        return driverStatusResponse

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

    }

    fun clearDisposables() {
        disposables.dispose()
    }


}

