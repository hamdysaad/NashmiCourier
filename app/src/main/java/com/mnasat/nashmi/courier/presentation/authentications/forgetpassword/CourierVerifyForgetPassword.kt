package com.mnasat.nashmi.courier.presentation.authentications.forgetpassword

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.app_base.PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.verificationActivity.AbstractVerificationActivity

@Deprecated("To be refactored")
class CourierVerifyForgetPassword : AbstractVerificationActivity() {


    companion object {

        fun start(context: Context, phoneNumber: String?) {

            val intent = Intent(context, CourierVerifyForgetPassword::class.java)
            intent.putExtra(PHONE_NUMBER, phoneNumber)
            context.startActivity(intent)
        }
    }

    override val userType: Int
        get() = UserType.DRIVER

    override fun onLoginSuccess(data: LoginResult?) {
        CourierForgetPasswordActivity.start(this)
    }

}