//package com.mnasat.nashmi.courier.ui.activity.auth.create_password
//
//import android.annotation.SuppressLint
//import android.content.Intent
//import android.os.Bundle
//import android.text.InputType
//import android.view.View
//import android.widget.EditText
//import android.widget.Toast
//import androidx.activity.viewModels
//import androidx.lifecycle.Observer
//import base.shgardi.basestructure.App_base.auth.Auth
//import base.shgardi.basestructure.base.authentication.ProfilePref
//import base.shgardi.basestructure.base.authentication.completeProfile.User
//import com.appizona.yehiahd.fastsave.FastSave
//import com.daimajia.androidanimations.library.Techniques
//import com.daimajia.androidanimations.library.YoYo
//import com.jakewharton.rxbinding.widget.RxTextView
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
//import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordModel
//import com.mnasat.nashmi.courier.ui.activity.PendingActivity
//import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
//import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
//import com.mnasat.nashmi.courier.utilis.*
//import kotlinx.android.synthetic.main.activity_create_password.*
//import kotlinx.android.synthetic.main.activity_create_password.btnConfirm
//import kotlinx.android.synthetic.main.activity_create_password.constraintLayout5
//import kotlinx.android.synthetic.main.activity_create_password.etPassword
//import kotlinx.android.synthetic.main.activity_create_password.etUserNumber
//import kotlinx.android.synthetic.main.activity_create_password.ivPasswordVisibility
//import org.koin.android.ext.android.inject
//import rx.android.schedulers.AndroidSchedulers
//import java.util.concurrent.TimeUnit
//
//class CreatePasswordActivity : BaseActivity(), View.OnClickListener {
//
//    val auth by inject<Auth>()
//    val profilePref by inject<ProfilePref>()
//
//    private var isClicked = false
//
//    private val viewModel by viewModels<AuthViewModel>()
//
//    private var phoneNumber: String? = ""
//    private var countryCode: Int? = 0
//    private var numberWithoutCountryCode: String = ""
//
//
//    private var isForgetPassword = false
//
//    lateinit var userDetails: User
//
//    @SuppressLint("SetTextI18n")
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_create_password)
//
//
//        userDetails = profilePref.getUserInfo()
//        countryCode = userDetails.countryCode
//        numberWithoutCountryCode = userDetails.numberWithoutCountryCode
//
////        Log.d("TestingPhone createpass ", userDetails.countryCode.toString())
////        Log.d("TestingPhone createpass ", userDetails.numberWithoutCountryCode)
////        Log.d("TestingPhone createpass ", userDetails.phoneNumber)
//        phoneNumber = userDetails.phoneNumber
//        userDetails.enteredPassword = false
//        PrefsUtils.setUserInfo(userDetails, this)
//        etUserNumber.setText(phoneNumber)
//
//        checkTextValidity(etPassword, etConfirmPassword, etUserNumber)
//        checkTextValidity(etConfirmPassword, etPassword, etUserNumber)
//
//        observeSetUserPasswordResponse2()
//        observeErrorMessage()
//
//        ivPasswordVisibility.setOnClickListener(this)
//        btnConfirm.setOnClickListener(this)
//
//        isForgetPassword = userDetails.isForgetPassword
//    }
//
//
//    override fun onClick(v: View?) {
//        when (v) {
//            btnConfirm -> {
//                if (checkValidation()) {
//                    if (isForgetPassword) {
//                        forgetPassword()
//                    } else {
//                        SetUserPasswordModel().apply {
//                            password = etPassword.text.toString().trim()
//                            fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
//                            viewModel.setUserPassword(this)
//                        }
//                    }
//                }
//            }
//            ivPasswordVisibility -> {
//                setIcVisibilityIcon()
//            }
//        }
//    }
//
//    override fun onBackPressed() {
//        doToast(this, getString(R.string.please_create_a_password))
//        return
//    }
//
//    private fun checkTextValidity(editTextChanges: EditText, editText1: EditText, editText2: EditText) {
//        RxTextView.textChanges(editTextChanges).debounce(0, TimeUnit.SECONDS)
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe {
//                    when {
//                        editTextChanges.text.toString().isNotEmpty()
//                                && editText1.text.toString().isNotEmpty()
//                        -> {
//                            btnConfirm.setBackgroundResource(R.drawable.active_btn_rounded_bg)
//                        }
//                        else -> {
//                            btnConfirm.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)
//                        }
//                    }
//                }
//    }
//
//
//    private fun setIcVisibilityIcon() {
//        if (isClicked) {
//            isClicked = false
//            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_invisible)
//            etPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
//            etConfirmPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
//
//        } else {
//            isClicked = true
//            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_visible)
//            etPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
//            etConfirmPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
//        }
//    }
//
//
//    private fun checkValidation(): Boolean {
//        val password = etPassword.text.toString().trim()
//        val confirmPassword = etConfirmPassword.text.toString().trim()
//
//        if (password.isEmpty()) {
//            YoYo.with(Techniques.Shake).duration(500).playOn(constraintLayout5)
//            return false
//        }
//
//        if (confirmPassword.isEmpty()) {
//            YoYo.with(Techniques.Shake).duration(500).playOn(constraintLayout6)
//            return false
//        }
//
//        when {
//            !checkInputTextIsEmpty(password) -> {
//                etPassword.error = getString(R.string.create_password_password_validation)
//                return false
//            }
//            !checkInputTextIsEmpty(confirmPassword) -> {
//                etConfirmPassword.error = getString(R.string.create_password_confirm_password_validation)
//                return false
//            }
//        }
//
//        when {
//            !checkInputTextLength(password) -> {
//                etPassword.error = getString(R.string.minimum_length_should_be_6)
//                return false
//            }
//            !checkInputTextLength(confirmPassword) -> {
//                etConfirmPassword.error = getString(R.string.minimum_length_should_be_6)
//                return false
//            }
//        }
//
//        if (password != confirmPassword) {
//            etConfirmPassword.error = getString(R.string.confirm_password_incorrect)
//            return false
//        }
//        return true
//    }
//
//
//    private fun observeSetUserPasswordResponse2() {
//
//            viewModel.userPasswordLiveData.observe(this, Observer {
//                if (it?.response == null) return@Observer
//
//                userDetails.numberWithoutCountryCode = numberWithoutCountryCode
//                userDetails.countryCode = countryCode!!
//                userDetails.verified = true
//                userDetails.accessToken = it.response!!.accessToken!!
//                userDetails.refreshToken = it.response!!.refreshToken!!
//                userDetails.isComplete = it.response!!.isComplete!!
//                userDetails.isActivated = it.response!!.isActivated!!
//                userDetails.isSuspended = it.response!!.isSuspended!!
//                userDetails.hasPassword = it.response!!.hasPassword!!
//                userDetails.enteredPassword = true
//                PrefsUtils.setUserInfo(userDetails, this)
//
//
//                NashmiApplication.accessToken = it.response!!.accessToken!!
//                NashmiApplication.refreshToken = it.response!!.refreshToken!!
//                FastSave.getInstance().saveString(USER_ACCESS_TOKEN,  it.response?.accessToken)
//                FastSave.getInstance().saveString(REFRESH_TOKEN, it.response!!.refreshToken!!)
//
//                //Save Access token
//                auth.saveAuthData(auth.getAuthData()?.also { auth ->
//                    auth.accessToken  = it.response?.accessToken
//                    auth.refreshToken  = it.response?.refreshToken
//                })
//
//
//
//                if (!userDetails.isComplete) {
//                    startActivity(Intent(this, CompleteProfileActivity::class.java))
//                    finish()
//                    return@Observer
//                }
//
//                if ( it.response!!.isSuspended!! || !it.response!!.isActivated!!) {
//                startActivity(Intent(this, PendingActivity::class.java))
//                this.finish()
//                return@Observer
//            }
//
//                if (userDetails.isForgetPassword) {
//                    val user = PrefsUtils.getUserInfo(this)
//                    user.isForgetPassword = false
//                    PrefsUtils.setUserInfo(user, this)
////                Handler().postDelayed({
//
//                    val intent = Intent(this, MainActivity::class.java)
//                    intent.flags =
//                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                    startActivity(intent)
//                    hideKeyboard(this)
//                    finish()
//
////                }, TWO_SECOND)
//
//                }
//
////            navigate to MainActivity when something goes wrong to prevent getting stuck
//                val intent = Intent(this, MainActivity::class.java)
//                intent.flags =
//                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                startActivity(intent)
//                hideKeyboard(this)
//                finish()
//
//
//
//
//            })
//
//
//
//    }
//
//
//    private fun observeErrorMessage() {
//        viewModel.errorMessageLiveData.observe(this, Observer {
//            if (it == null) return@Observer
//            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
//        })
//    }
//
//
//    private fun forgetPassword() {
//        CheckPhoneNumberWithPasswordModel().apply {
//            newPassword = etPassword.text.toString().trim()
//            fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
//            viewModel.forgetPassword(this)
//        }
//        observeForgetPasswordLiveData()
//    }
//
//    private fun observeForgetPasswordLiveData() {
//        viewModel.forgetPasswordLiveData.observe(this, Observer {
//            if (it?.response == null) return@Observer
//            userDetails.numberWithoutCountryCode = numberWithoutCountryCode
//            userDetails.countryCode = countryCode!!
//            userDetails.verified = true
//            userDetails.accessToken = it.response!!.accessToken!!
//            userDetails.refreshToken = it.response!!.refreshToken!!
//            userDetails.isComplete = it.response!!.isComplete!!
//            userDetails.isActivated = it.response!!.isActivated!!
//            userDetails.isSuspended = it.response!!.isSuspended!!
//            userDetails.hasPassword = it.response!!.hasPassword!!
//            userDetails.enteredPassword = true
//            PrefsUtils.setUserInfo(userDetails, this)
//
//
//            NashmiApplication.accessToken = userDetails.accessToken
//            NashmiApplication.refreshToken = userDetails.refreshToken
//            FastSave.getInstance().saveString(USER_ACCESS_TOKEN,  it.response?.accessToken)
//            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response?.refreshToken)
//
//            //Save Access token
//            auth.saveAuthData(auth.getAuthData()?.also {auth ->
//                auth.accessToken  = it.response?.accessToken
//                auth.refreshToken  = it.response?.refreshToken
//            })
//
//
//            if (!userDetails.isComplete) {
//                startActivity(Intent(this, CompleteProfileActivity::class.java))
//                finish()
//                return@Observer
//            }
//
//            if ( it.response!!.isSuspended!! || !it.response!!.isActivated!!) {
//                startActivity(Intent(this, PendingActivity::class.java))
//                this.finish()
//                return@Observer
//            }
//
//            if (userDetails.isForgetPassword) {
//                val user = PrefsUtils.getUserInfo(this)
//                user.isForgetPassword = false
//                PrefsUtils.setUserInfo(user, this)
//                if(user.isComplete && user.isActivated && !user.isSuspended){
//                    val intent = Intent(this, MainActivity::class.java)
//                    intent.flags =
//                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                    startActivity(intent)
//                    hideKeyboard(this)
//                    finish()
//                }
//
//            }
//
////            navigate to MainActivity when something goes wrong to prevent getting stuck
//            val intent = Intent(this, MainActivity::class.java)
//            intent.flags =
//                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//            startActivity(intent)
//            hideKeyboard(this)
//            finish()
//
//
//
//
//
//        })
//    }
//
//}
