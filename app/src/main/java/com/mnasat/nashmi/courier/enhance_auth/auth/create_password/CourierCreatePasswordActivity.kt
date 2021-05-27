package com.mnasat.nashmi.courier.enhance_auth.auth.create_password

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.createPassword.base.AbstractCreatePasswordActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.login_with_password.CourierLoginWithPasswordActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

class CourierCreatePasswordActivity : AbstractCreatePasswordActivity() {

    override fun onCreatePasswordSuccess(phoneNumber: String?) {
        MainActivity.start(this )
    }

    companion object{

        fun start(context: Context?){

            context?.startActivity(Intent(context , CourierCreatePasswordActivity::class.java))
        }
    }
}