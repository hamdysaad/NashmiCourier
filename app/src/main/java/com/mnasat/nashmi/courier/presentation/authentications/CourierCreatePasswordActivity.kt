package com.mnasat.nashmi.courier.presentation.authentications

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.createPassword.base.AbstractCreatePasswordActivity
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPasswordActivity
import com.mnasat.nashmi.courier.presentation.utiles.LogoutUtils
import org.koin.android.ext.android.inject

class CourierCreatePasswordActivity : AbstractCreatePasswordActivity() {

    private val logoutUtils by inject<LogoutUtils>()

    override fun onCreatePasswordSuccess(phoneNumber: String?) {
        UserSettingPrefs.setOpenChangePassword(false)
        MainActivity.start(this )
    }


    override fun onCreatePasswordError(phoneNumber: String?) {
        super.onCreatePasswordError(phoneNumber)
        logoutUtils.logOut()
        UserSettingPrefs.setOpenChangePassword(false)
        CourierLoginWithPasswordActivity.start(this, phoneNumber)
        finish()
    }

    companion object{

        fun start(context: Context?){
            context?.startActivity(Intent(context , CourierCreatePasswordActivity::class.java))
        }
    }
}