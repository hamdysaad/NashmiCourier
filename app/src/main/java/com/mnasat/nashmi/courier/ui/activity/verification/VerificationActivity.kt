package com.mnasat.nashmi.courier.ui.activity.verification

import android.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import androidx.core.content.ContextCompat
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.auth.create_password.CreatePasswordActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.login.LoginViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
/*import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.identity.Registration*/
import kotlinx.android.synthetic.main.verification_layout.*

class VerificationActivity : BaseActivity(), View.OnClickListener {

    private val TAG = "VerificationActivity"

    private lateinit var auth: FirebaseAuth

    private var storedVerificationId: String? = ""
    private var countryCode: String? = ""
    private var phoneNumber: String? = ""
    private var message: String? = ""
    private var isFCMTokenSent: Boolean? = false
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var model: LoginViewModel? = null
    var code: String? = null
    var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null

    var user: User = User()
    private var dialog: AlertDialog? = null

    internal var cTimer: CountDownTimer? = null
    var verificationViewModel :VerificationViewModel? = null


    lateinit var rootView: View
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.verification_layout)
        auth = FirebaseAuth.getInstance()

        dialog = SpotsDialog.Builder().setCancelable(false).setContext(this).build()
        rootView = findViewById(R.id.root)
        etFirstNumberFromLeft.requestFocus()
        val intent = intent
        countryCode = intent.getStringExtra(COUNTRY_CODE)
        phoneNumber = intent.getStringExtra(PHONE_NUMBER)
        storedVerificationId = intent.getStringExtra(FIREBASE_VERIFICATION_ID)


        verificationViewModel = ViewModelProviders.of(this).get(VerificationViewModel::class.java)

        user.deviceId = "" + FastSave.getInstance().getString(FIREBASE_TOKEN, "")

        if (phoneNumber !=null && countryCode !=null) {
            tvPhoneNumber.text ="+" + countryCode + "" + phoneNumber

            setUserPhoneNumber()
        }else{

            countryCode = FastSave.getInstance().getString(USER_COUNTRY_CODE,"")
            phoneNumber = FastSave.getInstance().getString(USER_PHONE_NUMBER,"")
            storedVerificationId = FastSave.getInstance().getString(USER_VERIFICATION_ID,"")

            tvPhoneNumber.text ="+"+ countryCode + "" + phoneNumber
            setUserPhoneNumber()
        }

        model = ViewModelProviders.of(this).get(LoginViewModel::class.java)
        model!!.addUser(user)

        model!!.isLogin.observe(this, Observer<String> {
            message = it
        })

        model!!.status.observe(this, Observer<String> {
            btnVerify.isEnabled = true
            if (it == "Failure") {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        })

        //observe token
        model!!.tokenMutableLiveData.observe(this, Observer<String> {
            saveTokenInsharedPreference(it!!, context = baseContext)
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it)
            Log.d("Verification Activity", "access token: " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))

        })

        model!!.refreshTokenMutableLiveData.observe(this, Observer<String> {
            FastSave.getInstance().saveString(REFRESH_TOKEN, it)
            Log.d("Verification Activity", "refresh token: " + FastSave.getInstance().getString(REFRESH_TOKEN, ""))

        })

        model!!.isFCMTokenSent.observe(this, Observer<Boolean> {
            isFCMTokenSent = it
        })


        initLoginCallBacks()

        countDownTimer()

        editTextWatcher(etFirstNumberFromLeft, etSecondNumberFromLeft)
        editTextWatcher(etSecondNumberFromLeft, etThirdNumberFromLeft)
        editTextWatcher(etThirdNumberFromLeft, etForthNumberFromLeft)
        editTextWatcher(etForthNumberFromLeft, etFifthNumberFromLeft)
        editTextWatcher(etFifthNumberFromLeft, etSixthNumberFromLeft)

        editTextWatcherPerfomClick(etSixthNumberFromLeft)

        btnVerify.setOnClickListener(this)
        btnEdit.setOnClickListener(this)
        tvResendVeri.setOnClickListener(this)
        observeProfileInfo()
    }


    private fun setUserPhoneNumber(){
        when {
            phoneNumber!!.length > 9 && phoneNumber!!.startsWith("0") ->
                user.phoneNumber ="+"+ countryCode + "" + phoneNumber!!.substring(1)

            else -> user.phoneNumber ="+"+ countryCode + "" + phoneNumber!!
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
                    hideKeyboardFromFragment(this@VerificationActivity, rootView)
                    code = etFirstNumberFromLeft.text.toString() +
                            etSecondNumberFromLeft.text.toString() +
                            etThirdNumberFromLeft.text.toString() +
                            etForthNumberFromLeft.text.toString() +
                            etFifthNumberFromLeft.text.toString() +
                            etSixthNumberFromLeft.text.toString()

                    if (storedVerificationId !=null && code !=null) {
                        val credential = PhoneAuthProvider.getCredential(storedVerificationId!!, code!!)
                        signInWithPhoneAuthCredential(credential, this, auth)
                    }else{
                        restartApp(application)
                    }
                } else {
                    btnVerify.isEnabled = true
                    Toast.makeText(this, getString(R.string.verification_code_is_not_correct), Toast.LENGTH_SHORT).show()
                }
            }
            R.id.btnEdit -> {
                finish()
            }
            R.id.tvResendVeri -> {

                if (!isInternetConnected(this)) {
                    showErrorToast(this,getString(R.string.no_internet_connection))
                    return
                }

                countDownTimer()
                dialog?.show()
                loginWithFirebase(this, "+" + countryCode + "" + phoneNumber, callbacks!!)

            }
        }
    }


    private fun initLoginCallBacks() {
        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                btnVerify.isEnabled = true
                dialog?.dismiss()
                Log.d("Sh", "onVerificationCompleted:" + credential)

                signInWithPhoneAuthCredential(credential,this@VerificationActivity,auth)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                btnVerify.isEnabled = true
                dialog?.dismiss()
                Log.w(TAG, "onVerificationFailed", e)
                e.printStackTrace()
                if (e is FirebaseAuthInvalidCredentialsException) {
                    e.printStackTrace()

                    Toast.makeText(this@VerificationActivity,""
                            + e.errorCode+": "
                            + e.message
                            ,Toast.LENGTH_LONG).show()
                } else if (e is FirebaseTooManyRequestsException) {

                }
            }

            override fun onCodeSent(

                    verificationId: String?,
                    token: PhoneAuthProvider.ForceResendingToken
            ) {
                btnVerify.isEnabled = true
                dialog?.dismiss()
                // Save verification ID and resending token so we can use them later
                storedVerificationId = verificationId
                resendToken = token
            }
        }
    }


    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, fragmentActivity: androidx.fragment.app.FragmentActivity, auth: FirebaseAuth) {
        auth.signInWithCredential(credential)
                .addOnCompleteListener(fragmentActivity) { task ->
                    btnVerify.isEnabled = true
                    if (task.isSuccessful) {
                       observeLoginResponse()
                    } else {

                        if (task.exception is FirebaseAuthInvalidCredentialsException) {

                            if ((task.exception as FirebaseAuthInvalidCredentialsException)
                                            .message
                                            .toString()
                                            .toLowerCase()
                                            .trim()
                                            .contains("the sms code has expired")){

                                Toast.makeText(this@VerificationActivity,getString(R.string.code_expired)
                                        ,Toast.LENGTH_LONG).show()
                            }else {
                                // The verification code entered was invalid
                                Toast.makeText(this@VerificationActivity, ""
                                        + (task.exception as FirebaseAuthInvalidCredentialsException).errorCode + ": "
                                        + (task.exception as FirebaseAuthInvalidCredentialsException).message
                                        , Toast.LENGTH_LONG).show()
                            }
                            return@addOnCompleteListener
                        }

                        observeLoginResponse()
                    }
                }
    }


    private fun observeLoginResponse(){
        FastSave.getInstance().saveString(IS_MOBILE_VERIFIED,"true")
        // Sign in success, update UI with the signed-in user's information
        Log.d(TAG, "signInWithCredential:success")
        model!!.observableLoginResponse.observe(this, Observer {
            user.token = it!!.response.access_token

            if (it.response.isComplete) {
                FastSave.getInstance().saveBoolean(IS_PROFILE_COMPLETED, true)
            }
            if (it.response.isComplete && !it.response.hasPassword){

                when {
                    phoneNumber!!.length > 9 && phoneNumber!!.startsWith("0") ->{
                        startActivity(this,CreatePasswordActivity::class.java, "+"+ countryCode + "" + phoneNumber!!.substring(1))
                    }

                    else -> {
                        startActivity(this,CreatePasswordActivity::class.java, "+"+ countryCode + "" + phoneNumber!!)
                    }
                }

//                startActivity(Intent(this,CreatePasswordActivity::class.java))
                return@Observer
            }
            if (it.response.isComplete && it.response.isActivated && !it.response.isSuspended) {
                verificationViewModel?.getUser(FastSave.getInstance().getString(USER_ACCESS_TOKEN,""))


            } else if (it.response.isComplete && !it.response.isActivated) {
                startCertainActivity(PendingActivity::class.java)
            } else if (it.response.isComplete && it.response.isSuspended) {
                startCertainActivity(PendingActivity::class.java)
            } else {
//                startCertainActivity(CompleteProfileActivity::class.java)

                when {
                    phoneNumber!!.length > 9 && phoneNumber!!.startsWith("0") ->{
                        startActivity(this,CompleteProfileActivity::class.java, "+"+ countryCode + "" + phoneNumber!!.substring(1))
                    }

                    else -> {
                        startActivity(this,CompleteProfileActivity::class.java, "+"+ countryCode + "" + phoneNumber!!)
                    }
                }

            }
        })

    }


    private fun observeProfileInfo(){
        verificationViewModel?.profileInfo?.observe(this, Observer {
            user.name = it!!.fullName
            user.gender = it.gender
            user.profilePicturePath = it.profilePictureUrl
            PrefsUtils.setUserInfo(user, applicationContext)
            FastSave.getInstance().saveString(USER_NAME, it.fullName)
            FastSave.getInstance().saveString(USER_EMAIL, it.email)
            FastSave.getInstance().saveString(USER_COUNTRY_CODE, countryCode)
            FastSave.getInstance().saveString(USER_PHONE_NUMBER, phoneNumber)
            FastSave.getInstance().saveString(NATIONAL_ID_IMAGE, it.nationalIdImageUrl)
            startCertainActivity(MainActivity::class.java)
        })
    }
    fun startCertainActivity(cls: Class<*>) {
        val intent = Intent(this, cls)
        intent.putExtra(IS_FCM_TOKEN_SENT, isFCMTokenSent)
        intent.putExtra(IS_SUSPENDED, "1")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        finish()
        startActivity(intent)
    }

    private fun countDownTimer() {

        cTimer = object : CountDownTimer(60000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                tvResendVeri.isEnabled = false
                tvResendVeri.setTextColor(resources.getColor(R.color.paynegrey))
                tvTimer.setTextColor(resources.getColor(R.color.selectiveyellow))
                tvTimer.text = "Wait 00:" + millisUntilFinished / 1000
            }

            override fun onFinish() {
                tvResendVeri.isEnabled = true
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
        if (etFirstNumberFromLeft.text.isNotEmpty() &&
                etSecondNumberFromLeft.text.isNotEmpty() &&
                etThirdNumberFromLeft.text.isNotEmpty() &&
                etForthNumberFromLeft.text.isNotEmpty() &&
                etFifthNumberFromLeft.text.isNotEmpty() &&
                etSixthNumberFromLeft.text.isNotEmpty()
        ) {
            btnVerify.isEnabled = true
            btnVerify.background = ContextCompat.getDrawable(this,R.drawable.active_btn_rounded_bg)
            return true
        } else {
            btnVerify.isEnabled = false
            btnVerify.background = ContextCompat.getDrawable(this,R.drawable.unactive_btn_rounded_bg)

        }
        return false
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
                    checkValidation()
                }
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
