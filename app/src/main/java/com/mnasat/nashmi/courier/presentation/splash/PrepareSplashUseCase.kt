package com.mnasat.nashmi.courier.presentation.splash

import app.shgardi.generalconfig.GeneralConfigSingle
import base.shgardi.basestructure.domain.usecaes.common.CheckForUpdateResult
import base.shgardi.basestructure.domain.usecaes.common.CheckForUpdatesUseCase
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.presentation.utiles.MyPrefs
import com.shgardi.auth.domain.CheckSessionResult
import com.shgardi.auth.domain.CheckSessionUseCase
import com.shgardi.auth.domain.GetUserStatusUseCase
import com.shgardi.auth.domain.UserStatusResult
import com.shgardi.basecore.pref.ShgardiAuthenticate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PrepareSplashUseCase @Inject constructor(
    private val updatesUseCase: CheckForUpdatesUseCase,
    private val checkSessionUseCase: CheckSessionUseCase,
    private val checkStatusUseCase: GetUserStatusUseCase,
    private val generalConfigSingle: GeneralConfigSingle,
    private val shgardiAuthenticate: ShgardiAuthenticate
) {

    suspend operator fun invoke(
        appVersion: Double,
        userType: Int,
        isDebug: Boolean,
        skipCheckForUpdate : Boolean = false,
        dispatcher: CoroutineDispatcher = Dispatchers.IO
    ) = withContext(dispatcher) {

        /*Load general configuration*/
        loadGeneralConfig()

        /*Check is logged in open home*/
        if(isLoggedIn()){
            return@withContext  SplashEvents.GoToMainScreen
        }

        /*For test*/
//        return@withContext SplashEvents.ShowNewUpdateDialog(true)// (don't forget to un comment thid line)

        /*Skip update if user doesn't wants to update now */
        if(!skipCheckForUpdate){
            /*Check update*/
            val checkForUpdateResult = updatesUseCase.invoke(
                appVersion = appVersion,
                userType = userType,
                isDebug = isDebug
            )
            if (checkForUpdateResult is CheckForUpdateResult.NeedUpdate) {
                return@withContext SplashEvents.ShowNewUpdateDialog(checkForUpdateResult.isForce)
            }
        }

        /*Check show tutorial*/
        if (MyPrefs.getTutorialState() != "displayed") {
            return@withContext SplashEvents.OpenTutorialScreen
        }

        /*Check session*/
        val checkSessionResultAsync = async { checkSessionUseCase.invoke(dispatcher) }
        val userStatusResultAsync = async { checkStatusUseCase(dispatcher) }

        val checkSessionResult = checkSessionResultAsync.await()
        if(checkSessionResult is CheckSessionResult.InValid){
            //Invalid
            return@withContext SplashEvents.GoToLoginAndSignUpScreen
        }

        if(checkSessionResult is CheckSessionResult.Error){
            return@withContext  SplashEvents.Error(checkSessionResult.throwable)
        }

        /*check user status*/
        when(val userStatusResult = userStatusResultAsync.await()){
            is UserStatusResult.NeedCompleteProfile -> return@withContext SplashEvents.GoToCompleteProfileScreen
            is UserStatusResult.NeedCreatePassword -> return@withContext SplashEvents.GoToCreatePasswordScreen
            is UserStatusResult.UserSuspended -> return@withContext SplashEvents.GoToUserSuspendedScreen(
                userStatusResult.response.suspend?.isTempSuspenden ?: false,
                userStatusResult.response.suspend?.suspendedTill ?: 0,
                userStatusResult.response.suspend?.reason ?: ""
            )
            is UserStatusResult.UserNotFound -> return@withContext SplashEvents.GoToLoginAndSignUpScreen
            is UserStatusResult.Error -> return@withContext SplashEvents.Error(userStatusResult.throwable)
        }
        SplashEvents.GoToMainScreen
    }

    private fun loadGeneralConfig() {
        CoroutineScope(Dispatchers.IO).launch {
            generalConfigSingle.refreshGeneralConfigSuspended().let {
                val slogan = it.getCourierAppSlogan()
                CommonPrefs.setSlogan(slogan)
            }
        }
    }

    fun isLoggedIn() = shgardiAuthenticate.isLoggedIn()

}