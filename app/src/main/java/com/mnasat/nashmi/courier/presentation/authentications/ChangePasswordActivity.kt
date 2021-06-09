package com.mnasat.nashmi.courier.presentation.authentications

import base.shgardi.basestructure.base.authentication.changePassword.AbstractChangePasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.forgetpassword.CourierVerifyForgetPassword

class ChangePasswordActivity : AbstractChangePasswordActivity() {

    override fun openVerification() {
        CourierVerifyForgetPassword.start(this@ChangePasswordActivity, profilePref.getUserInfo().phoneNumber)
        finish()
    }


}