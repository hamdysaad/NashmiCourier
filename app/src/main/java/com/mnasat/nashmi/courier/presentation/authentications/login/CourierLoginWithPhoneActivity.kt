package com.mnasat.nashmi.courier.presentation.authentications.login

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.CourierCreatePasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.createaccount.CourierCreateAccountVerificationActivity
import com.mnasat.nashmi.courier.presentation.base.CourierBaseLoginActivity
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivity
import com.mnasat.nashmi.courier.sms_login.StcVerifyAccountActivity
import org.koin.androidx.viewmodel.ext.android.viewModel


class CourierLoginWithPhoneActivity : CourierBaseLoginActivity() {

    override val userType: Int
        get() = UserType.DRIVER


    override val modelBaseLogin: CourierLoginViewModel by viewModel()


    override val shouldHideCompleteWithoutLogin: Boolean = true

    override fun restartActivity() {
        startActivity(Intent(this, CourierLoginWithPhoneActivity::class.java))
        finish()

    }

    override fun openCreatePassword(mobileNumber: String) {
        CourierCreatePasswordActivity.start(this)

    }

    override fun openVerificationCode(mobileNumber: String) {

        CourierCreateAccountVerificationActivity.start(
            this@CourierLoginWithPhoneActivity,
            "$countryCode$phoneNumber"
        )
        hideDialogLoading()
        // finish()
    }

    override fun openVerifyWithoutFirebase(mobile: String) {
        StcVerifyAccountActivity.start(this@CourierLoginWithPhoneActivity, mobile)
    }

    override val buttonBackground: Drawable
        get() = ContextCompat.getDrawable(this, R.drawable.button_selector_confirm_yellow)!!

    override val textColor: Int
        get() = super.textColor


    override fun openLoginWithPassword(mobile: String) {
        CourierLoginWithPasswordActivity.start(this, mobile)
        //finish()
    }

    override fun openSuspendedScreen(mobile: String) {
        openSuspendActivity()
    }

    private fun openSuspendActivity() {
        startActivity(Intent(this, PendingActivity::class.java))
        finish()
    }

    override fun goToMain() {
        MainActivity.start(this)
        //  finish()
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
            context?.startActivity(Intent(context, CourierLoginWithPhoneActivity::class.java))
        }
    }


}