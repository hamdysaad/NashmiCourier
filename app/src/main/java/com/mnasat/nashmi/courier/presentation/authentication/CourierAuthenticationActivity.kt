package com.mnasat.nashmi.courier.presentation.authentication

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.authentication.AuthenticationActivity
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivity

class CourierAuthenticationActivity : AuthenticationActivity() {
    override val userType: Int
        get() = UserType.DRIVER

    override fun goToMainScreen(withoutLogin: Boolean) {
        MainActivity.start(this)
    }

    override fun goToUserSuspendedScreen() {
        startActivity(Intent(this, PendingActivity::class.java))
    }

    companion object{
        fun start(context: Context) {
            context.startActivity(Intent(context, CourierAuthenticationActivity::class.java))
        }
    }

}