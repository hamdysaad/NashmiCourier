package com.mnasat.nashmi.courier.domain

import android.content.Context
import base.shgardi.basestructure.domain.BaseLogoutManger
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.shgardi.auth.domain.DeleteFcmTokenUseCase
import com.shgardi.auth.domain.LogoutUseCase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourierLogoutManger @Inject constructor(
    logoutUseCase: LogoutUseCase,
    deleteFcmTokenUseCase: DeleteFcmTokenUseCase,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
) : BaseLogoutManger(logoutUseCase, deleteFcmTokenUseCase) {

    @Synchronized
    override fun logout(
        context: Context, triggerLogoutAPI: Boolean, triggerDeleteFcmToken: Boolean
    ) {
        getDriverStatusUseCase.onLogout()
        super.logout(context, triggerLogoutAPI, triggerDeleteFcmToken)
        CourierLoginAndSignupActivity.start(context)
    }

}