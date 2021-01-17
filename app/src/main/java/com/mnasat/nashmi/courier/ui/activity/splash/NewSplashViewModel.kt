package com.mnasat.nashmi.courier.ui.activity.splash

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.login.model.check_phone_with_password.CheckPhoneNumberWithPasswordResponse
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.model.appVersion.AppVersionResponse
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionRequest
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse
import org.koin.core.KoinComponent
import org.koin.core.inject

class NewSplashViewModel(val repo: NewSplashRepo) : ViewModel(), KoinComponent {

    val auth by inject<Auth>()

    fun getAppVersion(): LiveData<Resource<AppVersionResponse>> {
        return repo.getAppVersion()
    }

    fun checkSession(): LiveData<Resource<CheckSessionResponse>> {
        val request = CheckSessionRequest()
        request.refreshToken = auth.getRefreshToken() ?: ""
        return repo.checkSession(request)
    }

    fun checkHasPassword(): LiveData<Resource<CheckPhoneNumberWithPasswordResponse>> {
        return repo.checkHasPassword()
    }
}