package com.mnasat.nashmi.courier.presentation.authentications.login

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.forgetpassword.CourierVerifyForgetPassword
import com.mnasat.nashmi.courier.presentation.authentications.verifyemail.CourierVerifyEmailActivity
import com.mnasat.nashmi.courier.sms_login.StcForgetPasswordActivity

open class CourierLoginWithPasswordActivity : AbstractLoginWithPasswordActivity() {

    override val userType: Int
        get() = UserType.DRIVER

    override fun openForgetVerificationFirebase(passedPhone: String?) {
        CourierVerifyForgetPassword.start(this, phoneNumber)
    }

    override fun openForgetVerificationStc(passedPhone: String?) {
        StcForgetPasswordActivity.start(this@CourierLoginWithPasswordActivity, passedPhone)
    }


    override fun openMainActivity() {
        if (profilePref.getUserInfo().shouldShowVerifyEmailScreen) {
            CourierVerifyEmailActivity.start(
                context = this,
                openHomeWhenClose = true,
                openOnEnterConfirmEmailScreen = false
            )
        } else {
            MainActivity.start(this)
        }
        finish()
    }

    override fun setTitleAndSlogan() {}


    companion object {

        fun start(context: Context?, mobile: String?) {
            context?.startActivity(
                Intent(
                    context,
                    CourierLoginWithPasswordActivity::class.java
                ).apply {
                    putExtra(EXTRA_PHONE, mobile)

                })
        }
    }
}