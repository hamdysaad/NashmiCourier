package com.mnasat.nashmi.courier.presentation.authentications

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.createPassword.base.AbstractCreatePasswordActivity
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity

class CourierCreatePasswordActivity : AbstractCreatePasswordActivity() {


    override fun onCreatePasswordSuccess(phoneNumber: String?) {
        UserSettingPrefs.setOpenChangePassword(false)
        MainActivity.start(this )
    }


    companion object{

        fun start(context: Context?){
            context?.startActivity(Intent(context , CourierCreatePasswordActivity::class.java))
        }
    }
}