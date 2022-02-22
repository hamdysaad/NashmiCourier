package com.mnasat.nashmi.courier.sms_login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.app_base.PHONE_NUMBER
import base.shgardi.basestructure.base.authentication.changePhone.ChangePhoneViewModel
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.verificationActivity.sms_verify.AbstractStcVerifyActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.v3_login_sms.model.SmsType
import base.shgardi.basestructure.v3_login_sms.model.change_phone_number.request.ChangePhoneNumberRequest
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import org.koin.android.ext.android.inject

class StcChangePhoneActivity : AbstractStcVerifyActivity() {


    private val viewModel: ChangePhoneViewModel by inject()


    override val smsType: Int?
        get() = SmsType.ValidatePhoneNumber.type
    override val userType: Int
        get() = UserType.DRIVER


    override fun onVerificationSuccess(mobileNumber: String?) {

        FCMManager.prepareFCMToken { token ->
            viewModel.changePhoneNumber(
                ChangePhoneNumberRequest(
                    newPhoneNumber = phoneNumber, userType = UserType.USER, fcmToken = token
                )
            ).observe(this@StcChangePhoneActivity) {
                hideDialogLoading()

                when (it.status) {

                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> {
                        profilePref.setUserInfo(profilePref.getUserInfo().apply {
                            phoneNumber = mobileNumber /*getUserPhoneNumber()*/
                        })

                        finish()
                    }

                    else -> ToastUtils.showErrorToast(this, it.message ?: "Error Changing Phone")

                }
            }
        }
    }

    override fun goToFirebaseVerifyActivity() {
        VerifyChangePhoneActivity.start(this@StcChangePhoneActivity, phoneNumber)
        finish()
    }

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        hideDialogLoading()
    }

    override fun onLoginSuccess(data: LoginResult?) {

    }


    companion object {

        fun start(

            context: Activity?,
            phoneNumber: String?
        ) {
            context?.startActivity(
                Intent(
                    context,
                    VerifyChangePhoneActivity::class.java
                ).apply {
                    putExtra(PHONE_NUMBER, phoneNumber)
                }
            )
        }
    }
}