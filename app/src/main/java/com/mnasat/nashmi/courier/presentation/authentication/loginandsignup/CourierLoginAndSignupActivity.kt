package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.IS_LOGGED_IN
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.IS_TEMP_SUSPENDED
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.SUSPENDED_REASON
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.SUSPENDED_TIME
import com.mnasat.nashmi.courier.presentation.authentication.suspension.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity

class CourierLoginAndSignupActivity : LoginAndSignupActivity() {
    override val userType: Int
        get() = UserType.DRIVER

    override fun goToMainScreen(withoutLogin: Boolean) {
        MainActivity.start(this)
    }

    override fun goToUserSuspendedScreen(
        reason: String,
        tempSuspended: Boolean,
        time: Long,
        loggedIn: Boolean
    ) {
        startActivity(Intent(this, CourierSuspensionActivity::class.java).apply {
            putExtra(SUSPENDED_REASON,reason)
            putExtra(IS_TEMP_SUSPENDED,tempSuspended)
            putExtra(SUSPENDED_TIME,time)
            putExtra(IS_LOGGED_IN,loggedIn)
        })
    }

    companion object {
        fun start(context: Context, authScreenName: AuthScreenName = AuthScreenName.VerifyAccount,phoneNumber: String? = null) {
            context.startActivity(Intent(context, CourierLoginAndSignupActivity::class.java)
                .apply {
                    putExtra(OPEN_ON_SCREEN, authScreenName)
                    putExtra(PHONE_NUMBER,phoneNumber)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                })
        }
    }

}