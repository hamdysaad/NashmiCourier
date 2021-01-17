package com.mnasat.nashmi.courier.newLibraryAuth

import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.courierLogin.CourierLoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

class NewLibraryLoginActivity  : CourierLoginActivity(){

    override fun restartActivity() {
        startActivity(Intent(baseContext,NewLibraryLoginActivity::class.java) )
    }


    override fun goToMain() {
        startActivity(Intent(this@NewLibraryLoginActivity, MainActivity::class.java))
    }
}