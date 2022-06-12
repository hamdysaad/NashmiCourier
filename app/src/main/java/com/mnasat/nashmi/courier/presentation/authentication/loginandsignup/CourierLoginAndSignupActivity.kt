package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.IS_LOGGED_IN
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.IS_TEMP_SUSPENDED
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.SUSPENDED_REASON
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity.Companion.SUSPENDED_TIME
import base.shgardi.basestructure.presentation.dialogs.UnSuspendDialog
import com.mnasat.nashmi.courier.presentation.authentication.suspension.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity

class CourierLoginAndSignupActivity : LoginAndSignupActivity() {
    override val userType: Int
        get() = UserType.DRIVER


    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        if (intent.getBooleanExtra(OPEN_USER_UNSUSPENDED_DIALOG, false))
            UnSuspendDialog(this).showDialog { }
    }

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
            putExtra(SUSPENDED_REASON, reason)
            putExtra(IS_TEMP_SUSPENDED, tempSuspended)
            putExtra(SUSPENDED_TIME, time)
            putExtra(IS_LOGGED_IN, loggedIn)
        })
    }

    companion object {

        const val OPEN_USER_UNSUSPENDED_DIALOG = "open_unsuspended_dialog"

        fun start(
            context: Context,
            authScreenName: AuthScreenName = AuthScreenName.VerifyAccount,
            phoneNumber: String? = null,
            openUserUnsuspendedDialog: Boolean = false
        ) {
            context.startActivity(Intent(context, CourierLoginAndSignupActivity::class.java)
                .apply {
                    putExtra(OPEN_ON_SCREEN, authScreenName)
                    putExtra(PHONE_NUMBER, phoneNumber)
                    putExtra(OPEN_USER_UNSUSPENDED_DIALOG, openUserUnsuspendedDialog)
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                                or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    )
                })
        }
    }

}