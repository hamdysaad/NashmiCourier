package com.mnasat.nashmi.courier.enhance_auth.auth.changePassword

import base.shgardi.basestructure.base.authentication.changePassword.AbstractChangePasswordActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.forget_password.CourierVerifyForgetPassword

class ChangePasswordActivity : AbstractChangePasswordActivity() {

    override fun openVerification() {
        CourierVerifyForgetPassword.start(this@ChangePasswordActivity, profilePref.getUserInfo().phoneNumber)
        finish()
    }


}