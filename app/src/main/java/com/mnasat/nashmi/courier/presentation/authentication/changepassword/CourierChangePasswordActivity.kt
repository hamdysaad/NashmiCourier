package com.mnasat.nashmi.courier.presentation.authentication.changepassword

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.authentication.changepassword.ChangePasswordActivity

class CourierChangePasswordActivity : ChangePasswordActivity() {


    override fun getUserType(): Int =  UserType.DRIVER

    companion object {
        fun start(context: Context) {
            context.startActivity(
                Intent(
                    context,
                    CourierChangePasswordActivity::class.java
                )
            )
        }
    }

    override fun getUserType(): Int = UserType.DRIVER
}