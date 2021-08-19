package com.mnasat.nashmi.courier.sms_login

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity.Companion.EXTRA_PHONE
import base.shgardi.basestructure.base.authentication.verificationActivity.AbstractVerificationActivity

class VerifyChangePhoneActivity : AbstractVerificationActivity() {

    companion object {

        fun start(
            startVerificationForResult: ActivityResultLauncher<Intent>?,
            context: Context?,
            phoneNumber: String?
        ) {
            startVerificationForResult?.launch(
                Intent(
                    context,
                    VerifyChangePhoneActivity::class.java
                ).apply {
                    putExtra(EXTRA_PHONE, phoneNumber)

                })
        }
    }

    override val userType: Int
        get() = UserType.DRIVER

    override fun onLoginSuccess(data: LoginResult?) {
        setResult(Activity.RESULT_OK, intent)
        onBackPressed()
    }
}