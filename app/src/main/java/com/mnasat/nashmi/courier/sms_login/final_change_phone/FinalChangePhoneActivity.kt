package com.mnasat.nashmi.courier.sms_login.final_change_phone

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.ObservableField
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialog
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialogType
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.dialog.SelectCountryCodeDialog
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.utils.checkSARegex
import base.shgardi.basestructure.v3_login_sms.model.change_phone_number.request.ChangePhoneNumberRequest
import base.shgardi.basestructure.v3_login_sms.model.verify_phone_number.request.VerifyPhoneNumberRequest
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAuthChangePhoneNumberBinding
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.setCountryCode
import com.mnasat.nashmi.courier.sms_login.StcChangePhoneActivity
import com.mnasat.nashmi.courier.sms_login.VerifyChangePhoneActivity
import kotlinx.android.synthetic.main.activity_auth_change_phone_number.*
import org.koin.android.ext.android.inject

class FinalChangePhoneActivity : BaseActivity<ActivityAuthChangePhoneNumberBinding>() {

    private var startVerificationForResult: ActivityResultLauncher<Intent>? = null

    val maxlengthPhoneNumber = ObservableField<Int>(9)
    private var currentCountryCode: String? = ""
    private var newCountryCode = ""
    private var currentPhoneNumber = ""
    private var newPhoneNumber = ""
    private var selectedCountryCode = COUNTRY_CODE_SAUDI

    private val viewModel: FinalChangePhoneViewModel by inject()

    override val layoutRes: Int
        get() = R.layout.activity_auth_change_phone_number

    override fun initUI(savedInstanceState: Bundle?) {

        binding?.currentNumber = viewModel.getCurrentNumber()
        binding?.changePhoneActivity = this@FinalChangePhoneActivity

        currentPhoneNumber = viewModel.getCurrentNumber() ?: ""

        if (!currentPhoneNumber.isNullOrEmpty())
            binding?.tvCountryCodeNumber?.setCountryForNameCode(setCountryCode(currentPhoneNumber))

        startVerificationForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {

                if (it.resultCode == Activity.RESULT_OK) {
                    val phoneNumber = it.data?.getStringExtra(PHONE_NUMBER)

                    if (phoneNumber.isNullOrEmpty()) {
                        ToastUtils.showErrorToast(this, getString(R.string.phone_not_verified))
                    } else
                        changePhone(phoneNumber)
                }
            }


    }

    fun checkNumber() {
        binding?.btnConfirmChangePhone?.isEnabled = false
        newPhoneNumber = binding?.etConfirmNumber?.text.toString().trim()
        newCountryCode = /*binding?.tvCountryCodeConfirmNumber?.selectedCountryCode.toString()*/
            selectedCountryCode
        currentCountryCode = binding?.tvCountryCodeNumber?.selectedCountryCode.toString()
        currentPhoneNumber = binding?.etCurrentNumber?.text.toString().trim()

        if (newCountryCode == COUNTRY_CODE_SAUDI) {
            if (!checkSARegex(newPhoneNumber)) {
                YoYo.with(Techniques.Shake).duration(500).playOn(ll_confirm_number)
                doToast(this, getString(R.string.please_enter_a_valid_phone_number))
                binding?.btnConfirmChangePhone?.isEnabled = true
                return
            }

        }
        if (currentPhoneNumber == newPhoneNumber) {
            YoYo.with(Techniques.Shake).duration(500).playOn(ll_confirm_number)
            doToast(this, getString(R.string.enter_different_number))
            binding?.btnConfirmChangePhone?.isEnabled = true
            return
        }

        if (checkInputPhoneLength(newPhoneNumber)) {

            binding?.btnConfirmChangePhone?.isEnabled = true

            if (newPhoneNumber.first() == '0')
                newPhoneNumber = newPhoneNumber.substring(1)

            verifyNewPhoneNumber()
        }
    }

