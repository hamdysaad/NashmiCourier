package com.mnasat.nashmi.courier.presentation.settings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.remote.ApiEndpointInterface
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import org.koin.core.inject

class SettingViewModel(val apiService: ApiEndpointInterface) : ViewModel(), KoinComponent {

    val auth by inject<Auth>()


    var changeLanguageLiveData = MutableLiveData<Resource<LoginResponse>>()
    var logoutLiveData = MutableLiveData<Resource<Boolean>>()
    private val mDisposable = CompositeDisposable()


    fun logout() {
        logoutLiveData.postValue(Resource(Status.LOADING))

        viewModelScope.launch {
            val logoutResponse = apiService.logoutAsync().await()
            if (logoutResponse.status.equals(STATUS_SUCCESS, true))
                logoutLiveData.postValue(Resource(Status.LOADING))
            else
                logoutLiveData.postValue(Resource(Status.LOADING, message = logoutResponse.message))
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