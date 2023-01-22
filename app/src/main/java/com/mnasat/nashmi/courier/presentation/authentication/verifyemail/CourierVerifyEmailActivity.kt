package com.mnasat.nashmi.courier.presentation.authentication.verifyemail

import android.content.Context
import android.os.Bundle
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.USER_TYPE
import com.shgardi.authentication.presentation.VerifyEmailActivity
import com.shgardi.basecore.data.UserType
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierVerifyEmailActivity : VerifyEmailActivity() {

    private var openHomeWhenClose = false

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        openHomeWhenClose = intent.getBooleanExtra(OPEN_HOME_WHEN_CLOSE, false)
    }

    override fun closeVerifyEmailActivity() {
        if (openHomeWhenClose)
            MainActivity.start(this)

        finish()
    }

    override fun getUserType(): Int = UserType.DRIVER.typeId


    companion object {

        private const val OPEN_HOME_WHEN_CLOSE = "openHomeWhenClose"

        fun start(
            context: Context,
            openHomeWhenClose: Boolean = false,
            openOnEnterConfirmEmailScreen: Boolean = false
        ) {
            context.startActivity(
                startIntent(
                    context = context,
                    className = CourierVerifyEmailActivity::class.java,
                    openOnEnterConfirmEmailScreen = openOnEnterConfirmEmailScreen
                ).apply {
                    putExtra(OPEN_HOME_WHEN_CLOSE, openHomeWhenClose)
                }
            )
        }
    }
}