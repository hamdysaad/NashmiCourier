package com.mnasat.nashmi.courier.presentation.authentications.login

import android.os.Bundle
import android.os.Handler
import android.os.Looper

class HamdyCourierLoginWithPassword : CourierLoginWithPasswordActivity() {



    override fun initUI(savedInstanceState: Bundle?) {

        val mobile = "+201063271529"
        intent.putExtra(EXTRA_PHONE, mobile)
        super.initUI(savedInstanceState)

        Handler(Looper.getMainLooper()).postDelayed({
            binding?.etNewPassword?.setText("123456")
            binding?.btnLogin?.performClick()
        }, 2 * 1000L)
    }
}