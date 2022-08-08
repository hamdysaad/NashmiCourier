package com.mnasat.nashmi.courier.presentation.settings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.app_base.data.identity.IdentityApiServices
import base.shgardi.basestructure.data.identity.models.responses.LanguageResponse
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import org.koin.core.inject

class SettingViewModel(val apiService: IdentityApiServices) : ViewModel(), KoinComponent {

    val auth by inject<Auth>()


    val changeLanguageLiveData = MutableLiveData<Resource<LoginResponse>>()
    private val mDisposable = CompositeDisposable()

    fun changeServerLanguage(request: LanguageRequest) {
        viewModelScope.launch(Dispatchers.IO) {

            var changeLangResponse: LanguageResponse? = null
            try {
                changeLangResponse = apiService.changeLanguageAsync(
                    base.shgardi.basestructure.data.identity.models.requests.LanguageRequest(
                        request.language
                    )
                )
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
            changeLangResponse?.response?.let { saveToken(it) }
            changeLanguageLiveData.postValue(Resource.success(null))
        }
    }

    private fun saveToken(response: LanguageResponse.Response) {
        auth.saveAuthData(auth.getAuthData().also {
            it.accessToken = response.accessToken
            it.refreshToken = response.refreshToken
        })
    }


    override fun onCleared() {
        super.onCleared()
        mDisposable.clear()
    }


}