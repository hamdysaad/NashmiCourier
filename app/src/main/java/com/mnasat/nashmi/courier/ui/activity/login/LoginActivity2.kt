package com.mnasat.nashmi.courier.ui.activity.login

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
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
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.set_user_password.SetPasswordActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationViewModel
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.sign_in_layout.*
import org.json.JSONObject
import java.util.*


class LoginActivity2 : BaseActivity() {

    private val TAG = "LoginActivity"
    private var countryCode: String? = ""
    private var phoneNumber: String? = ""

    private var isFCMTokenSent: Boolean? = false
    private var dialog: AlertDialog? = null

    var user: User = User()

    private lateinit var remoteConfig: FirebaseRemoteConfig
    private var driverTerms: String? = null
    private var driverPrivacy: String? = null

    private val authViewModel by viewModels<AuthViewModel>()
    private val model by viewModels<LoginViewModel>()

    @SuppressLint("LogNotTimber")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sign_in_layout)
        remoteConfig = initFireBaseRemoteConfig()
        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog).setContext(this).build()

        btn_langauge.setOnClickListener {
            changeLanguage()
        }

        model!!.isFCMTokenSent.observe(this, Observer<Boolean> {
            isFCMTokenSent = it
        })


        btnNext.setOnClickListener {
            if (!isInternetConnected(this)) {
                showErrorToast(this, getString(R.string.no_internet_connection))
                return@setOnClickListener
            }
            if (etPhoneNumber.text.toString().length !in 9..11) {
                showErrorToast(this, getString(R.string.incorrect_phone_number))
                return@setOnClickListener
            }

            btnNext.isEnabled = false
            dialog?.show()
            countryCode = tvCountryCode.selectedCountryCode.toString()
            phoneNumber = etPhoneNumber.text.toString()

            if (phoneNumber!!.first() == '0')
                phoneNumber = phoneNumber!!.substring(1)

            user.phoneNumber = countryCode + phoneNumber!!
            user.countryCode = tvCountryCode.selectedCountryCodeAsInt
            user.numberWithoutCountryCode = phoneNumber.toString()
            PrefsUtils.setUserInfo(user, this)

            observeCheckPhoneNumberLivedata()
            checkPhoneNumberWithPassword()
        }

        parseRemoteConfigStaticUrls()
        //set policy and terms text
        customTextView(tv_terms_policy, this, remoteConfig, driverTerms!!, driverPrivacy!!)
    }


    private fun checkPhoneNumberWithPassword() {
        CheckPhoneNumberWithPasswordModel().apply {
            phoneNumber = "+" + countryCode + "" + this@LoginActivity2.phoneNumber
            userType = USER_TYPE
            authViewModel.checkPhoneNumberWithPassword(this)
            authViewModel.prepareFCMToken()
        }

    }


    private fun observeCheckPhoneNumberLivedata() {
        btnNext.isEnabled = false
        authViewModel.checkPhoneNumberLiveData.observe(this, Observer {
            dialog?.dismiss()

            if (it?.response == null) return@Observer
            user.hasPassword = it.response?.hasPassword!!
            PrefsUtils.setUserInfo(user, this)

            if (!it.response!!.exists!!) {
                // todo navigate to verification activity and add observeLoginRespoonse in onCreate
                val intent = Intent(this@LoginActivity2, VerificationActivity::class.java)
                startActivity(intent)
                return@Observer
            }

            if (!it.response!!.hasPassword!!) {
                val intent = Intent(this@LoginActivity2, VerificationActivity::class.java)
                startActivity(intent)
                return@Observer
            }

            if (it.response!!.hasPassword!!) {
                startActivity(Intent(this@LoginActivity2, SetPasswordActivity::class.java))


            }
        })
    }

    private fun changeLanguage() {
        if (btn_langauge.text.toString() != "English") {
            LocaleUtils.setLocale(this@LoginActivity2, LocaleUtils.ARABIC_LANG_CODE)
        } else {
            LocaleUtils.setLocale(this@LoginActivity2, LocaleUtils.ENGLISH_LANG_CODE)
        }
        val refresh = Intent(this@LoginActivity2, LoginActivity::class.java)
        refresh.putExtra(LANGUAGE_CHANGED, "true")
        startActivity(refresh)
        overridePendingTransition(0, 0)
        this@LoginActivity2.finish()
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

//
//    @SuppressLint("LogNotTimber")
//    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, auth: FirebaseAuth) {
//        auth.signInWithCredential(credential)
//                .addOnCompleteListener { task ->
//                    if (task.isSuccessful) {
//                        Log.d("TestingFirebase", "LoginActivity Task successful")
//
//                        logEvent(this, "VerifySuccessFully", Bundle())
//                        // Sign in success, update UI with the signed-in user's information
//                        login()
//                    } else {
//
//                        if (task.exception is FirebaseAuthInvalidCredentialsException) {
//                            // The verification code entered was invalid
//                            Toast.makeText(this@LoginActivity2, ""
//                                    + (task.exception as FirebaseAuthInvalidCredentialsException).errorCode + ": "
//                                    + (task.exception as FirebaseAuthInvalidCredentialsException).message
//                                    , Toast.LENGTH_LONG).show()
////                            Toast.makeText(this@LoginActivity, getString(R.string.verification_code_entered_is_invalid), Toast.LENGTH_LONG).show()
//                            return@addOnCompleteListener
//                        }
//
//                        login()
//
//                    }
//                }
//    }

    private fun login() {
        model!!.addUser(user)
        btnNext.isEnabled = false
        FastSave.getInstance().saveString(IS_MOBILE_VERIFIED, "true")
    }


//    @SuppressLint("LogNotTimber")
//    private fun initFireBaseCallBack() {
//        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
//
//            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
//
//                if (!this@LoginActivity2.isFinishing && dialog != null)
//                    dialog?.dismiss()
//
//                Log.d("Sh", "onVerificationCompleted:" + credential)
//                user.deviceId = "" + FastSave.getInstance().getString(FIREBASE_TOKEN, "")
//                when {
//                    etPhoneNumber.text.toString().length > 10 && etPhoneNumber.text.toString().startsWith("0") ->
//                        user.phoneNumber = "+" + countryCode + "" + etPhoneNumber.text.toString().substring(1)
//
//                    else -> user.phoneNumber = "+" + countryCode + "" + etPhoneNumber.text.toString()
//                }
//
//                signInWithPhoneAuthCredential(credential, FirebaseAuth.getInstance())
//            }
//
//            override fun onVerificationFailed(e: FirebaseException) {
//                btnNext.isEnabled = true
//                dialog?.dismiss()
//                Log.w(TAG, "onVerificationFailed", e);
//                e.printStackTrace()
//
//                when (e) {
//                    is FirebaseAuthInvalidCredentialsException -> showErrorToast(this@LoginActivity2, "Invalid request")
//                    is FirebaseTooManyRequestsException -> showErrorToast(this@LoginActivity2, getString(R.string.too_many_requests))
//
//                }
//            }
//
//            override fun onCodeSent(
//                    verificationId: String,
//                    token: PhoneAuthProvider.ForceResendingToken
//            ) {
//                if (verificationId != null)
//                    FastSave.getInstance().saveString(USER_VERIFICATION_ID, verificationId)
//                btnNext.isEnabled = false
//                try {
//                    if (!this@LoginActivity2.isFinishing && dialog != null && dialog!!.isShowing)
//                        dialog?.dismiss()
//                } catch (e: IllegalArgumentException) {
//                    e.printStackTrace()
//                }
//
//                // Save verification ID and resending token so we can use them later
//                storedVerificationId = verificationId
//                resendToken = token
//
//                val intent = Intent(this@LoginActivity2, VerificationActivity::class.java)
//                intent.putExtra(COUNTRY_CODE, tvCountryCode.selectedCountryCode.toString())
//                intent.putExtra(PHONE_NUMBER, etPhoneNumber.text.toString())
//                intent.putExtra(FIREBASE_VERIFICATION_ID, verificationId)
//                startActivity(intent)
//            }
//        }
//    }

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
