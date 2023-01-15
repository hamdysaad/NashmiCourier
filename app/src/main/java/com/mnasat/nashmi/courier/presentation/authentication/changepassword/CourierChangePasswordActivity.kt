package com.mnasat.nashmi.courier.presentation.authentication.changepassword

import android.content.Context
import android.content.Intent
import com.shgardi.authentication.presentation.changepassword.ChangePasswordActivity
import com.shgardi.basecore.data.UserType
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