package com.mnasat.nashmi.courier.sms_login

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.App_base.PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.verificationActivity.sms_verify.AbstractStcVerifyActivity
import base.shgardi.basestructure.v3_login_sms.model.SmsType
import com.mnasat.nashmi.courier.presentation.authentications.CourierCreatePasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.createaccount.CourierCreateAccountVerificationActivity
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.presentation.completeprofile.NewestCourierCompleteProfileActivity

class StcVerifyAccountActivity : AbstractStcVerifyActivity() {
    override val smsType: Int?
        get() = SmsType.UserSMSVerificationAuthCode.type

    override val userType: Int
        get() = UserType.DRIVER

    override fun goToFirebaseVerifyActivity() {
        CourierCreateAccountVerificationActivity.start(
            this@StcVerifyAccountActivity,
            phoneNumber.orEmpty()
        )
        finish()
    }

    override fun onLoginSuccess(data: LoginResult?) {
        if (data?.isComplete == false && profilePref.getUserInfo().userType != UserType.STORE) {
            openCompleteActivity()
            return
        }


        if (data?.hasPassword == false) {
            openCreatePasswordActivity()
            return
        }

        CourierLoginWithPhoneActivity.start(this)
        finish()
    }

    private fun openCreatePasswordActivity() {
        CourierCreatePasswordActivity.start(this)
        finish()
    }


    private fun openCompleteActivity() {
        NewestCourierCompleteProfileActivity.start(this, "") // TODO
        finish()
    }

    companion object {

        fun start(
            context: Context,
            phoneNumber: String
        ) {
            val intent = Intent(context, StcVerifyAccountActivity::class.java)
            intent.putExtra(PHONE_NUMBER, phoneNumber)
            context.startActivity(intent)
        }
    }
}