    private fun verifyNewPhoneNumber() {
        val phoneNumber = "$newCountryCode$newPhoneNumber"

        viewModel.verifyPhoneNumber(
            VerifyPhoneNumberRequest(
                phoneNumber = phoneNumber
            )
        ).observe(this@FinalChangePhoneActivity) {
            hideDialogLoading()
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    if (it?.data?.valid == false) {
                        AuthCustomDialog().showDialog(
                            this,
                            AuthCustomDialogType.CANT_CHANGE_PHONE_NUMBER
                        )
                        Handler(Looper.getMainLooper()).postDelayed({
                            YoYo.with(Techniques.Shake).duration(500).playOn(ll_confirm_number)
                            binding?.btnConfirmChangePhone?.isEnabled = true
                        }, base.shgardi.basestructure.App_base.TWO_SECOND)
                        return@observe
                    }
                    if (it?.data?.isSMSSent == true) {
                        startVerificationForResult?.launch(
                            Intent(
                                this@FinalChangePhoneActivity,
                                StcChangePhoneActivity::class.java
                            ).apply {
                                putExtra(
                                    base.shgardi.basestructure.App_base.PHONE_NUMBER,
                                    phoneNumber
                                )
                            })
                        /* ChangePhoneStcVerifyActivity.start(
                             this@FinalChangePhoneActivity,
                             "$newCountryCode$newPhoneNumber"
                         )*/
                        return@observe
                    }

                    VerifyChangePhoneActivity.start(
                        startVerificationForResult,
                        this@FinalChangePhoneActivity,
                        "$newCountryCode$newPhoneNumber"
                    )

                }
                Status.ERROR -> showErrorMsgDialog(
                    it?.message ?: "Error Verifying Phone Number"
                )
                else -> {

                }
            }

        }
    }

    private fun changePhone(newPhoneNumber: String) {

        FCMManager.prepareFCMToken { token ->
            viewModel.changePhoneNumber(
                ChangePhoneNumberRequest(
                    newPhoneNumber = newPhoneNumber, userType = UserType.USER, fcmToken = token
                )
            ).observe(this@FinalChangePhoneActivity) {
                hideDialogLoading()

                when (it.status) {

                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> finish()

                    else -> ToastUtils.showErrorToast(this, it.message ?: "Error")

                }
            }
        }


        /*viewModel.changePhone(this, newPhoneNumber).observe(this, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> finish()

                else -> ToastUtils.showErrorToast(this, it.message ?: getAnErrorOccuredMsg())

            }
        })*/
    }

    companion object {
        const val NEED_NUMBER = 12544

        fun start(context: Context?) {
            context?.startActivity(Intent(context, FinalChangePhoneActivity::class.java))
        }
    }

    fun showCountryCodeDialog() {
        SelectCountryCodeDialog.showDialog(
            this@FinalChangePhoneActivity,
            object : SelectCountryCodeDialog.CountryCodeListener {
                override fun onChooseKSA() {
                    selectedCountryCode = COUNTRY_CODE_SAUDI
                    tvCountryCodeConfirmNumber.text = COUNTRY_CODE_SAUDI
                    tvCountryCodeConfirmNumber.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_auth_ksa,
                        0,
                        0,
                        0
                    )
                    if (binding?.etConfirmNumber?.text?.length == 10) {
                        binding?.etConfirmNumber?.setText(
                            binding?.etConfirmNumber?.text?.substring(
                                0,
                                binding?.etConfirmNumber?.text?.length!! - 1
                            )
                        )
                    }
                    maxlengthPhoneNumber.set(9)
                }

                override fun onChooseEG() {
                    selectedCountryCode = COUNTRY_CODE_EGYPT
                    tvCountryCodeConfirmNumber.text = COUNTRY_CODE_EGYPT
                    tvCountryCodeConfirmNumber.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_auth_eg,
                        0,
                        0,
                        0
                    )
                    maxlengthPhoneNumber.set(10)
                }

            },
            selectedCountryCode
        )
    }
}