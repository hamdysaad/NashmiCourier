package com.mnasat.nashmi.courier.presentation.settings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.data_layer.Resource
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.presentation.utiles.REFRESH_TOKEN
import com.mnasat.nashmi.courier.presentation.utiles.USER_ACCESS_TOKEN
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.observers.DisposableSingleObserver
import io.reactivex.schedulers.Schedulers
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Response

class SettingViewModel : ViewModel() ,KoinComponent {

    val auth by inject<Auth>()


    var changeLanguageStatus = MutableLiveData<String>()
    var loginResponse = LoginResponse()
    private val mDisposable = CompositeDisposable()


    fun logout(): MutableLiveData<Resource<Boolean>> {
        val isLoggedOut = MutableLiveData<Resource<Boolean>>()
        isLoggedOut.postValue(Resource.loading(false))
        mDisposable.add(
            ApiManager().networkInterface.logout()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableSingleObserver<Response<Void>>() {
                    override fun onSuccess(response: Response<Void>) {
                        val statusCode = response.code()
                         if (statusCode == 200) {
                            isLoggedOut.postValue(Resource.success(true))
                        } else {
                            isLoggedOut.postValue(Resource.success(false))
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                        isLoggedOut.postValue(Resource.error(e.message))
                    }

                }))

        return isLoggedOut
    }


    var count = 0
    fun changeServerLanguage(request: LanguageRequest) {
        mDisposable.add(
            ApiManager().networkInterface.changeLanguage(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableSingleObserver<Response<LoginResponse>>() {
                    override fun onSuccess(response: Response<LoginResponse>) {
                        val statusCode = response.code()
                        if (statusCode != 400 && statusCode != 401 && response.body()!= null) {
                            loginResponse = response.body() as LoginResponse
                            changeLanguageStatus.postValue(loginResponse.status)
                            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, loginResponse.response.access_token)
                            FastSave.getInstance().saveString(REFRESH_TOKEN, loginResponse.response.refreshToken)
                            //Save Access token
                            auth.saveAuthData(auth.getAuthData()?.also {
                                it.accessToken  = loginResponse.response.access_token
                                it.refreshToken  = loginResponse.response.refreshToken
                            })


                        } else {
                            changeLanguageStatus.postValue(loginResponse.status)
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