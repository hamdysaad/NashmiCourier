package com.mnasat.nashmi.courier.sms_login

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity.Companion.EXTRA_PHONE
import base.shgardi.basestructure.base.authentication.verificationActivity.sms_verify.AbstractStcVerifyActivity
import base.shgardi.basestructure.v3_login_sms.model.SmsType
import com.mnasat.nashmi.courier.presentation.authentications.forgetpassword.CourierForgetPasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.forgetpassword.CourierVerifyForgetPassword
import com.mnasat.nashmi.courier.presentation.utiles.PHONE_NUMBER

class StcForgetPasswordActivity : AbstractStcVerifyActivity() {
    override val smsType: Int?
        get() = SmsType.ForgetPasswordCode.type
    override val userType: Int
        get() = UserType.DRIVER

    override fun goToFirebaseVerifyActivity() {
        CourierVerifyForgetPassword.start(this, phoneNumber)
        finish()
    }

    override fun onLoginSuccess(data: LoginResult?) {
        CourierForgetPasswordActivity.start(this)
        finish()
    }

    companion object {

        fun start(context: Context?, mobile: String?) {
            context?.startActivity(Intent(context, StcForgetPasswordActivity::class.java).apply {
                putExtra(PHONE_NUMBER, mobile)

            })
        }
    }
}