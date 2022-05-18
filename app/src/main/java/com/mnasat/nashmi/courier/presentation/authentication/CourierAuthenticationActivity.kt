package com.mnasat.nashmi.courier.presentation.authentication

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.AuthenticationActivity
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivity

class CourierAuthenticationActivity : AuthenticationActivity() {
    override val userType: Int
        get() = UserType.DRIVER

    override fun goToMainScreen(withoutLogin: Boolean) {
        MainActivity.start(this)
    }

    override fun goToUserSuspendedScreen() {
        startActivity(Intent(this, PendingActivity::class.java))
    }

    companion object {
        fun start(context: Context, authScreenName: AuthScreenName = AuthScreenName.VerifyAccount,phoneNumber: String? = null) {
            context.startActivity(Intent(context, CourierAuthenticationActivity::class.java)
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