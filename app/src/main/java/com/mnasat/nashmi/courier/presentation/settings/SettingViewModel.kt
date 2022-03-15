package com.mnasat.nashmi.courier.presentation.settings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import org.koin.core.inject
import java.lang.Exception

class SettingViewModel(val apiService: ApiServices) : ViewModel(), KoinComponent {

    val auth by inject<Auth>()


    val changeLanguageLiveData = MutableLiveData<Resource<LoginResponse>>()
    val logoutLiveData = MutableLiveData<Resource<Boolean>>()
    private val mDisposable = CompositeDisposable()


    fun logout() {
        logoutLiveData.postValue(Resource(Status.LOADING))

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val logoutResponse = apiService.logoutAsync().await()
                logoutLiveData.postValue(Resource(Status.SUCCESS, data = true))

//                if (logoutResponse.status.equals(STATUS_SUCCESS, true))
//                    logoutLiveData.postValue(Resource(Status.SUCCESS, data = true))
//                else
//                    logoutLiveData.postValue(
//                        Resource(
//                            Status.ERROR,
//                            message = logoutResponse.message
//                        )
//                    )
            } catch (e: Exception) {
                logoutLiveData.postValue(Resource(Status.SUCCESS, data = true))
            }

        }
    }


    fun changeServerLanguage(request: LanguageRequest) {
        viewModelScope.launch(Dispatchers.Main) {
            val changeLangResponse = apiService.changeLanguageAsync(request).await()
            if (changeLangResponse.status.equals(STATUS_SUCCESS, true)) {
                changeLanguageLiveData.postValue(
                    Resource(
                        status = Status.SUCCESS,
                        data = changeLangResponse.response
                    )
                )
                changeLangResponse.response?.let { saveToken(it) }

            } else
                changeLanguageLiveData.postValue(
                    Resource(
                        status = Status.ERROR,
                        message = changeLangResponse.message
                    )
                )
        }
    }

    private fun saveToken(response: LoginResponse) {
        auth.saveAuthData(auth.getAuthData()?.also {
            it.accessToken = response.access_token
            it.refreshToken = response.refreshToken
        })
    }


    override fun onCleared() {
        super.onCleared()
        mDisposable.clear()
    }


}