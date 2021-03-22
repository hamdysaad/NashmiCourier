package com.mnasat.nashmi.courier.enhance_auth.auth.login_with_password

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.forget_password.CourierVerifyForgetPassword
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

class CourierLoginWithPasswordActivity : AbstractLoginWithPasswordActivity() {

    override val userType: Int
        get() = UserType.DRIVER

    override fun openMainActivity() {
       startActivity(Intent(this@CourierLoginWithPasswordActivity, MainActivity::class.java))
        finish()
    }


    override fun openForgetVerification(phoneNumber: String?) {
        CourierVerifyForgetPassword.start(this, phoneNumber)
    }


    companion object {

        fun start(context: Context?, mobile: String?) {
            context?.startActivity(Intent(context, CourierLoginWithPasswordActivity::class.java).apply {
                putExtra(EXTRA_PHONE, mobile)

            })
        }
    }
}