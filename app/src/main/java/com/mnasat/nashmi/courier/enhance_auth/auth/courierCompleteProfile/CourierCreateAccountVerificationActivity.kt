package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.App_base.PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.verificationActivity.AbstractVerificationActivity
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.create_password.CourierCreatePasswordActivity

class CourierCreateAccountVerificationActivity : AbstractVerificationActivity() {


    companion object {

        fun start(
                context: Context,
                phoneNumber: String
        ) {
            val intent = Intent(context, CourierCreateAccountVerificationActivity::class.java)
            intent.putExtra(PHONE_NUMBER, phoneNumber)
            context.startActivity(intent)
        }
    }

    override val userType: Int
        get() = UserType.DRIVER

    override fun onError(message: String?) {
        ToastUtils.showErrorToast(this, message ?: getString(R.string.anErrorOccured))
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

        CourierLoginActivity.start(this)
        finish()
    }


    private fun openCreatePasswordActivity() {

        CourierCreatePasswordActivity.start(this)
        finish()
    }


    private fun openMainActivity() {

        showSuccessMsgDialog("openMainActivity")
    }

    private fun openCompleteActivity() {
        NewestCourierCompleteProfileActivity.start(this, "") // TODO
        finish()
    }
}