//package com.mnasat.nashmi.courier.ui.activity.auth.set_user_password
//
//import android.annotation.SuppressLint
//import android.content.Intent
//import android.os.Bundle
//import android.os.Handler
//import android.text.InputType
//import android.view.View
//import android.widget.EditText
//import android.widget.Toast
//import androidx.activity.viewModels
//import androidx.lifecycle.Observer
//import base.shgardi.basestructure.App_base.auth.Auth
//import com.appizona.yehiahd.fastsave.FastSave
//import com.daimajia.androidanimations.library.Techniques
//import com.daimajia.androidanimations.library.YoYo
//import com.jakewharton.rxbinding.widget.RxTextView
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.data.User
//import com.mnasat.nashmi.courier.model.auth.login_with_password.LoginWithPasswordModel
//import com.mnasat.nashmi.courier.ui.activity.PendingActivity
//import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
//import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkInputTextIsEmpty
//import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkInputTextLength
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
//import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
//import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity
//import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
//import com.mnasat.nashmi.courier.ui.dialogs.AuthCustomDialog
//import com.mnasat.nashmi.courier.utilis.*
//import kotlinx.android.synthetic.main.activity_set_password.*
//import org.koin.android.ext.android.inject
//import rx.android.schedulers.AndroidSchedulers
//import java.util.concurrent.TimeUnit
//
//class SetPasswordActivity : BaseActivity(), View.OnClickListener {
//
//    val auth by inject<Auth>()
//    private var isClicked = false
//    private val viewModel by viewModels<AuthViewModel>()
//
//    private var countryCode: String? = ""
//    private var phoneNumber = ""
//
//    lateinit var user: User
//
//    @SuppressLint("SetTextI18n")
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_set_password)
//
//
//        user = PrefsUtils.getUserInfo(this)
//        countryCode = user.countryCode.toString()
//        phoneNumber = user.numberWithoutCountryCode
//
////        countryCode = FastSave.getInstance().getString(USER_COUNTRY_CODE, countryCode)
////        phoneNumber = FastSave.getInstance().getString(USER_PHONE_NUMBER, phoneNumber)
//        user.enteredPassword = false
//        PrefsUtils.setUserInfo(user, this)
//
//        etUserNumber.text = user.phoneNumber
//
//        observeLoginWithPasswordResponse()
//
//        checkTextValidity(etPassword)
//
//        tvForgetPassword.setOnClickListener(this)
//        btnConfirm.setOnClickListener(this)
//        ivPasswordVisibility.setOnClickListener(this)
//    }
//
//
//    private fun checkTextValidity(editTextChanges: EditText) {
//        RxTextView.textChanges(editTextChanges).debounce(0, TimeUnit.SECONDS)
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe {
//                    when {
//                        editTextChanges.text.toString().isNotEmpty() -> {
//                            btnConfirm.setBackgroundResource(R.drawable.active_btn_rounded_bg)
//                        }
//                        else -> {
//                            btnConfirm.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)
//                        }
//                    }
//                }
//    }
//
//    override fun onBackPressed() {
//        val intent = Intent(this, LoginActivity::class.java)
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//        startActivity(intent)
//        finish()
//    }
//
//    private fun setIcVisibilityIcon() {
//        if (isClicked) {
//            isClicked = false
//            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_invisible)
//            etPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
//        } else {
//            isClicked = true
//            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_visible)
//            etPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
//
//        }
//    }
//
//
//    override fun onClick(v: View?) {
//        when (v) {
//            tvForgetPassword -> {
//                user.isForgetPassword = true
//                PrefsUtils.setUserInfo(user, this)
//                val intent = Intent(this, VerificationActivity::class.java)
//                intent.putExtra("ActivityName", SetPasswordActivity::class.java.name.toString())
//                startActivity(intent)
//                this@SetPasswordActivity.finish()
//            }
//            btnConfirm -> {
//                if (checkValidation()) {
//                    LoginWithPasswordModel().apply {
////                        phoneNumber = when {
////                            /*etUserNumber.text.toString()*/this@SetPasswordActivity2.phoneNumber.trim().length > 9 && /*etUserNumber.text.toString()*/this@SetPasswordActivity2.phoneNumber.trim().startsWith("0") ->
////                                countryCode + "" + etUserNumber.text.toString().trim().substring(1)
////
////                            else -> countryCode + "" + /*etUserNumber.text.toString()*/this@SetPasswordActivity2.phoneNumber.trim()
////                        }
//
//                        phoneNumber = user.phoneNumber
//                        password = etPassword.text.toString().trim()
//
//                        // todo remove fast save
//                        fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
//                        viewModel.loginWithPassword(this)
//
//                    }
//                }
//            }
//
//            ivPasswordVisibility -> {
//                setIcVisibilityIcon()
//            }
//        }
//    }
//
//    private fun observeLoginWithPasswordResponse() {
//        viewModel.loginWithPasswordResponseLiveData.observe(this, Observer {
//            if (it?.response == null) return@Observer
//
//
//            val isActivated = it.response!!.isActivated
//            val isSuspended = it.response!!.isSuspended
//            val userAccessToken = it.response!!.accessToken
//            val refreshToken = it.response!!.refreshToken
//
//            user.enteredPassword = true
//            user.accessToken = it.response!!.accessToken!!
//            user.refreshToken = it.response!!.refreshToken!!
//            user.isComplete = it.response!!.isComplete!!
//            user.verified = true
//            user.hasPassword = true
//            PrefsUtils.setUserInfo(user, this)
//
//            // todo remove fast save
//            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, userAccessToken)
//            FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)
//
//            //Save Access token
//            auth.saveAuthData(auth.getAuthData()?.also {
//                it.accessToken  = userAccessToken
//                it.refreshToken  =  refreshToken
//            })
//
//
//
//
//            if (userAccessToken!!.isNotEmpty()) {
//                AuthCustomDialog().showDialog(this, LOG_IN)
//
//                Handler().postDelayed({
//                    when {
//                        isActivated!! && !isSuspended!! -> {
//                            val intent = Intent(this, MainActivity::class.java)
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                            startActivity(intent)
//                        }
//                        isSuspended!! || !isActivated -> {
//                            startActivity(Intent(this, PendingActivity::class.java))
//                            this.finish()
//                        }
//                    }
//                }, TWO_SECOND)
//
//            } else {
//                startActivity(Intent(this, SplashActivity::class.java))
//                finish()
//            }
//        })
//
//        viewModel.errorMessageLiveData.observe(this, Observer {
//            YoYo.with(Techniques.Shake).duration(1000).playOn(constraintLayout5)
//            Toast.makeText(this, getString(R.string.incorrect_password), Toast.LENGTH_SHORT).show()
//        })
//    }
//
//
//    private fun checkValidation(): Boolean {
//        val userNameText = etUserNumber.text.toString().trim()
//        val password = etPassword.text.toString().trim()
//
//        when {
//            !checkInputTextIsEmpty(userNameText) -> {
//                etUserNumber.error = getString(R.string.create_password_username_validation)
//                return false
//            }
//            !checkInputTextIsEmpty(password) -> {
//                etPassword.error = getString(R.string.create_password_password_validation)
//                return false
//            }
//        }
//
//        when {
//            !checkInputTextLength(password) -> {
//                etPassword.error = getString(R.string.minimum_length_should_be_6)
//                return false
//            }
//
//        }
//
//        return true
//    }
//
//}
