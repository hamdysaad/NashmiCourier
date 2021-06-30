package com.mnasat.nashmi.courier.presentation.authentications

import base.shgardi.basestructure.base.authentication.changePhone.ChangePhoneActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.doToast

class ChangeCourierPhoneActivity : ChangePhoneActivity() {


    override fun onVerificationSuccess() {
        setResult(RESULT_OK)
        doToast(this, getText(R.string.phone_number_changed_successfully).toString())
        finish()
    }

}