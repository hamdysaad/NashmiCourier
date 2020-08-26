package com.mnasat.nashmi.courier.ui.activity.splash


import android.util.Log
import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.utilis.IS_TOKEN_REFRESHED
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Response


class SplashScreenRepository : KoinComponent {

    val auth : Auth by inject()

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
        callDriverActivationStatus(responseListener)
    }

    private fun callDriverActivationStatus(responseListener: ResponseListener) {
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
                            //Save Access token
//                            auth.saveAuthData(auth.getAuthData()?.also {
//                                it.accessToken  = response.body()?.response?.access_token
//                                it.refreshToken  = response.body()?.response?.access_token
//                            })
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