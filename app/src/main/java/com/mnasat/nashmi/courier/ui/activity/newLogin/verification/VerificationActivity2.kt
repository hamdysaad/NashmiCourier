package com.mnasat.nashmi.courier.ui.activity.newLogin.verification

/*import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.identity.Registration*/
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.login.LoginViewModel
import com.mnasat.nashmi.courier.ui.activity.newLogin.completeProfile.CompleteProfileActivity2
import com.mnasat.nashmi.courier.ui.activity.newLogin.createPassword.CreatePasswordActivity2
import com.mnasat.nashmi.courier.ui.activity.newLogin.setUserPassword.SetPasswordActivity2
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.verification_layout.*

class VerificationActivity2 : BaseActivity(), View.OnClickListener {

    private val TAG = "VerificationActivity"

    private lateinit var auth: FirebaseAuth

    var enableBack = false
    var timeRemaining = 0L
    private var storedVerificationId: String? = ""
    private var countryCode: String? = ""
    private var phoneNumber: String? = ""
    private var isFCMTokenSent: Boolean? = false
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    var code: String? = null
    var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null

    private val model by viewModels<LoginViewModel>()


    var user: User = User()
    private var dialog: AlertDialog? = null

    internal var cTimer: CountDownTimer? = null

    lateinit var userDetails: User
    var activityName: String? = ""

    lateinit var rootView: View
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.verification_layout)
        auth = FirebaseAuth.getInstance()

        userDetails = PrefsUtils.getUserInfo(this)
        userDetails.verified = false

        dialog = SpotsDialog.Builder().setCancelable(false).setContext(this).build()
        activityName = intent?.getStringExtra("ActivityName")

        initLoginCallBacks()
        Log.d("TestingPhone ", userDetails.phoneNumber)
        loginWithFirebase(this@VerificationActivity2, "+" + userDetails.phoneNumber, callbacks!!)

        rootView = findViewById(R.id.root)
        etFirstNumberFromLeft.requestFocus()


        val intent = intent
        countryCode = userDetails.countryCode.toString()
        phoneNumber = userDetails.numberWithoutCountryCode.toString()

        user.deviceId = "" + FastSave.getInstance().getString(FIREBASE_TOKEN, "")
        Log.d(TAG, "deviceId " + FastSave.getInstance().getString(FIREBASE_TOKEN, ""))
        Log.d(TAG, "ACCESS TOKEN " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))

        if (phoneNumber != null && countryCode != null) {

            when {
                countryCode!!.startsWith("+") -> tvPhoneNumber.text = countryCode + "" + phoneNumber
                else -> tvPhoneNumber.text = "+$countryCode$phoneNumber"
            }

            setUserPhoneNumber()
        } else {

            countryCode = userDetails.countryCode.toString()
            phoneNumber = userDetails.numberWithoutCountryCode.toString()
            storedVerificationId = FastSave.getInstance().getString(USER_VERIFICATION_ID, "")

            tvPhoneNumber.text = "+$countryCode$phoneNumber"
            setUserPhoneNumber()
        }

        model!!.refreshTokenMutableLiveData.observe(this, Observer<String> {
            if (it != null && it != "") {
                FastSave.getInstance().saveString(REFRESH_TOKEN, it)
                Log.d(TAG, "refresh token: " + FastSave.getInstance().getString(REFRESH_TOKEN, ""))
            }

        })

        model!!.isFCMTokenSent.observe(this, Observer<Boolean> {
            isFCMTokenSent = it
        })



        countDownTimer()

        editTextWatcher(etFirstNumberFromLeft, etSecondNumberFromLeft)
        editTextWatcher(etSecondNumberFromLeft, etThirdNumberFromLeft)
        editTextWatcher(etThirdNumberFromLeft, etForthNumberFromLeft)
        editTextWatcher(etForthNumberFromLeft, etFifthNumberFromLeft)
        editTextWatcher(etFifthNumberFromLeft, etSixthNumberFromLeft)

