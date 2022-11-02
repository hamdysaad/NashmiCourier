package com.mnasat.nashmi.courier.presentation.authentication.changephonenumber

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.presentation.authentication.changephonenumber.ChangePhoneNumberActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierChangePhoneNumberActivity : ChangePhoneNumberActivity() {

    override fun getUserType(): Int =  UserType.DRIVER.typeId

    companion object {
        fun start(context: Context) {
            context.startActivity(
                Intent(context, CourierChangePhoneNumberActivity::class.java)
            )
        }
    }
}