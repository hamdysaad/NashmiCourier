package com.mnasat.nashmi.courier.presentation.splash


import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.App_base.common.appVersion.CommonRepo
import base.shgardi.basestructure.base.authentication.AuthRepo
import base.shgardi.basestructure.data_layer.*
import base.shgardi.basestructure.utils.getVersionName
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.GetGeneralConfigurationResponse
import com.mnasat.nashmi.courier.model.appVersion.AppVersionResponse
import com.mnasat.nashmi.courier.presentation.splash.*
import timber.log.Timber
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException


class SplashActivityViewModel(
    val authRepo: AuthRepo,
    val commonRepo: CommonRepo,
    val apiService: ApiServices,
    val contextProviders: ContextProviders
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

        if (authRepo.auth.getAuthData()?.accessToken.isNullOrEmpty()) {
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

                    if (it.data?.response?.isCompleted == false) {
                        mediatorLiveData.postValue(
                            PrepareAppCompleteProfileAction(
                                authRepo.profilePref.getUserInfo().phoneNumber
                                    ?: ""
                            )
                        )
                        return@addSource
                    }

                    if (it.data?.response?.isSuspended == true) {
                        mediatorLiveData.postValue(PrepareAppSuspendAction)

                        return@addSource

                    }

                    checkHasPassword(mediatorLiveData)

                }

                else -> {
                    mediatorLiveData.postValue(PrepareAppErrorAction(it.message))
                }
            }
        }
    }

    private fun checkHasPassword(mediatorLiveData: MediatorLiveData<PrepareAppResultAction>) {

        mediatorLiveData.addSource(authRepo.checkHasPassword()) {

            when (it.status) {

                Status.LOADING -> {
                }

                Status.SUCCESS -> {

                    if (it.data == false) {
                        mediatorLiveData.postValue(PrepareAppCreatePasswordAction)
                        return@addSource
                    }


                    mediatorLiveData.postValue(PrepareAppCreateOpenHomeAction)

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