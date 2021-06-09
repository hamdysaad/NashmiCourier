package com.mnasat.nashmi.courier.presentation.authentications.login

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.forgetpassword.CourierVerifyForgetPassword
import com.mnasat.nashmi.courier.presentation.MainActivity

class CourierLoginWithPasswordActivity : AbstractLoginWithPasswordActivity() {

    override val userType: Int
        get() = UserType.DRIVER


    override fun openMainActivity() {
        MainActivity.start(this)
        finish()
    }

    override fun setTitleAndSlogan() {}


    override fun openForgetVerification(phoneNumber : String?) {
        CourierVerifyForgetPassword.start(this , phoneNumber)
    }


    companion object{

        fun start(context: Context? , mobile : String?){
            context?.startActivity(Intent(context , CourierLoginWithPasswordActivity::class.java).apply {
                putExtra(EXTRA_PHONE , mobile)

            })
        }
    }
}