package com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.enhance_auth.CourierBaseLoginActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCreateAccountVerificationActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.create_password.CourierCreatePasswordActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.login_with_password.CourierLoginWithPasswordActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import org.koin.androidx.viewmodel.ext.android.viewModel


class CourierLoginActivity : CourierBaseLoginActivity() {

    override val userType: Int
        get() = UserType.DRIVER


    override val modelBaseLogin: CourierLoginViewModel by viewModel()


    override val shouldHideCompleteWithoutLogin: Boolean = true

    override fun restartActivity() {
        startActivity(Intent(this, CourierLoginActivity::class.java))
        finish()

    }

    override fun openCreatePassword(mobileNumber: String) {
        CourierCreatePasswordActivity.start(this)

    }

    override fun openVerificationCode(mobileNumber: String) {

        CourierCreateAccountVerificationActivity.start(
                this@CourierLoginActivity,
                "$countryCode$phoneNumber"
        )

        finish()
    }


    override val buttonBackground: Drawable
        get() = ContextCompat.getDrawable(this, R.drawable.button_selector_confirm_yellow)!!

    override val textColor: Int
        get() = super.textColor


    override fun openLoginWithPassword(mobile: String) {
        CourierLoginWithPasswordActivity.start(this, mobile)
        finish()
    }

    override fun goToMain() {
        startActivity(Intent(this@CourierLoginActivity, MainActivity::class.java))
        finish()
    }

    override fun handleUserNotFound(mobile: String) {
        CompleteProfilePrefs.saveStatus(
                CompleteProfilePrefs.LoginStatus(
                        isFirstLogin = true,
                        isSeen = false
                )
        )
    }


    companion object {

        fun start(context: Context?) {
            context?.startActivity(Intent(context, CourierLoginActivity::class.java))
        }
    }


}