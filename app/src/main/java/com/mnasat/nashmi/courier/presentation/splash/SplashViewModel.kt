package com.mnasat.nashmi.courier.presentation.splash


import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.*
import base.shgardi.basestructure.domain.usecaes.authentication.CheckSessionUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.GetUserStatusUseCase
import base.shgardi.basestructure.domain.usecaes.common.CheckForUpdatesUseCase
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.utils.getVersionName
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.GetGeneralConfigurationResponse
import com.mnasat.nashmi.courier.presentation.utiles.MyPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext context: Context,
    private val updatesUseCase: CheckForUpdatesUseCase,
    private val checkSessionUseCase: CheckSessionUseCase,
    private val checkStatusUseCase: GetUserStatusUseCase,
    val apiService: ApiServices,
) : BaseViewModel<BaseUiState, SplashEvents>() {


    private val appVersion = context.getVersionName().toDoubleOrNull() ?: 0.0

    fun start() {
        checkForUpdates()
    }

    private fun checkForUpdates() {
        Log.e("checkForUpdates", "checkForUpdates: ")
        viewModelScope.launch(exceptionHandler) {
            updatesUseCase.invoke(UserType.DRIVER.typeId)
                .collectLatest {
                    when (it.status) {
                        Status.LOADING -> triggerLoadingState()
                        Status.SUCCESS -> {
                            triggerUiState(initialUiState())
                            it.data?.let { response ->
                                val lastVersion = response.lastVersion.toDoubleOrNull() ?: 0.0
                                val minimumSupportVersion =
                                    response.minimumSupportVersion.toDoubleOrNull() ?: 0.0
                                if (appVersion < lastVersion) {
                                    triggerEvent(
                                        SplashEvents.ShowNewUpdateDialog(appVersion < minimumSupportVersion)
                                    )
                                    return@collectLatest
                                }
                            }
                            checkShouldShowTutorials()
                        }
                        else -> {
                            checkShouldShowTutorials()
                        }
                    }
                }
        }
    }

    fun checkShouldShowTutorials() {
        Log.e("checkShouldShow", "checkShouldShowTutorials: ")
        if (MyPrefs.getTutorialState() != "displayed") {
            triggerEvent(SplashEvents.OpenTutorialScreen)
            return
        }
        checkCourierSession()
    }


    fun checkCourierSession() {
        viewModelScope.launch(exceptionHandler) {
            checkSessionUseCase.invoke().collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(initialUiState())
                        if (it.data == true) {
                            checkCourierStatus()
                        } else {
                            triggerEvent(SplashEvents.GoToLoginAndSignUpScreen)
                        }
                    }
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }

    private fun checkCourierStatus() {
        viewModelScope.launch(exceptionHandler) {
            checkStatusUseCase.invoke().collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(initialUiState())
                        it.data?.let { response ->
                            when {
                                !response.isCompleted -> triggerEvent(SplashEvents.GoToCompleteProfileScreen)
                                !response.hasPassword -> triggerEvent(SplashEvents.GoToCreatePasswordScreen)
                                response.isSuspended -> triggerEvent(
                                    SplashEvents.GoToUserSuspendedScreen(
                                        response.suspend?.isTempSuspenden ?: false,
                                        response.suspend?.suspendedTill ?: 0,
                                        response.suspend?.reason ?: ""
                                    )
                                )
                                else -> triggerEvent(SplashEvents.GoToMainScreen)
                            }
                        } ?: triggerEvent(SplashEvents.GoToMainScreen)
                    }
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }


    //TODO need to be refactored
    fun getGeneralConfig(): LiveData<Resource<GeneralConfig?>> =
        object :
            NetworkBoundResource<GeneralConfig?, GetGeneralConfigurationResponse>() {
            override fun createCall(): LiveData<ApiResponse<GetGeneralConfigurationResponse>> =
                apiService.getGeneralConfigLD()

            override fun getResult(): GeneralConfig? {
                Log.e("getResult", "getResult: ")
               return itemsData
            }

            override fun saveCallResult(item: GetGeneralConfigurationResponse) {
                Log.e("saveCallResult", "saveCallResult: ")
                val slogan = item.response?.slogan
                Timber.e("TestingSlogan $slogan")
                CommonPrefs.setSlogan(slogan)
                GeneralConfig.instance = item.response
                itemsData = item.response
            }
        }.asLiveData()


    override val loadingUiState: BaseUiState
        get() = BaseUiState(isLoading = true)

    override fun errorState(errorMessage: String?, errorResId: Int): BaseUiState {
        return BaseUiState(
            isError = true,
            errorResId = errorResId,
            errorMessage = errorMessage
        )
    }

    override fun initialUiState(): BaseUiState {
        return BaseUiState()
    }

}