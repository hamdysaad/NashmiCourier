package com.mnasat.nashmi.courier.domain

import android.content.Context
import base.shgardi.basestructure.domain.BaseLogoutManger
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.di.RunningShiftsDIModule
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_DRIVER_LOCATION
import com.shgardi.auth.domain.DeleteFcmTokenUseCase
import com.shgardi.auth.domain.LogoutUseCase
import com.shgardi.socket.SocketService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourierLogoutManger @Inject constructor(
    logoutUseCase: LogoutUseCase,
    deleteFcmTokenUseCase: DeleteFcmTokenUseCase,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val socketService: SocketService,
) : BaseLogoutManger(logoutUseCase, deleteFcmTokenUseCase) {

    @Synchronized
    override fun logout(
        context: Context,
        triggerLogoutAPI: Boolean,
        triggerDeleteFcmToken: Boolean
    ) {
        //update Location with Zero
        CoroutineScope(Dispatchers.Default).launch {
            val sendDriverLocationModel = SendDriverLocationModel()
            sendDriverLocationModel.location = LocationLatLng(0.0, 0.0)
            socketService.invoke(UPDATE_DRIVER_LOCATION, sendDriverLocationModel)
        }
        getDriverStatusUseCase.onLogout()
        super.logout(context, triggerLogoutAPI, triggerDeleteFcmToken)
        RunningShiftsDIModule.release()
        CourierLoginAndSignupActivity.start(context)
    }

}