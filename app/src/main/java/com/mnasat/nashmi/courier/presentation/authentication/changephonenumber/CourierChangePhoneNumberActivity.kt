package com.mnasat.nashmi.courier.presentation.authentication.changephonenumber

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.authentication.changephonenumber.ChangePhoneNumberActivity

class CourierChangePhoneNumberActivity : ChangePhoneNumberActivity() {

    override fun getUserType(): Int = UserType.DRIVER


    companion object {
        fun start(context: Context) {
            context.startActivity(
                Intent(context, CourierChangePhoneNumberActivity::class.java)
            )
        }
    }
}