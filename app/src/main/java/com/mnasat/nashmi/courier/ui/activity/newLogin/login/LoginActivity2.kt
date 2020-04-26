package com.mnasat.nashmi.courier.ui.activity.newLogin.login

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.set_user_password.SetPasswordActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.login.LoginViewModel
import com.mnasat.nashmi.courier.ui.activity.newLogin.setUserPassword.SetPasswordActivity2
import com.mnasat.nashmi.courier.ui.activity.newLogin.verification.VerificationActivity2
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity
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

            user.phoneNumber =  "+$countryCode$phoneNumber"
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
                val intent = Intent(this@LoginActivity2, VerificationActivity2::class.java)
                intent.putExtra("ActivityName", LoginActivity2::class.java.name.toString())
                startActivity(intent)
                return@Observer
            }

            if (!it.response!!.hasPassword!!) {
                val intent = Intent(this@LoginActivity2, VerificationActivity2::class.java)
                intent.putExtra("ActivityName", LoginActivity2::class.java.name.toString())
                startActivity(intent)
                return@Observer
            }

            if (it.response!!.hasPassword!!) {
                login()
                startActivity(Intent(this@LoginActivity2, SetPasswordActivity2::class.java))


            }
        })
    }

    private fun changeLanguage() {
        if (btn_langauge.text.toString() != "English") {
            LocaleUtils.setLocale(this@LoginActivity2, LocaleUtils.ARABIC_LANG_CODE)
        } else {
            LocaleUtils.setLocale(this@LoginActivity2, LocaleUtils.ENGLISH_LANG_CODE)
        }
        val refresh = Intent(this@LoginActivity2, LoginActivity2::class.java)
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


    private fun login() {
        val user = User()
        user.phoneNumber = "+$countryCode$phoneNumber"
        model!!.addUser(user)
        btnNext.isEnabled = false
        FastSave.getInstance().saveString(IS_MOBILE_VERIFIED, "true")
        model!!.observableLoginResponse.observe(this, androidx.lifecycle.Observer {
            user.accessToken = it!!.response.access_token
            user.refreshToken = it.response.refreshToken
            user.isComplete = it.response.isComplete
            user.isActivated = it.response.isActivated
            user.isSuspended = it.response.isSuspended
            user.hasPassword = it.response.hasPassword

            PrefsUtils.setUserInfo(user, this)

            NashmiApplication.accessToken = it!!.response.access_token
            NashmiApplication.refreshToken = it.response.refreshToken
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it!!.response.access_token)
            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
        })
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
