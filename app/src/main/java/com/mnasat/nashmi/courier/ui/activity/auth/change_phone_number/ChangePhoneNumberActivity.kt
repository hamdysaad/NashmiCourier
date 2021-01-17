//package com.mnasat.nashmi.courier.ui.activity.auth.change_phone_number
//
//import android.app.AlertDialog
//import android.content.Intent
//import android.os.Bundle
//import android.os.Handler
//import android.view.View
//import android.widget.Toast
//import androidx.lifecycle.Observer
//import androidx.lifecycle.ViewModelProviders
//import com.appizona.yehiahd.fastsave.FastSave
//import com.daimajia.androidanimations.library.Techniques
//import com.daimajia.androidanimations.library.YoYo
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.data.User
//import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberModel
//import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
//import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkInputPhoneLength
//import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkTextValidity
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity
//import com.mnasat.nashmi.courier.ui.dialogs.AuthCustomDialog
//import com.mnasat.nashmi.courier.utilis.*
//import dmax.dialog.SpotsDialog
//import kotlinx.android.synthetic.main.activity_change_phone_number.*
//
//class ChangePhoneNumberActivity : BaseActivity(), View.OnClickListener {
//
//    private var currentCountryCode = ""
//    private var newCountryCode = 0
//    private var currentPhoneNumber = ""
//    private var newPhoneNumber = ""
//    private lateinit var viewModel: AuthViewModel
//    private var dialog: AlertDialog? = null
//
//    lateinit var user: User
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_change_phone_number)
//
//        user = PrefsUtils.getUserInfo(this)
//        tvNewCountryCode.setCustomMasterCountries(customCountryCodes)
//
//        viewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)
//        dialog = SpotsDialog
//                .Builder()
//                .setCancelable(false)
//                .setTheme(R.style.CustomSpotDialog)
//                .setContext(this)
//                .build()
//
//        currentCountryCode = FastSave.getInstance().getString(DRIVER_PHONE_NUMBER, "")
//
//        if (currentCountryCode.isNotEmpty()) {
//            when {
//                currentCountryCode.startsWith("+2") -> {
//                    tvCurrentCountryCode.text = COUNTRY_CODE_EGYPT
//                    etCurrentPhoneNumber.text = currentCountryCode.substring(2)
//                }
//                else -> {
//                    tvCurrentCountryCode.text = COUNTRY_CODE_SAUDI
//                    etCurrentPhoneNumber.text = currentCountryCode.substring(5)
//                }
//            }
//        }
//        checkTextValidity(etNewPhoneNumber, btnNext)
//        observeErrorMessage()
//        observeValidatePhoneNumber()
//
//        btnNext.setOnClickListener(this)
//        ivBack.setOnClickListener(this)
//    }
//
//    override fun onClick(v: View?) {
//        when (v) {
//            btnNext -> {
//                dialog?.show()
//                newPhoneNumber = etNewPhoneNumber.text.toString().trim()
//                newCountryCode = tvNewCountryCode.selectedCountryCodeAsInt
//                currentCountryCode = tvCurrentCountryCode.text.toString().trim()
//                currentPhoneNumber = etCurrentPhoneNumber.text.toString().trim()
//
//                if (newPhoneNumber == currentPhoneNumber) {
//                    Toast.makeText(this, getString(R.string.phone_numbers_shouldnt_be_the_same), Toast.LENGTH_SHORT).show()
//                    YoYo.with(Techniques.Shake).duration(500).playOn(constraintLayout2)
//                    dialog!!.dismiss()
//                    return
//                }
//
//                if (!checkInputPhoneLength(newPhoneNumber)) {
//                    YoYo.with(Techniques.Shake).duration(500).playOn(constraintLayout2)
//                    return
//                }
//
//                if (newPhoneNumber.first() == '0')
//                    newPhoneNumber = newPhoneNumber.substring(1)
//
//                ValidatePhoneNumberModel().apply {
//                    phoneNumber = "+$newCountryCode$newPhoneNumber"
//                    viewModel.validatePhoneNumber(this)
//                }
//
//
//            }
//
//            ivBack -> {
//                finish()
//            }
//        }
//    }
//
//    private fun observeValidatePhoneNumber() {
//        viewModel.validatePhoneNumberLiveData.observe(this, Observer {
//            if (it?.response == null) {
//                dialog?.dismiss()
//                return@Observer
//            }
//
//            if (!it.response!!.valid!!) {
//                AuthCustomDialog().showDialog(this, CANT_CHANGE_PHONE_NUMBER)
//                Handler().postDelayed({
//                    try {
//                        YoYo.with(Techniques.Shake).duration(500).playOn(constraintLayout2)
//                    } catch (e: Exception) {
//                    }
//                }, TWO_SECOND)
//                dialog?.dismiss()
//                return@Observer
//            }
//            user.isChangingPhone = true
//            PrefsUtils.setUserInfo(user, this)
//
//           val intent =  Intent(this, VerificationActivity::class.java)
//            intent.putExtra("ActivityName", ChangePhoneNumberActivity::class.java.name.toString())
//            intent.putExtra(PHONE_NUMBER_WITHOUT_COUNTRY_CODE, newPhoneNumber)
//            intent.putExtra(COUNTRY_CODE, newCountryCode)
//            startActivity(intent)
//
//            finish()
//            dialog?.dismiss()
//
//        })
//    }
//
//    private fun observeErrorMessage() {
//        viewModel.errorMessageLiveData.observe(this, Observer {
//            if (it == null) return@Observer
//            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
//        })
//    }
//
//}
