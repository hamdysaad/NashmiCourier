package com.mnasat.nashmi.courier.presentation.authentications.verifyemail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.presentation.verificationemail.verifyemail.VerifyEmailActivity
import com.mnasat.nashmi.courier.presentation.MainActivity

class CourierVerifyEmailActivity : VerifyEmailActivity() {

    private var isComingFromHome = false

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        isComingFromHome = intent.getBooleanExtra(IS_COMING_FROM_HOME, false)
    }

    override fun closeVerifyEmailActivity() {
        if (isComingFromHome)
            MainActivity.start(this)

        finish()
    }


    companion object {

        private const val IS_COMING_FROM_HOME = "isComingFromHome"

        fun start(context: Context, isComingFromHome: Boolean = false) {
            context.startActivity(
                Intent(
                    context,
                    CourierVerifyEmailActivity::class.java
                ).apply {
                    putExtra(IS_COMING_FROM_HOME, isComingFromHome)
                }
            )
        }
    }
}