package com.mnasat.nashmi.courier.presentation.settings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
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
                apiService.logoutAsync().await()
                logoutLiveData.postValue(Resource(Status.SUCCESS, data = true))
            } catch (e: Exception) {
                logoutLiveData.postValue(Resource(Status.SUCCESS, data = true))
            }

        }
    }


    fun changeServerLanguage(request: LanguageRequest) {
        viewModelScope.launch(Dispatchers.IO) {

            var changeLangResponse: BaseResponse<LoginResponse> ? = null
            try {
                changeLangResponse = apiService.changeLanguageAsync(request).await()
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
            changeLangResponse?.response?.let { saveToken(it) }
            changeLanguageLiveData.postValue(Resource.success(null))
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