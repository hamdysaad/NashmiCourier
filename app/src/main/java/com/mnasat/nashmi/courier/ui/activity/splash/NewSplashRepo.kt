package com.mnasat.nashmi.courier.ui.activity.splash

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.login.model.check_phone_with_password.CheckPhoneNumberWithPasswordResponse
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.model.appVersion.AppVersionResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionRequest
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse

class NewSplashRepo(val auth: Auth,
                    val contextProviders: ContextProviders) : BaseRepository() {
    fun getAppVersion(): LiveData<Resource<AppVersionResponse>> {
        return object : NetworkBoundResource<AppVersionResponse, AppVersionResponse>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<AppVersionResponse>> {
                return ApiManager().networkInterface.getAppVersionAsyncNew()
            }

            override fun getResult(): AppVersionResponse? = itemsData
            override fun saveCallResult(item: AppVersionResponse) {
                itemsData = item
            }
        }.asLiveData()
    }

    fun checkSession(request: CheckSessionRequest): LiveData<Resource<CheckSessionResponse>> {
        return object : NetworkBoundResource<CheckSessionResponse, CheckSessionResponse>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<CheckSessionResponse>> {
                return ApiManager().networkInterface.checkSessionAsyncNew(request)
            }

            override fun getResult(): CheckSessionResponse? = itemsData
            override fun saveCallResult(item: CheckSessionResponse) {
                itemsData = item
            }
        }.asLiveData()
    }

    fun checkHasPassword(): LiveData<Resource<CheckPhoneNumberWithPasswordResponse>> {
        return object : NetworkBoundResource<CheckPhoneNumberWithPasswordResponse,
                CheckPhoneNumberWithPasswordResponse>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<CheckPhoneNumberWithPasswordResponse>> {
                return ApiManager().networkInterface.checkHasPasswordAsyncNew()
            }

            override fun getResult(): CheckPhoneNumberWithPasswordResponse? = itemsData
            override fun saveCallResult(item: CheckPhoneNumberWithPasswordResponse) {
                itemsData = item
            }
        }.asLiveData()
    }
}