package com.mnasat.nashmi.courier.presentation.authentication.suspension

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import io.intercom.android.sdk.Intercom
import javax.inject.Inject

@AndroidEntryPoint
class CourierSuspensionActivity : TempSuspendedActivity() {

    @Inject
    lateinit var logoutManger: CourierLogoutManger

    override fun onContactBtnClicked() {
        if (!isLoggedIn)
            Intercom.client().registerUnidentifiedUser()
        NavigationHandler.navigateToCustomerSupport(this)
    }

    override fun onDoneBtnClicked() {
        performLogoutAction()
//        if (isLoggedIn) {
//            performLogoutAction()
//        } else {
//            performDoneAction()
//        }
    }

    private fun performDoneAction() {
        finish()
    }

    private fun performLogoutAction() {
        logout()
    }

    private fun logout() {
        logoutManger.logout(this, true)
        finish()
    }

    override fun onTimerFinished() {
        MainActivity.start(this, showUnsuspendedDialog = true)
        finish()
    }

    override fun onBackPressed() {
        return
    }

    companion object {
        fun start(
            context: Context,
            loggedIn: Boolean
        ) {
            val intent = Intent(context, CourierSuspensionActivity::class.java)
            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        or Intent.FLAG_ACTIVITY_CLEAR_TASK
            )
            intent.putExtra(IS_TEMP_SUSPENDED, false)
            intent.putExtra(IS_LOGGED_IN, loggedIn)
            context.startActivity(intent)
        }
    }

}