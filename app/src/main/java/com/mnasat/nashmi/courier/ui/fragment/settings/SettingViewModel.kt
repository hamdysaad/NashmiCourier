package com.mnasat.nashmi.courier.ui.fragment.settings

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.langauge.LanguageRequest
import com.mnasat.nashmi.courier.utilis.HTTP_400
import com.mnasat.nashmi.courier.utilis.HTTP_401
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.observers.DisposableCompletableObserver
import io.reactivex.observers.DisposableSingleObserver
import io.reactivex.schedulers.Schedulers
import retrofit2.Response

class SettingViewModel : ViewModel() {

    val isLoggedOut = MutableLiveData<Boolean>()
    var changeLanguageStatus = MutableLiveData<String>()
    var loginResponse = LoginResponse()
    private val mDisposable = CompositeDisposable()


    fun logout() {
        mDisposable.add(ApiManager().networkInterface.logout()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableSingleObserver<Response<Void>>() {
                    override fun onSuccess(response: Response<Void>) {
                        val statusCode = response.code()
                        if (statusCode == 400 || statusCode == 401) {
                            logout()
                        } else if (statusCode == 200) {
                            isLoggedOut.postValue(true)
                        } else {
                            isLoggedOut.postValue(false)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }

                }))
    }


    var count = 0
    fun changeServerLanguage(request: LanguageRequest) {
        mDisposable.add(ApiManager().networkInterface.changeLanguage(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableSingleObserver<Response<LoginResponse>>() {
                    override fun onSuccess(response: Response<LoginResponse>) {
                        val statusCode = response.code()
                        if (statusCode != 400 && statusCode != 401) {
                            loginResponse = response.body() as LoginResponse
                            changeLanguageStatus.postValue(loginResponse.status)
                            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, loginResponse.response.access_token)
                            FastSave.getInstance().saveString(REFRESH_TOKEN, loginResponse.response.refreshToken)
                        } else {
                            count++
                            if (count < 2)
                                changeServerLanguage(request)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }

                }))
    }

    override fun onCleared() {
        super.onCleared()
        mDisposable.clear()
    }


}