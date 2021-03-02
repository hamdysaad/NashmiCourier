package com.mnasat.nashmi.menu_auth.activity

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.menu_auth.NewAbstractVerificationActivity
import com.mnasat.nashmi.ui.activity.auth.ProfilePref
import com.mnasat.nashmi.ui.activity.login.LoginViewModel
import com.mnasat.nashmi.ui.activity.main.MainActivity
import com.mnasat.nashmi.utilis.FIREBASE_VERIFICATION_ID
import com.mnasat.nashmi.utilis.PHONE_NUMBER
import com.mnasat.nashmi.utilis.getFirebaseToken
import com.mnasat.nashmi.utilis.getUserPhoneNumber
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class VerificationCodeActivity : NewAbstractVerificationActivity(), View.OnClickListener {


    val profilePref by inject<ProfilePref>()
    val model by viewModel<LoginViewModel>()


    override fun onVerificationSuccess() {

        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            phoneNumber = getUserPhoneNumber()
        })
        getFirebaseToken { token ->
            if (token == null) showErrorMsgDialog("Error")

            token?.let {
                getUserPhoneNumber().let { number ->
                    model.login( this , number, it).observe(this, Observer {

                        hideDialogLoading()

                        when (it.status) {

                            Status.LOADING -> showDialogLoading()

                            Status.SUCCESS -> {
                                if (it.data?.isComplete == false) {
                                    openCompleteActivity()
                                    return@Observer
                                }

                                if (it.data?.hasPassword == false) {
//                            startActivity(Intent(this, CreatePasswordActivity::class.java))
                                    startActivity(Intent(this, CreatePasswordActivity::class.java))
                                    finish()
                                    return@Observer
                                }



                                openMainActivity()
                            }

                            else -> showErrorMsgDialog(it.message ?: getAnErrorOccuredMsg())
                        }
                    })
                }
            }
        }
    }

    private fun openMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        com.mnasat.nashmi.utilis.hideKeyboard(this)
        finish()
    }

    private fun openCompleteActivity() {
//        startActivity(Intent(this, CompleteProfileActivity::class.java))
        startActivity(Intent(this, com.mnasat.nashmi.menu_auth.activity.CompleteProfileActivity::class.java))
        finish()
    }

    companion object {

        fun start(context: Context, countryCode: String, phoneNumber: String, verificationId: String) {
//            val intent = Intent(context, VerificationActivity::class.java)
            val intent = Intent(context, VerificationCodeActivity::class.java)
            intent.putExtra(PHONE_NUMBER, phoneNumber)
            intent.putExtra(FIREBASE_VERIFICATION_ID, verificationId)
            context.startActivity(intent)
        }

    }


}