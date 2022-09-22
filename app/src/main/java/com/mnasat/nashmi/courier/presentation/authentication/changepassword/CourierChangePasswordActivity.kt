package com.mnasat.nashmi.courier.presentation.authentication.changepassword

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.presentation.authentication.changepassword.ChangePasswordActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierChangePasswordActivity : ChangePasswordActivity() {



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

    override fun getUserType(): Int = UserType.DRIVER.typeId
}