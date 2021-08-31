package com.mnasat.nashmi.courier.sms_login

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.changePhone.ChangePhoneViewModel
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.model.LoginResult
import base.shgardi.basestructure.base.authentication.verificationActivity.AbstractVerificationActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.v3_login_sms.model.change_phone_number.request.ChangePhoneNumberRequest
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.utiles.PHONE_NUMBER
import org.koin.android.ext.android.inject

class VerifyChangePhoneActivity : AbstractVerificationActivity() {

    private val viewModel: ChangePhoneViewModel by inject()

    companion object {

        fun start(context: Context?, phoneNumber: String?) {

            context?.startActivity(
                Intent(context, VerifyChangePhoneActivity::class.java).apply {
                    putExtra(PHONE_NUMBER, phoneNumber)
                }
            )
        }
    }

    override val userType: Int
        get() = UserType.DRIVER


    override fun onVerificationSuccess(mobileNumber: String?) {

        FCMManager.prepareFCMToken { token ->
            viewModel.changePhoneNumber(
                ChangePhoneNumberRequest(
                    newPhoneNumber = phoneNumber, userType = UserType.USER, fcmToken = token
                )
            ).observe(this@VerifyChangePhoneActivity) {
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

    override fun onLoginSuccess(data: LoginResult?) {

    }
}
