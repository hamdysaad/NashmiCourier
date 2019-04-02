package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import android.annotation.SuppressLint
import android.arch.lifecycle.MutableLiveData
import android.content.Context
import android.util.Log
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.langauge.LanguageRequest


import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.observers.DisposableObserver
import io.reactivex.observers.DisposableSingleObserver
import io.reactivex.schedulers.Schedulers


@SuppressLint("StaticFieldLeak")
object APICaller {

    private val mDisposable = CompositeDisposable()
    var isFailed = MutableLiveData<Boolean>()
    var response = MutableLiveData<Any>()
    var langStr: String = ""
    var context: Context? = null
    var requestBody: Any? = null
    var apiFunction: Int = 0
    var httpsRequest: Single<Any>? = null




    fun callHttp(request: Any, function: Int) {
        APICaller.requestBody = request
        APICaller.apiFunction = function

        when (function) {
            APIFunctions.CHANGE_LANGUAGE -> {
//                httpsRequest = ApiManager().networkInterface.changeLanguage(request as LanguageRequest)
            }

        }

        mDisposable.add(httpsRequest!!
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableSingleObserver<Any>() {
                    override fun onSuccess(t: Any) {
                        response.postValue(t)
                    }

                    override fun onError(e: Throwable) {
                        refreshToken()
                    }

                }))


    }

    fun refreshToken() {
        val refreshTokenRequest = RefreshTokenModel()
        refreshTokenRequest.accessToken =  FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        refreshTokenRequest.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")


        mDisposable.add(ApiManager().networkInterface.refreshUserToken(refreshTokenRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableObserver<LoginResponse>() {
                    override fun onComplete() {
                        Log.d("refreshToken", "Completed")
                    }

                    override fun onNext(t: LoginResponse) {
                        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, t.response.access_token)
                        FastSave.getInstance().saveString(REFRESH_TOKEN, t.response.refreshToken)
                        callHttp(requestBody!!, apiFunction)
                    }

                    override fun onError(e: Throwable) {
                        Log.e("refreshToken", e.message)
                    }


                }))
    }

    fun disposeDisposables(){
        mDisposable.dispose()
    }


}