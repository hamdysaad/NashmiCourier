package com.mnasat.nashmi.courier.presentation.splash


import android.content.Context
import androidx.lifecycle.viewModelScope
import app.shgardi.generalconfig.GeneralConfigSingle
import base.shgardi.basestructure.domain.usecaes.common.CheckForUpdatesUseCase
import base.shgardi.basestructure.utils.getVersionName
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.shgardi.auth.domain.CheckSessionUseCase
import com.shgardi.auth.domain.GetUserStatusUseCase
import com.shgardi.basecore.data.UserType
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val updatesUseCase: CheckForUpdatesUseCase,
    private val checkSessionUseCase: CheckSessionUseCase,
    private val checkStatusUseCase: GetUserStatusUseCase,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val generalConfigSingle: GeneralConfigSingle,
    private val shgardiAuthenticate: ShgardiAuthenticate,
    private val prepareSplashUseCase: PrepareSplashUseCase
) : BaseViewModel2<BaseUiState, SplashEvents>() {


    override fun state(): Flow<BaseUiState> {
        return state.filterIsInstance()
    }

    private val appVersion = context.getVersionName().toDoubleOrNull() ?: 0.0

    init {
        generalConfigSingle.init()
    }

    fun start(skipForceUpdate : Boolean = false) {
        viewModelScope.launch {
            val event = prepareSplashUseCase.invoke(
                appVersion = appVersion,
                userType = UserType.DRIVER.typeId,
                isDebug = BuildConfig.DEBUG,
                skipCheckForUpdate = skipForceUpdate
            )
            triggerEvent(event)
        }
    }

}