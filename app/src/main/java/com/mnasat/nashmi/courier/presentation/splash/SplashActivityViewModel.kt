package com.mnasat.nashmi.courier.presentation.splash


import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.app_base.common.appVersion.CommonRepo
import base.shgardi.basestructure.base.authentication.AuthRepo
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.*
import base.shgardi.basestructure.data_layer.models.response.AppVersionResponse
import base.shgardi.basestructure.utils.getVersionName
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.GetGeneralConfigurationResponse
import timber.log.Timber
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException


class SplashActivityViewModel(
    val authRepo: AuthRepo,
    val commonRepo: CommonRepo,
    val apiService: ApiServices,
    val contextProviders: ContextProviders,
    val profilePref: ProfilePref
) : ViewModel() {


    fun prepareApp(context: Context): MediatorLiveData<PrepareAppResultAction> {

        val mediatorLiveData = MediatorLiveData<PrepareAppResultAction>()

        if (UserSettingPrefs.isOpenChangePassword()) {
            mediatorLiveData.postValue(PrepareAppChangePassword)
            return mediatorLiveData
        }

        mediatorLiveData.addSource(commonRepo.checkAppVersion()) {

            when (it.status) {

                Status.LOADING -> {
                }

                Status.SUCCESS -> {

                    if (forceUpdate(context, it.data)) {
                        mediatorLiveData.postValue(PrepareAppForceUpdate(it.data?.response))
                        return@addSource
                    }

                    checkSession(mediatorLiveData)
                }

                else -> {
                    checkSession(mediatorLiveData)

                }
            }
        }

        return mediatorLiveData


    }

    private fun forceUpdate(context: Context, data: AppVersionResponse?): Boolean {

        try {

            val response = data?.response
            val currentVersion = context.getVersionName()
            val minimumVersion = response?.minimumSupportVersion ?: currentVersion

            return currentVersion < minimumVersion

        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        }


        return false

    }

    private fun checkSession(mediatorLiveData: MediatorLiveData<PrepareAppResultAction>) {
        val authData = authRepo.auth.getAuthData()
        val accessToken = authData.accessToken
        val isLoggedIn = authData.isLoggedIn
        if (isLoggedIn.not() || accessToken.isNullOrEmpty()) {
            mediatorLiveData.postValue(PrepareAppLogoutAction)
            return
        }

        mediatorLiveData.addSource(authRepo.checkSesscion()) {

            when (it.status) {

                Status.LOADING -> {
                }

                Status.SUCCESS -> {

                    if (it.data == false) {
                        mediatorLiveData.postValue(PrepareAppLogoutAction)
                        return@addSource
                    }

                    checkUserActivation(mediatorLiveData)
                }

                else -> {
                    mediatorLiveData.postValue(PrepareAppErrorAction(it.message))
                }
            }
        }
    }

    private fun checkUserActivation(mediatorLiveData: MediatorLiveData<PrepareAppResultAction>) {
        mediatorLiveData.addSource(authRepo.getUserActivationStatus()) {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {
                    it.data?.response?.let { response ->
                        //Temp solution, until we refactor the courier splash screen
                        profilePref.setUserInfo(profilePref.getUserInfo().apply {
                            isActivated = response.isActivated
                        })

                        when {
                            !response.isCompleted -> {
                                mediatorLiveData.postValue(
                                    PrepareAppCompleteProfileAction(
                                        authRepo.profilePref.getUserInfo().phoneNumber
                                            ?: ""
                                    )
                                )
                            }
                            response.isSuspended -> {
                                mediatorLiveData.postValue(
                                    PrepareAppSuspendAction(
                                        response.suspend?.isTempSuspenden ?: false,
                                        response.suspend?.suspendedTill ?: 0,
                                        response.suspend?.reason ?: ""
                                    )
                                )
                            }
                            !response.hasPassword -> {
                                mediatorLiveData.postValue(PrepareAppCreatePasswordAction)
                            }
                            else -> {
                                mediatorLiveData.postValue(PrepareAppCreateOpenHomeAction)
                            }

                        }

                        return@addSource
                    }
                    mediatorLiveData.postValue(PrepareAppErrorAction("Unknown error occurred,"))
                }
                else -> {
                    mediatorLiveData.postValue(PrepareAppErrorAction(it.message))
                }
            }
        }
    }

    fun getGeneralConfig(): LiveData<Resource<GeneralConfig?>> =
        object :
            NetworkBoundResource<GeneralConfig?, GetGeneralConfigurationResponse>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<GetGeneralConfigurationResponse>> =
                apiService.getGeneralConfigLD()

            override fun getResult(): GeneralConfig? = itemsData

            override fun saveCallResult(item: GetGeneralConfigurationResponse) {
                val slogan = item.response?.slogan
                Timber.e("TestingSlogan $slogan")
                CommonPrefs.setSlogan(slogan)
                GeneralConfig.instance = item.response
                itemsData = item.response
            }


        }.asLiveData()

}