package com.mnasat.nashmi.courier.enhance_auth.auth.forget_password

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.App_base.PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.verificationActivity.AbstractVerificationActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginViewModel
import org.koin.android.ext.android.inject

class CourierVerifyForgetPassword : AbstractVerificationActivity() {

    val model: CourierLoginViewModel by inject()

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