//package com.mnasat.nashmi.courier.ui.activity.verification
//
//import android.annotation.SuppressLint
//import android.app.AlertDialog
//import android.content.Intent
//import android.os.Bundle
//import android.os.CountDownTimer
//import android.os.Handler
//import android.text.Editable
//import android.text.TextWatcher
//import android.util.Log
//import android.view.View
//import android.widget.EditText
//import android.widget.Toast
//import androidx.activity.viewModels
//import androidx.core.content.ContextCompat
//import androidx.lifecycle.Observer
//import base.shgardi.basestructure.App_base.auth.Auth
//import com.appizona.yehiahd.fastsave.FastSave
//import com.google.firebase.FirebaseException
//import com.google.firebase.FirebaseTooManyRequestsException
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
//import com.google.firebase.auth.PhoneAuthCredential
//import com.google.firebase.auth.PhoneAuthProvider
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.data.User
//import com.mnasat.nashmi.courier.model.changePhone.ChangePhoneRequest
//import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
//import com.mnasat.nashmi.courier.ui.activity.auth.create_password.CreatePasswordActivity
//import com.mnasat.nashmi.courier.ui.activity.auth.set_user_password.SetPasswordActivity
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
//import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
//import com.mnasat.nashmi.courier.ui.activity.login.LoginViewModel
//import com.mnasat.nashmi.courier.ui.dialogs.AuthCustomDialog
//import com.mnasat.nashmi.courier.utilis.*
//import dmax.dialog.SpotsDialog
//import kotlinx.android.synthetic.main.verification_layout.*
//import org.koin.android.ext.android.inject
//
//class VerificationActivity : BaseActivity(), View.OnClickListener {
//
//
//    val baseAuth by inject<Auth>()
//
//    private val TAG = "VerificationActivity"
//
//    private lateinit var auth: FirebaseAuth
//
//    var enableBack = false
//    var timeRemaining = 0L
//    private var storedVerificationId: String? = ""
//    private var countryCode: String? = ""
//    private var phoneNumber: String? = ""
//    private var isFCMTokenSent: Boolean? = false
//    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
//    var code: String? = null
//    var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null
//    lateinit var mCredential: PhoneAuthCredential
//
//    private val model by viewModels<LoginViewModel>()
//    private val authViewModel by viewModels<AuthViewModel>()
//
//    private var newPhoneNumberWithoutCountryCode: String? = ""
//    private var newCountryCode: Int? = 0
//
//
//    var user: User = User()
//    private var dialog: AlertDialog? = null
//
//    internal var cTimer: CountDownTimer? = null
//
//    lateinit var userDetails: User
//    var activityName: String? = ""
//
//    lateinit var rootView: View
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.verification_layout)
//        auth = FirebaseAuth.getInstance()
//
//        userDetails = PrefsUtils.getUserInfo(this)
//        userDetails.verified = false
//        PrefsUtils.setUserInfo(userDetails, this)
//
//
//        dialog = SpotsDialog.Builder().setCancelable(false).setContext(this).build()
//        activityName = intent?.getStringExtra("ActivityName")
//        newPhoneNumberWithoutCountryCode = intent?.getStringExtra(PHONE_NUMBER_WITHOUT_COUNTRY_CODE)
//        newCountryCode = intent?.getIntExtra(COUNTRY_CODE, 966)
//
//        if (userDetails.isChangingPhone) {
//            tvPhoneNumber.text = "+$newCountryCode$newPhoneNumberWithoutCountryCode"
//        } else {
//            tvPhoneNumber.text = userDetails.phoneNumber
//        }
//
//
//
//        initLoginCallBacks()
//        Log.d("TestingPhone ", userDetails.phoneNumber)
//        if (userDetails.isChangingPhone) {
//            loginWithFirebase(this@VerificationActivity, "+$newCountryCode$newPhoneNumberWithoutCountryCode", callbacks!!)
//            Log.d("TestingFirebase ", " which phone iSChaingPhone true  " + "+$newCountryCode$newPhoneNumberWithoutCountryCode")
//
//        } else {
//            Log.d("TestingFirebase ", " which phone iSChaingPhone false  " + userDetails.phoneNumber)
//            loginWithFirebase(this@VerificationActivity, userDetails.phoneNumber, callbacks!!)
//
//        }
//
//        rootView = findViewById(R.id.root)
//        etFirstNumberFromLeft.requestFocus()
//
//
//        val intent = intent
//        countryCode = userDetails.countryCode.toString()
//        phoneNumber = userDetails.numberWithoutCountryCode.toString()
//
//        user.deviceId = "" + FastSave.getInstance().getString(FIREBASE_TOKEN, "")
//        Log.d(TAG, "deviceId " + FastSave.getInstance().getString(FIREBASE_TOKEN, ""))
//        Log.d(TAG, "ACCESS TOKEN " + baseAuth.getAccessToken())
//
//
//
//        model.refreshTokenMutableLiveData.observe(this, Observer<String> {
//            if (it != null && it != "") {
//
//                baseAuth.saveAuthData(
//                        baseAuth.getAuthData()?.apply {
//                            refreshToken = it
//                        }
//                )
//            }
//
//        })
//
//        model.isFCMTokenSent.observe(this, Observer<Boolean> {
//            isFCMTokenSent = it
//        })
//
//
//
//        countDownTimer()
//
//        editTextWatcher(etFirstNumberFromLeft, etSecondNumberFromLeft)
//        editTextWatcher(etSecondNumberFromLeft, etThirdNumberFromLeft)
//        editTextWatcher(etThirdNumberFromLeft, etForthNumberFromLeft)
//        editTextWatcher(etForthNumberFromLeft, etFifthNumberFromLeft)
//        editTextWatcher(etFifthNumberFromLeft, etSixthNumberFromLeft)
//
//        btnVerify.setOnClickListener(this)
//        btnEdit.setOnClickListener(this)
//        tvResendVeri.setOnClickListener(this)
//    }
//
//
//    override fun onClick(v: View?) {
//        when (v?.id) {
//            R.id.btnVerify -> {
////                btnVerify.isEnabled = false
//
//                dialog?.show()
//
//                if (checkValidation()) {
//                    if (!isInternetConnected(this)) {
//                        dialog?.dismiss()
//                        showErrorToast(this, getString(R.string.no_internet_connection))
//                        return
//                    }
//                    hideKeyboardFromFragment(this@VerificationActivity, rootView)
//                    code = etFirstNumberFromLeft.text.toString() +
//                            etSecondNumberFromLeft.text.toString() +
//                            etThirdNumberFromLeft.text.toString() +
//                            etForthNumberFromLeft.text.toString() +
//                            etFifthNumberFromLeft.text.toString() +
//                            etSixthNumberFromLeft.text.toString()
//
//                    try {
////                        if (!this::mCredential.isInitialized)
//                        mCredential = PhoneAuthProvider.getCredential(storedVerificationId!!, code!!)
//                        signInWithPhoneAuthCredential(mCredential, this, auth)
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                        dialog?.dismiss()
//                        btnVerify.isEnabled = true
//                        doToast(this, getString(R.string.verification_code_is_not_correct))
//                    }
//
//                } else {
//                    dialog?.dismiss()
//                    btnVerify.isEnabled = true
//                    Toast.makeText(this, getString(R.string.verification_code_is_not_correct), Toast.LENGTH_SHORT).show()
//                }
//            }
//            R.id.btnEdit -> {
//                onBackPressed()
//            }
//            R.id.tvResendVeri -> {
//
//                if (!isInternetConnected(this)) {
//                    showErrorToast(this, getString(R.string.no_internet_connection))
//                    return
//                }
//                enableBack = false
//                countDownTimer()
//                dialog?.show()
//                if (userDetails.isChangingPhone)
//                    loginWithFirebase(this@VerificationActivity, "+$newCountryCode$newPhoneNumberWithoutCountryCode", callbacks!!)
//                else
//                    loginWithFirebase(this@VerificationActivity, userDetails.phoneNumber, callbacks!!)
//
//            }
//        }
//    }
//
//    override fun onBackPressed() {
//
//        if (enableBack) {
//            var className = Class.forName(activityName!!)
//            val intent = Intent(this@VerificationActivity, className)
//            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK);
//            startActivity(intent);
//            finish()
//            return
//        }
//        doToast(this, getString(R.string.wait_your_sms_code_in_its_way) + " " + getString(R.string.you_can_retry_after) + " $timeRemaining " + getString(R.string.seconds))
//        return
//    }
//
//    private fun initLoginCallBacks() {
//        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
//            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
////                btnVerify.isEnabled = true
////                mCredential = credential
//
//                dialog?.dismiss()
//
//                signInWithPhoneAuthCredential(credential, this@VerificationActivity, auth)
//
//
//                Log.d("TestingFirebase ", " onVerificationCompleted " + credential.smsCode.toString() + " +  " + credential.provider.toString())
//
//
////                Log.d("TestingFirebase ", " 2 onVerificationCompleted")
////
////                Toast.makeText(this@VerificationActivity2, "Verification Success", Toast.LENGTH_LONG)
////                        .show()
////
////
////                signInWithPhoneAuthCredential(credential, this@VerificationActivity, auth)
//
//            }
//
//            override fun onVerificationFailed(e: FirebaseException) {
////                btnVerify.isEnabled = true
//                dialog?.dismiss()
//                Log.w(TAG, "onVerificationFailed", e)
//                Log.d("TestingFirebase ", " 2 onVerificationFailed")
//                Log.d("TestingFirebase ", e.message!!)
//                e.printStackTrace()
//                doToast(this@VerificationActivity, e.message!!)
//
//                if (e is FirebaseAuthInvalidCredentialsException) {
//
//                    Toast.makeText(this@VerificationActivity, ""
//                            + e.errorCode + ": "
//                            + e.message
//                            , Toast.LENGTH_LONG).show()
//                    if (e.errorCode == "ERROR_INVALID_PHONE_NUMBER") {
//                        val className = Class.forName(activityName!!)
//                        val intent = Intent(this@VerificationActivity, className)
//                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK);
//                        startActivity(intent);
//                        finish()
//                        return
//                    }
//                } else if (e is FirebaseTooManyRequestsException) {
//
//                }
//            }
//
//            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
////                btnVerify.isEnabled = true
//                Log.d("TestingFirebase ", " onCodeSent " + verificationId.toString() + " + token " + token.toString())
//
//                dialog?.dismiss()
//                // Save verification ID and resending token so we can use them later
//                storedVerificationId = verificationId
//                resendToken = token
//            }
//        }
//    }
//
//    @SuppressLint("LongLogTag")
//    private fun signInWithPhoneAuthCredential(
//            credential: PhoneAuthCredential,
//            fragmentActivity: androidx.fragment.app.FragmentActivity,
//            auth: FirebaseAuth
//    ) {
//
//        auth.signInWithCredential(credential).addOnCompleteListener(fragmentActivity) { task ->
//
//
//            dialog?.dismiss()
//
//            Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential Triggered")
//
//            if (task.exception is FirebaseAuthInvalidCredentialsException) {
//                Toast.makeText(
//                        fragmentActivity,
//                        getString(R.string.verification_code_entered_is_invalid),
//                        Toast.LENGTH_LONG
//                ).show()
//                Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential failed1")
//
//                return@addOnCompleteListener
//
//            }
//
//            if (!task.isSuccessful) {
//                Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential failed2")
//                Toast.makeText(fragmentActivity, "Failed", Toast.LENGTH_LONG).show()
//                return@addOnCompleteListener
//            }
//            Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential success")
//
//            userDetails.verified = true
//            PrefsUtils.setUserInfo(userDetails, this)
//            Log.d("TestingVerified ", "verified " + PrefsUtils.getUserInfo(this).verified.toString())
//
//
//
//            if (userDetails.isChangingPhone) {
//                userDetails.isChangingPhone = false
//                PrefsUtils.setUserInfo(userDetails, this@VerificationActivity)
//
//                hideKeyboard(this)
//                val request = ChangePhoneRequest(newPhoneNumber = "+$newCountryCode$newPhoneNumberWithoutCountryCode", userType = 2, fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, ""))
//                authViewModel.newChangePhoneNumber(request)
//                authViewModel.newChangePhoneNumberLiveData.observe(this, Observer {
//                    userDetails.accessToken = it.response.access_token
//                    userDetails.refreshToken = it.response.refreshToken
//                    userDetails.isComplete = it.response.isComplete
//                    userDetails.isActivated = it.response.isActivated
//                    userDetails.isSuspended = it.response.isSuspended
//                    userDetails.hasPassword = it.response.hasPassword
//                    userDetails.phoneNumber = "+$newCountryCode$newPhoneNumberWithoutCountryCode"
//                    userDetails.numberWithoutCountryCode = newPhoneNumberWithoutCountryCode!!
//                    userDetails.countryCode = newCountryCode!!
//                    PrefsUtils.setUserInfo(userDetails, this)
//
//                    FastSave.getInstance().saveString(DRIVER_PHONE_NUMBER, "+$newCountryCode$newPhoneNumberWithoutCountryCode")
//
//
//                    NashmiApplication.accessToken = it.response.access_token
//                    NashmiApplication.refreshToken = it.response.refreshToken
//                    FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.access_token)
//                    FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
//                    //Save Access token
//                    baseAuth.saveAuthData(baseAuth.getAuthData()?.also {auth ->
//                        auth.accessToken  = it.response.access_token
//                        auth.refreshToken  = it.response.refreshToken
//                    })
//
//
//                    hideKeyboard(this)
//
//                    try {
//                        AuthCustomDialog().showDialog(
//                                this,
//                                CHANGE_PHONE_NUMBER
//                        )
//                        Handler().postDelayed({
//                            finish()
//                        }, TWO_SECOND)
//                    } catch (exception: Exception) {
//                        finish()
//                    }
//                })
//                return@addOnCompleteListener
//            }
//            login()
//
//
//
//        }
//
//    }
//
//
//    private fun login() {
//        val user = User()
//        user.phoneNumber = "+$countryCode$phoneNumber"
//        getFirebaseToken { token ->
//            showDialogLoading()
//            model.addUser(user, token)
//            model.observableLoginResponse.observe(this, androidx.lifecycle.Observer {
//                hideDialogLoading()
//                userDetails.accessToken = it!!.response.access_token
//                userDetails.refreshToken = it.response.refreshToken
//                userDetails.isComplete = it.response.isComplete
//                userDetails.isActivated = it.response.isActivated
//                userDetails.isSuspended = it.response.isSuspended
//                userDetails.hasPassword = it.response.hasPassword
//
//                PrefsUtils.setUserInfo(userDetails, this)
//
//                NashmiApplication.accessToken = it.response.access_token
//                NashmiApplication.refreshToken = it.response.refreshToken
//                FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.access_token)
//                FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
//                //Save Access token
//                baseAuth.saveAuthData(baseAuth.getAuthData()?.also { auth ->
//                    auth.accessToken = it.response.access_token
//                    auth.refreshToken = it.response.refreshToken
//                })
//                if (userDetails.isForgetPassword) {
//                    startActivity(Intent(this, CreatePasswordActivity::class.java))
//                    finish()
//                    return@Observer
//                }
//
//                if (!userDetails.isComplete) {
//                    startActivity(Intent(this, CompleteProfileActivity::class.java))
//                    finish()
//                    return@Observer
//                }
//
//                if (!PrefsUtils.getUserInfo(this).hasPassword || PrefsUtils.getUserInfo(this).isForgetPassword) {
//                    startActivity(Intent(this, CreatePasswordActivity::class.java))
//                    finish()
//                    return@Observer
//                }
//
//
//                if (PrefsUtils.getUserInfo(this).hasPassword && !PrefsUtils.getUserInfo(this).isForgetPassword) {
//                    startActivity(Intent(this, SetPasswordActivity::class.java))
//                    finish()
//                }
//            })
//
//        }
//    }
//
//
//    private fun countDownTimer() {
//
//        cTimer = object : CountDownTimer(60000, 1000) {
//
//            override fun onTick(millisUntilFinished: Long) {
////                tvResendVeri.isEnabled = false
//                tvResendVeri.setTextColor(resources.getColor(R.color.paynegrey))
//                tvTimer.setTextColor(resources.getColor(R.color.selectiveyellow))
//                timeRemaining = millisUntilFinished / 1000
//                tvTimer.text = "Wait 00:" + millisUntilFinished / 1000
//            }
//
//            override fun onFinish() {
////                tvResendVeri.isEnabled = true
//                enableBack = true
//                doToast(this@VerificationActivity, getString(R.string.you_can_retry_now))
//                tvResendVeri.setTextColor(resources.getColor(R.color.selectiveyellow))
//                tvTimer.setTextColor(resources.getColor(R.color.paynegrey))
//            }
//
//        }.start()
//
//    }
//
//    //cancel timer
//    internal fun cancelTimer() {
//        if (cTimer != null)
//            cTimer!!.cancel()
//    }
//
//    internal fun checkValidation(): Boolean {
//        Log.d("TestingValidation ", "Triggered")
//        if (etFirstNumberFromLeft.text.isNotEmpty() &&
//                etSecondNumberFromLeft.text.isNotEmpty() &&
//                etThirdNumberFromLeft.text.isNotEmpty() &&
//                etForthNumberFromLeft.text.isNotEmpty() &&
//                etFifthNumberFromLeft.text.isNotEmpty() &&
//                etSixthNumberFromLeft.text.isNotEmpty()
//        ) {
//            return true
//        }
//        return false
//    }
//
//    internal fun enableAndDisableButton() {
//        Log.d("TestingValidation ", "Triggered")
//        if (etFirstNumberFromLeft.text.isNotEmpty() &&
//                etSecondNumberFromLeft.text.isNotEmpty() &&
//                etThirdNumberFromLeft.text.isNotEmpty() &&
//                etForthNumberFromLeft.text.isNotEmpty() &&
//                etFifthNumberFromLeft.text.isNotEmpty() &&
//                etSixthNumberFromLeft.text.isNotEmpty()
//        ) {
//
//            btnVerify.isEnabled = true
//            btnVerify.background = ContextCompat.getDrawable(this, R.drawable.active_btn_rounded_bg)
//        } else {
//            Log.d("TestingValidation ", "Failure")
//
//            btnVerify.isEnabled = false
//            btnVerify.background = ContextCompat.getDrawable(this, R.drawable.unactive_btn_rounded_bg)
//
//        }
//    }
//
//    private fun editTextWatcher(firstEditText: EditText, secondEditText: EditText) {
//        firstEditText.addTextChangedListener(object : TextWatcher {
//            override fun afterTextChanged(s: Editable?) {
//
//            }
//
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//                if (firstEditText.text.isNotEmpty()) {
//                    secondEditText.requestFocus()
//                }
//            }
//
//        })
//        secondEditText.addTextChangedListener(object : TextWatcher {
//            override fun afterTextChanged(s: Editable?) {
//
//            }
//
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//                enableAndDisableButton()
//
//            }
//
//        })
//
//    }
//
//    private fun editTextWatcherPerfomClick(firstEditText: EditText) {
//        firstEditText.addTextChangedListener(object : TextWatcher {
//            override fun afterTextChanged(s: Editable?) {
//            }
//
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//                if (firstEditText.text.isNotEmpty()) {
//                    btnVerify.performClick()
//                }
//            }
//
//        })
//    }
//
//
//    override fun onDestroy() {
//        super.onDestroy()
//        cancelTimer()
//        userDetails.isChangingPhone = false
//        PrefsUtils.setUserInfo(userDetails, this@VerificationActivity)
//    }
//
//
//}