//        editTextWatcherPerfomClick(etSixthNumberFromLeft)

        btnVerify.setOnClickListener(this)
        btnEdit.setOnClickListener(this)
        tvResendVeri.setOnClickListener(this)
    }


    private fun setUserPhoneNumber() {
        when {
            phoneNumber!!.length > 9 && phoneNumber!!.startsWith("0") ->
                user.phoneNumber = "+" + countryCode + "" + phoneNumber!!.substring(1)

            else -> user.phoneNumber = "+" + countryCode + "" + phoneNumber!!
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnVerify -> {
                btnVerify.isEnabled = false
                if (checkValidation()) {
                    if (!isInternetConnected(this)) {
                        showErrorToast(this, getString(R.string.no_internet_connection))
                        return
                    }
                    hideKeyboardFromFragment(this@VerificationActivity2, rootView)
                    code = etFirstNumberFromLeft.text.toString() +
                            etSecondNumberFromLeft.text.toString() +
                            etThirdNumberFromLeft.text.toString() +
                            etForthNumberFromLeft.text.toString() +
                            etFifthNumberFromLeft.text.toString() +
                            etSixthNumberFromLeft.text.toString()
                    if (storedVerificationId!!.isNotEmpty() && code!!.isNotEmpty()) {
                        val credential = PhoneAuthProvider.getCredential(storedVerificationId!!, code!!)
                        signInWithPhoneAuthCredential(credential, this, auth)

                    }

                } else {
//                    btnVerify.isEnabled = true
                    Toast.makeText(this, getString(R.string.verification_code_is_not_correct), Toast.LENGTH_SHORT).show()
                }
            }
            R.id.btnEdit -> {
                onBackPressed()
            }
            R.id.tvResendVeri -> {

                if (!isInternetConnected(this)) {
                    showErrorToast(this, getString(R.string.no_internet_connection))
                    return
                }
                enableBack = false
                countDownTimer()
                dialog?.show()
                loginWithFirebase(this, "+" + userDetails.phoneNumber, callbacks!!)

            }
        }
    }

    override fun onBackPressed() {

        if (enableBack) {
            var className = Class.forName(activityName!!)
            val intent = Intent(this@VerificationActivity2, className)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish()
            return
        }
        doToast(this, getString(R.string.wait_your_sms_code_in_its_way) + " " + getString(R.string.you_can_retry_after) + " $timeRemaining " + getString(R.string.seconds))
        return
    }

    private fun initLoginCallBacks() {
        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
//                btnVerify.isEnabled = true
                dialog?.dismiss()
//
//                Log.d("TestingFirebase ", " 2 onVerificationCompleted")
//
//                Toast.makeText(this@VerificationActivity2, "Verification Success", Toast.LENGTH_LONG)
//                        .show()
//
//
//                signInWithPhoneAuthCredential(credential, this@VerificationActivity2, auth)

            }

            override fun onVerificationFailed(e: FirebaseException) {
//                btnVerify.isEnabled = true
                dialog?.dismiss()
                Log.w(TAG, "onVerificationFailed", e)
                Log.d("TestingFirebase ", " 2 onVerificationFailed")
                e.printStackTrace()
                if (e is FirebaseAuthInvalidCredentialsException) {
                    Toast.makeText(this@VerificationActivity2, ""
                            + e.errorCode + ": "
                            + e.message
                            , Toast.LENGTH_LONG).show()
                } else if (e is FirebaseTooManyRequestsException) {

                }
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
//                btnVerify.isEnabled = true
                dialog?.dismiss()
                // Save verification ID and resending token so we can use them later
                storedVerificationId = verificationId
                resendToken = token
            }
        }
    }

    @SuppressLint("LongLogTag")
    private fun signInWithPhoneAuthCredential(
            credential: PhoneAuthCredential,
            fragmentActivity: androidx.fragment.app.FragmentActivity,
            auth: FirebaseAuth
    ) {
        auth.signInWithCredential(credential)
                .addOnCompleteListener(fragmentActivity) { task ->

                    Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential Triggered")

                    if (task.exception is FirebaseAuthInvalidCredentialsException) {
                        Toast.makeText(
                                fragmentActivity,
                                getString(R.string.verification_code_entered_is_invalid),
                                Toast.LENGTH_LONG
                        ).show()
                        Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential failed1")

                        return@addOnCompleteListener

                    }

                    if (!task.isSuccessful) {
                        Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential failed2")
                        Toast.makeText(fragmentActivity, "Failed", Toast.LENGTH_LONG).show()
                        return@addOnCompleteListener
                    }
                    Log.d("TestingFirebase ", " 3 SignInWihPhoneAuthCredential success")

                    userDetails.verified = true
                    PrefsUtils.setUserInfo(userDetails, this)

                    login()
                    if (userDetails.isForgetPassword) {
                        startActivity(Intent(this, CreatePasswordActivity2::class.java))
                        finish()
                        return@addOnCompleteListener
                    }

                    if (!userDetails.isComplete) {
                        startActivity(Intent(this, CompleteProfileActivity2::class.java))
                        finish()
                        return@addOnCompleteListener
                    }

                    if (!PrefsUtils.getUserInfo(this).hasPassword || PrefsUtils.getUserInfo(this).isForgetPassword) {
                        startActivity(Intent(this, CreatePasswordActivity2::class.java))
                        finish()
                        return@addOnCompleteListener
                    }


                    if (PrefsUtils.getUserInfo(this).isChangingPhone) {
                        PrefsUtils.getUserInfo(this).apply {
                            isChangingPhone = false
                            PrefsUtils.setUserInfo(this, this@VerificationActivity2)
                        }
                        hideKeyboard(this)

                        //todo show change phone number dialog
//                        AuthCustomDialog().showDialog(
//                                this,
//                                AuthCustomDialogType.CHANGE_PHONE_NUMBER
//                        )
//                        Handler().postDelayed({
//                            finish()
//                        }, TWO_SECOND)
//                        return@addOnCompleteListener
                    }

                    if (PrefsUtils.getUserInfo(this).hasPassword && !PrefsUtils.getUserInfo(this).isForgetPassword) {
                        startActivity(Intent(this, SetPasswordActivity2::class.java))
                        finish()
                    }

                }

    }


    private fun login() {
        val user = User()
        user.phoneNumber = "+$countryCode$phoneNumber"
        model!!.addUser(user)
        model!!.observableLoginResponse.observe(this, androidx.lifecycle.Observer {
            user.accessToken = it!!.response.access_token
            user.refreshToken = it.response.refreshToken
            user.isComplete = it.response.isComplete
            user.isActivated = it.response.isActivated
            user.isSuspended = it.response.isSuspended

            PrefsUtils.setUserInfo(user, this)

            NashmiApplication.accessToken = it!!.response.access_token
            NashmiApplication.refreshToken = it.response.refreshToken
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it!!.response.access_token)
            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
        })
    }


    private fun countDownTimer() {

        cTimer = object : CountDownTimer(60000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
//                tvResendVeri.isEnabled = false
                tvResendVeri.setTextColor(resources.getColor(R.color.paynegrey))
                tvTimer.setTextColor(resources.getColor(R.color.selectiveyellow))
                timeRemaining = millisUntilFinished / 1000
                tvTimer.text = "Wait 00:" + millisUntilFinished / 1000
            }

            override fun onFinish() {
//                tvResendVeri.isEnabled = true
                enableBack = true
                doToast(this@VerificationActivity2, getString(R.string.you_can_retry_now))
                tvResendVeri.setTextColor(resources.getColor(R.color.selectiveyellow))
                tvTimer.setTextColor(resources.getColor(R.color.paynegrey))
            }

        }.start()

    }

    //cancel timer
    internal fun cancelTimer() {
        if (cTimer != null)
            cTimer!!.cancel()
    }
    internal fun checkValidation(): Boolean {
        Log.d("TestingValidation ", "Triggered")
        if (etFirstNumberFromLeft.text.isNotEmpty() &&
                etSecondNumberFromLeft.text.isNotEmpty() &&
                etThirdNumberFromLeft.text.isNotEmpty() &&
                etForthNumberFromLeft.text.isNotEmpty() &&
                etFifthNumberFromLeft.text.isNotEmpty() &&
                etSixthNumberFromLeft.text.isNotEmpty()
        ) {
            return true
        }
        return false
    }

    internal fun enableAndDisableButton() {
        Log.d("TestingValidation ", "Triggered")
        if (etFirstNumberFromLeft.text.isNotEmpty() &&
                etSecondNumberFromLeft.text.isNotEmpty() &&
                etThirdNumberFromLeft.text.isNotEmpty() &&
                etForthNumberFromLeft.text.isNotEmpty() &&
                etFifthNumberFromLeft.text.isNotEmpty() &&
                etSixthNumberFromLeft.text.isNotEmpty()
        ) {

            btnVerify.isEnabled = true
            btnVerify.background = ContextCompat.getDrawable(this, R.drawable.active_btn_rounded_bg)
        } else {
            Log.d("TestingValidation ", "Failure")

            btnVerify.isEnabled = false
            btnVerify.background = ContextCompat.getDrawable(this, R.drawable.unactive_btn_rounded_bg)

        }
    }

    private fun editTextWatcher(firstEditText: EditText, secondEditText: EditText) {
        firstEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (firstEditText.text.isNotEmpty()) {
                    secondEditText.requestFocus()
                }
            }

        })
        secondEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
               enableAndDisableButton()

            }

        })

    }

    private fun editTextWatcherPerfomClick(firstEditText: EditText) {
        firstEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (firstEditText.text.isNotEmpty()) {
                    btnVerify.performClick()
                }
            }

        })
    }


    override fun onDestroy() {
        super.onDestroy()
        cancelTimer()
    }


}
