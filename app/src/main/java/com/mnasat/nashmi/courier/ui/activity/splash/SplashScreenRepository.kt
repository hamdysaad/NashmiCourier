package com.mnasat.nashmi.courier.ui.activity.splash


import android.util.Log
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.IS_TOKEN_REFRESHED
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class SplashScreenRepository {

    private var repository: SplashScreenRepository? = null
    private val disposables = CompositeDisposable()


    // use singleton design pattern to create single instance of SplashScreenRepository for the app
    val instance: SplashScreenRepository?
        get() {
            if (repository == null) {
                repository = SplashScreenRepository()
            }
            return repository
        }

    fun getDriverActivationState(responseListener: ResponseListener) {

        var userAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        var userRefreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
        var refreshTokenModel = RefreshTokenModel()
        refreshTokenModel.accessToken = userAccessToken
        refreshTokenModel.refreshToken = userRefreshToken
        val call: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel)
        call.enqueue(object : Callback<LoginResponse> {
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                t.printStackTrace()
                responseListener.onFailure()
            }

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                //https status error
                if (!response.isSuccessful && response.code() != 500) {
                        responseListener.onFailure(response)
                    return
                }else if ( response.code() == 500){
                    responseListener.onFailure()
                    return
                }
                var loginResponse = response.body() as LoginResponse
                if (loginResponse.status == "Failure") {
                    responseListener.onFailure(response)
                    return
                }

                //parse response
                FastSave.getInstance().saveString(USER_ACCESS_TOKEN, loginResponse.response.access_token)
                FastSave.getInstance().saveString(REFRESH_TOKEN, loginResponse.response.refreshToken)
                callDriverActivationStatus(responseListener)
            }
        })

    }

    fun callDriverActivationStatus(responseListener: ResponseListener) {
        ApiManager().networkInterface.getDriverActivationState()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<LoginResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<LoginResponse>) {
                        val statusCode = response.code()
                        if (statusCode == 200) {
                            responseListener.onSuccess(response)
                        } else if (statusCode == 400 || statusCode == 401) {
                            Log.d("SplashScreen", "" + FastSave.getInstance().getString(IS_TOKEN_REFRESHED, ""))
                            if (FastSave.getInstance().getString(IS_TOKEN_REFRESHED, "") == "false") {
                                return
                            } else {
                                Thread.sleep(200)
                                getDriverActivationState(responseListener)
                            }
                        } else {
                            responseListener.onFailure(response)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }

                })
    }

}