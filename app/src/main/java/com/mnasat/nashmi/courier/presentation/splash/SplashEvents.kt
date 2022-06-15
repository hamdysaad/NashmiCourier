package com.mnasat.nashmi.courier.presentation.splash

import base.shgardi.basestructure.presentation.BaseEvent

sealed class SplashEvents : BaseEvent() {

    data class ShowNewUpdateDialog(val isForceUpdate: Boolean): SplashEvents()
    object GoToLoginAndSignUpScreen: SplashEvents()
    object GoToMainScreen: SplashEvents()
    data class GoToUserSuspendedScreen(
        val isTempSuspension: Boolean = false,
        val time: Long = 0,
        val reason: String = ""
    ): SplashEvents()
    object GoToCompleteProfileScreen: SplashEvents()
    object GoToCreatePasswordScreen: SplashEvents()


//    object OpenTutorialScreen: SplashEvents()
//


}