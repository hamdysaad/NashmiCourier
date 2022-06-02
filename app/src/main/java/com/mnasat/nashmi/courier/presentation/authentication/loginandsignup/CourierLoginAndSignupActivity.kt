package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivity

class CourierLoginAndSignupActivity : LoginAndSignupActivity() {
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