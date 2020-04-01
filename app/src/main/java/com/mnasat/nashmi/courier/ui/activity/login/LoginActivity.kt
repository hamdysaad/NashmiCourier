package com.mnasat.nashmi.courier.ui.activity.login

import android.annotation.SuppressLint
import android.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.set_user_password.SetPasswordActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.enablelocation.EnableLocationActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationViewModel
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.sign_in_layout.*
import org.json.JSONObject
import java.util.*


class LoginActivity : BaseActivity() {

    private val TAG = "LoginActivity"
    private var storedVerificationId: String? = ""
    private var countryCode: String? = ""
    private var phoneNumber: String? = ""
    private var lang: String? = ""
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var isFCMTokenSent: Boolean? = false
    private var dialog: AlertDialog? = null
    var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null
    var user: User = User()
    private var model: LoginViewModel? = null

    private lateinit var remoteConfig: FirebaseRemoteConfig
    private var driverTerms: String? = null
    private var driverPrivacy: String? = null
    private lateinit var authViewModel: AuthViewModel

    @SuppressLint("LogNotTimber")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sign_in_layout)
        remoteConfig = initFireBaseRemoteConfig()
        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog).setContext(this).build()
        //init ViewModel

        authViewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)


        btn_langauge.setOnClickListener {
            changeLanguage()
        }

        initFireBaseCallBack()
        model = ViewModelProviders.of(this@LoginActivity).get(LoginViewModel::class.java)

        model!!.isFCMTokenSent.observe(this, Observer<Boolean> {
            isFCMTokenSent = it
        })


        btnNext.setOnClickListener {
            //check InternetConnection
            if (!isInternetConnected(this)) {
                showErrorToast(this, getString(R.string.no_internet_connection))
            } else {
                btnNext.isEnabled = false
                if (etPhoneNumber.text.toString().length in 9..11) {
                    dialog?.show()
                    countryCode = tvCountryCode.selectedCountryCode.toString()
                    phoneNumber = etPhoneNumber.text.toString()

                    if (phoneNumber!!.first() == '0')
                        phoneNumber = phoneNumber!!.substring(1)


//                    registerIntercomUser(phoneNumber!!)
                    FastSave.getInstance().saveString(USER_COUNTRY_CODE, "+" + tvCountryCode.selectedCountryCode.toString())
                    FastSave.getInstance().saveString(USER_PHONE_NUMBER, phoneNumber)


                    // Hereeeeeeeeeeeeeeee
//                    login()
                    checkPhoneNumberWithPassword()
                    observeCheckPhoneNumberLivedata()

                    /* //send verification code
                     loginWithFirebase(this, "+" + countryCode + "" + phoneNumber, callbacks!!)*/

                } else {
                    Toast.makeText(this@LoginActivity, getString(R.string.incorrect_phone_number), Toast.LENGTH_SHORT).show()
                    btnNext.isEnabled = true
                }
            }

        }

        parseRemoteConfigStaticUrls()
        //set policy and terms text
        customTextView(tv_terms_policy, this, remoteConfig, driverTerms!!, driverPrivacy!!)
    }


    private fun checkPhoneNumberWithPassword() {
        CheckPhoneNumberWithPasswordModel().apply {
            phoneNumber = "+" + countryCode + "" + this@LoginActivity.phoneNumber
            userType = USER_TYPE
            authViewModel.checkPhoneNumberWithPassword(this)
            authViewModel.prepareFCMToken()
        }

    }

    private fun observeLoginResponse() {
        model!!.observableLoginResponse.observe(this, Observer {
            user.token = it!!.response.access_token
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.access_token)
            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)

            Log.d("LoginActivity", "Refresh token :" + FastSave.getInstance().getString(REFRESH_TOKEN, ""))
            Log.d("LoginActivity", "Access token :" + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))

            when {

                it.response.isComplete && it.response.isActivated && !it.response.isSuspended -> {
                    Log.d("LoginActivity", "IsComplete :" + it.response.isComplete)
                    val verificationViewModel = ViewModelProviders.of(this).get(VerificationViewModel::class.java)
                    verificationViewModel.getUser(FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                    verificationViewModel.profileInfo.observe(this, Observer {
                        user.name = it!!.fullName
                        user.gender = it.gender
                        user.profilePicturePath = it.profilePictureUrl
                        PrefsUtils.setUserInfo(user, applicationContext)
                        FastSave.getInstance().saveString(USER_NAME, it.fullName)
                        FastSave.getInstance().saveString(USER_EMAIL, it.email)

                        FastSave.getInstance().saveBoolean(IS_PROFILE_COMPLETED, true)
                        saveLocale(it)
                        Log.d("LoginActivity", "Start MainActivity")
                        startCertainActivity(MainActivity::class.java, "")
                    })

                }
                it.response.isComplete && !it.response.isActivated -> {
                    Log.d("LoginActivity", "Start Pending Activity")
                    startCertainActivity(PendingActivity::class.java, "")
                    FastSave.getInstance().saveBoolean(IS_PROFILE_COMPLETED, true)

                }
                it.response.isComplete && it.response.isSuspended -> {
                    Log.d("LoginActivity", "Start Suspending Activity")
                    startCertainActivity(PendingActivity::class.java, "1")
                    FastSave.getInstance().saveBoolean(IS_PROFILE_COMPLETED, true)

                }
                else -> {
                    Log.d("LoginActivity", "Start Complete Profile Activity")
                    startCertainActivity(CompleteProfileActivity::class.java, "")
                    FastSave.getInstance().saveBoolean(IS_PROFILE_COMPLETED, false)

                }
            }
        })

    }

    private fun observeCheckPhoneNumberLivedata() {
        btnNext.isEnabled = false
        authViewModel.checkPhoneNumberLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer

            dialog?.dismiss()
            if (!it.response!!.exists!!) {
                observeLoginResponse()
                loginWithFirebase(this, "+" + countryCode + "" + phoneNumber, callbacks!!)
                return@Observer
            }

            if (!it.response!!.hasPassword!!) {
                loginWithFirebase(this, "+" + countryCode + "" + phoneNumber, callbacks!!)
                return@Observer
            }

            if (it.response!!.hasPassword!!) {
                startActivity(Intent(this@LoginActivity, SetPasswordActivity::class.java)
                        .putExtra(COUNTRY_CODE, "+" + tvCountryCode.selectedCountryCode.toString())
                        .putExtra(PHONE_NUMBER, etPhoneNumber.text.toString())
                )

            }
        })
    }

    private fun changeLanguage() {
        if (btn_langauge.text.toString() != "English") {
            LocaleUtils.setLocale(this@LoginActivity, LocaleUtils.ARABIC_LANG_CODE)
        } else {
            LocaleUtils.setLocale(this@LoginActivity, LocaleUtils.ENGLISH_LANG_CODE)
        }
        val refresh = Intent(this@LoginActivity, LoginActivity::class.java)
        refresh.putExtra(LANGUAGE_CHANGED, "true")
        startActivity(refresh)
        overridePendingTransition(0, 0)
        this@LoginActivity.finish()
    }


    private fun startCertainActivity(cls: Class<*>, isSuspended: String) {
        val intent = Intent(this, cls)
        intent.putExtra(IS_FCM_TOKEN_SENT, isFCMTokenSent)
        intent.putExtra(IS_SUSPENDED, isSuspended)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        finish()
        startActivity(intent)
    }


    @SuppressLint("LogNotTimber")
    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, auth: FirebaseAuth) {
        auth.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("TestingFirebase", "LoginActivity Task successful ")
                        // Sign in success, update UI with the signed-in user's information
                        login()
                    } else {

                        if (task.exception is FirebaseAuthInvalidCredentialsException) {
                            // The verification code entered was invalid
                            Toast.makeText(this@LoginActivity, ""
                                    + (task.exception as FirebaseAuthInvalidCredentialsException).errorCode + ": "
                                    + (task.exception as FirebaseAuthInvalidCredentialsException).message
                                    , Toast.LENGTH_LONG).show()
//                            Toast.makeText(this@LoginActivity, getString(R.string.verification_code_entered_is_invalid), Toast.LENGTH_LONG).show()
                            return@addOnCompleteListener
                        }

                        login()

                    }
                }
    }

    private fun login() {
        model!!.addUser(user)
        btnNext.isEnabled = false
        FastSave.getInstance().saveString(IS_MOBILE_VERIFIED, "true")
    }


    @SuppressLint("LogNotTimber")
    private fun initFireBaseCallBack() {
        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {

                if (!this@LoginActivity.isFinishing && dialog != null)
                    dialog?.dismiss()

                Log.d("Sh", "onVerificationCompleted:" + credential)
                user.deviceId = "" + FastSave.getInstance().getString(FIREBASE_TOKEN, "")
                when {
                    etPhoneNumber.text.toString().length > 10 && etPhoneNumber.text.toString().startsWith("0") ->
                        user.phoneNumber = "+" + countryCode + "" + etPhoneNumber.text.toString().substring(1)

                    else -> user.phoneNumber = "+" + countryCode + "" + etPhoneNumber.text.toString()
                }

                signInWithPhoneAuthCredential(credential, FirebaseAuth.getInstance())
            }

            override fun onVerificationFailed(e: FirebaseException) {
                btnNext.isEnabled = true
                dialog?.dismiss()
                Log.w(TAG, "onVerificationFailed", e);
                e.printStackTrace()
                if (e is FirebaseAuthInvalidCredentialsException) {
                    e.printStackTrace()
                    showErrorToast(this@LoginActivity, "Invalid request")
                } else if (e is FirebaseTooManyRequestsException) {
                    e.printStackTrace()
                    showErrorToast(this@LoginActivity, getString(R.string.too_many_requests))
                }
            }

            override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
            ) {
                if (verificationId != null)
                    FastSave.getInstance().saveString(USER_VERIFICATION_ID, verificationId)
                btnNext.isEnabled = false
                try {
                    if (!this@LoginActivity.isFinishing && dialog != null && dialog!!.isShowing)
                        dialog?.dismiss()
                } catch (e: IllegalArgumentException) {
                    e.printStackTrace()
                }

                // Save verification ID and resending token so we can use them later
                storedVerificationId = verificationId
                resendToken = token

                val intent = Intent(this@LoginActivity, VerificationActivity::class.java)
                intent.putExtra(COUNTRY_CODE, tvCountryCode.selectedCountryCode.toString())
                intent.putExtra(PHONE_NUMBER, etPhoneNumber.text.toString())
                intent.putExtra(FIREBASE_VERIFICATION_ID, verificationId)
                startActivity(intent)
            }
        }
    }

    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig.getString(STATIC_URLS)
        val staticUrlsJsonObject = JSONObject(staticUrlsString)
        when {
            Locale.getDefault().language == "ar" -> {
                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_AR).toString()
                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_AR).toString()

            }
            else -> {
                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_EN).toString()
                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_EN).toString()
            }
        }
        driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_EN).toString()
    }

    private fun saveLocale(it: ProfileResponse.ProfileInfo?) {
        user = PrefsUtils.getUserInfo(this!!)
        user.name = it!!.fullName
        user.email = it.email
        if (it.gender != null)
            user.gender = it.gender
        user.profilePictureUrl = it.profilePictureUrl
        user.nationalId = it.nationalId
        PrefsUtils.setUserInfo(user, this!!)
    }
}
