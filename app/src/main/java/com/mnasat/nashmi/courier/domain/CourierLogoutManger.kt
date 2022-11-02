package com.mnasat.nashmi.courier.domain

import android.content.Context
import base.shgardi.basestructure.domain.BaseLogoutManger
import base.shgardi.basestructure.domain.usecaes.authentication.LogoutUseCase
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourierLogoutManger @Inject constructor(logoutUseCase: LogoutUseCase) :
    BaseLogoutManger(logoutUseCase) {

    @Synchronized
    override fun logout(context: Context, triggerLogoutAPI: Boolean) {
        super.logout(context,triggerLogoutAPI)
        CourierLoginAndSignupActivity.start(context)
    }

}