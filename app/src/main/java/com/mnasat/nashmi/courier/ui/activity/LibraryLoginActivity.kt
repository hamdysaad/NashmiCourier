package com.mnasat.nashmi.courier.ui.activity

import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.courierLogin.CourierLoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

class LibraryLoginActivity : CourierLoginActivity(){

    override fun restartActivity() {
        startActivity(Intent(this@LibraryLoginActivity, LibraryLoginActivity::class.java))
    }

    override fun goToMain() {
        startActivity(Intent(this@LibraryLoginActivity, MainActivity::class.java))
    }
}