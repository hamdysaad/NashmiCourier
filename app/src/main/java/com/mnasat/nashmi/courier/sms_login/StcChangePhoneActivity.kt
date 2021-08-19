package com.mnasat.nashmi.courier.sms_login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import base.shgardi.basestructure.App_base.PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.verificationActivity.sms_verify.AbstractStcVerifyActivity
import base.shgardi.basestructure.v3_login_sms.model.SmsType

class StcChangePhoneActivity : AbstractStcVerifyActivity() {
    private var startVerificationForResult: ActivityResultLauncher<Intent>? = null

    override val smsType: Int?
        get() = SmsType.ValidatePhoneNumber.type
    override val userType: Int
        get() = UserType.DRIVER

    override fun goToFirebaseVerifyActivity() {
        VerifyChangePhoneActivity.start(
            startVerificationForResult,
            this@StcChangePhoneActivity,
            phoneNumber
        )
    }

    override fun onLoginSuccess(data: LoginResult?) {
        setResult(Activity.RESULT_OK, intent)
        onBackPressed()
    }

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        hideDialogLoading()

        startVerificationForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {

                if (it.resultCode == Activity.RESULT_OK) {
                    setResult(Activity.RESULT_OK, intent)
                    onBackPressed()
                }
            }
    }


    companion object {

        fun start(
            startForResult: ActivityResultLauncher<Intent>?,
            context: Activity?,
            phoneNumber: String?
        ) {
            startForResult?.launch(
                Intent(
                    context,
                    StcChangePhoneActivity::class.java
                ).apply {
                    putExtra(PHONE_NUMBER, phoneNumber)
                }
            )
        }
    }
}