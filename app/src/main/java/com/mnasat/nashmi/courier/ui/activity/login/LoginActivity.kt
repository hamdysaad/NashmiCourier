//package com.mnasat.nashmi.courier.ui.activity.login
//
//import android.annotation.SuppressLint
//import android.app.AlertDialog
//import android.content.Intent
//import android.os.Bundle
//import androidx.activity.viewModels
//import androidx.lifecycle.Observer
//import base.shgardi.basestructure.App_base.auth.Auth
//import com.appizona.yehiahd.fastsave.FastSave
//import com.google.firebase.remoteconfig.FirebaseRemoteConfig
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.data.User
//import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
//import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
//import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
//import com.mnasat.nashmi.courier.ui.activity.auth.set_user_password.SetPasswordActivity
//import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
//import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity
//import com.mnasat.nashmi.courier.utilis.*
//import dmax.dialog.SpotsDialog
//import kotlinx.android.synthetic.main.activity_change_phone_number.*
//import kotlinx.android.synthetic.main.sign_in_layout.*
//import kotlinx.android.synthetic.main.sign_in_layout.btnNext
//import org.json.JSONObject
//import org.koin.android.ext.android.inject
//import java.util.*
//
//
//class LoginActivity : BaseActivity() {
//
//    val auth by inject<Auth>()
//
//    private val TAG = "LoginActivity"
//    private var countryCode: String? = ""
//    private var phoneNumber: String? = ""
//
//    private var isFCMTokenSent: Boolean? = false
//    private var dialog: AlertDialog? = null
//
//    var user: User = User()
//
//    private lateinit var remoteConfig: FirebaseRemoteConfig
//    private var driverTerms: String? = null
//    private var driverPrivacy: String? = null
//
//    private val authViewModel by viewModels<AuthViewModel>()
//    private val model by viewModels<LoginViewModel>()
//
//    @SuppressLint("LogNotTimber")
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.sign_in_layout)
//        remoteConfig = initFireBaseRemoteConfig()
//        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog).setContext(this).build()
//
//        tvCountryCode.setCustomMasterCountries(customCountryCodes)
//
//        btn_langauge.setOnClickListener {
//            changeLanguage()
//        }
//
//        model.isFCMTokenSent.observe(this, Observer<Boolean> {
//            isFCMTokenSent = it
//        })
//
//
//        btnNext.setOnClickListener {
//            if (!isInternetConnected(this)) {
//                showErrorToast(this, getString(R.string.no_internet_connection))
//                return@setOnClickListener
//            }
//            if (etPhoneNumber.text.toString().length !in 9..11) {
//                showErrorToast(this, getString(R.string.incorrect_phone_number))
//                return@setOnClickListener
//            }
//
//            btnNext.isEnabled = false
//            dialog?.show()
//            countryCode = tvCountryCode.selectedCountryCode.toString()
//            phoneNumber = etPhoneNumber.text.toString()
//
//            if (phoneNumber!!.first() == '0')
//                phoneNumber = phoneNumber!!.substring(1)
//
//            user.phoneNumber =  "+$countryCode$phoneNumber"
//            user.countryCode = tvCountryCode.selectedCountryCodeAsInt
//            user.numberWithoutCountryCode = phoneNumber.toString()
//            PrefsUtils.setUserInfo(user, this)
//
//            observeCheckPhoneNumberLivedata()
//            checkPhoneNumberWithPassword()
//        }
//
//        parseRemoteConfigStaticUrls()
//        //set policy and terms text
//        customTextView(tv_terms_policy, this, remoteConfig, driverTerms!!, driverPrivacy!!)
//    }
//
//
//    private fun checkPhoneNumberWithPassword() {
//        CheckPhoneNumberWithPasswordModel().apply {
//            phoneNumber = "+" + countryCode + "" + this@LoginActivity.phoneNumber
//            userType = USER_TYPE
//            authViewModel.checkPhoneNumberWithPassword(this)
//            authViewModel.prepareFCMToken()
//        }
//
//    }
//
//
//    private fun observeCheckPhoneNumberLivedata() {
//        btnNext.isEnabled = false
//        authViewModel.checkPhoneNumberLiveData.observe(this, Observer {
//            dialog?.dismiss()
//
//            if (it?.response == null) return@Observer
//            user.hasPassword = it.response?.hasPassword ?: false
//            PrefsUtils.setUserInfo(user, this)
//
//            if (it.response?.exists == false) {
//                // todo navigate to verification activity and add observeLoginRespoonse in onCreate
//                val intent = Intent(this@LoginActivity, VerificationActivity::class.java)
//                intent.putExtra("ActivityName", LoginActivity::class.java.name.toString())
//                startActivity(intent)
//                return@Observer
//            }
//
//            if (it.response?.hasPassword == false) {
//                val intent = Intent(this@LoginActivity, VerificationActivity::class.java)
//                intent.putExtra("ActivityName", LoginActivity::class.java.name.toString())
//                startActivity(intent)
//                return@Observer
//            }
//
//            if (it.response?.hasPassword == true) {
//                login()
//                startActivity(Intent(this@LoginActivity, SetPasswordActivity::class.java))
//            }
//        })
//    }
//
//    private fun changeLanguage() {
//        changeAppLang(this@LoginActivity)
//        val refresh = Intent(this@LoginActivity, LoginActivity::class.java)
//        refresh.putExtra(LANGUAGE_CHANGED, "true")
//        startActivity(refresh)
////        overridePendingTransition(0, 0)
//        this@LoginActivity.finish()
//    }
//
//
//    private fun startCertainActivity(cls: Class<*>, isSuspended: String) {
//        val intent = Intent(this, cls)
//        intent.putExtra(IS_FCM_TOKEN_SENT, isFCMTokenSent)
//        intent.putExtra(IS_SUSPENDED, isSuspended)
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
//        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
//        finish()
//        startActivity(intent)
//    }
//
//
//    private fun login() {
//        val user = User()
//        user.phoneNumber = "+$countryCode$phoneNumber"
//        model.addUser(user)
//        btnNext.isEnabled = false
//        FastSave.getInstance().saveString(IS_MOBILE_VERIFIED, "true")
//        model.observableLoginResponse.observe(this, androidx.lifecycle.Observer {
//            user.accessToken = it!!.response.access_token
//            user.refreshToken = it.response.refreshToken
//            user.isComplete = it.response.isComplete
//            user.isActivated = it.response.isActivated
//            user.isSuspended = it.response.isSuspended
//            user.hasPassword = it.response.hasPassword
//
//            PrefsUtils.setUserInfo(user, this)
//
//            NashmiApplication.accessToken = it.response.access_token
//            NashmiApplication.refreshToken = it.response.refreshToken
//            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.access_token)
//            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
//
//            //Save Access token
//            auth.saveAuthData(auth.getAuthData()?.also { auth ->
//                auth.accessToken  = it.response.access_token
//                auth.refreshToken  = it.response.refreshToken
//            })
//
//
//        })
//    }
//
//
//    private fun parseRemoteConfigStaticUrls() {
//        val staticUrlsString = remoteConfig.getString(STATIC_URLS)
//        val staticUrlsJsonObject = JSONObject(staticUrlsString)
//        when {
//            Locale.getDefault().language == "ar" -> {
//                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_AR).toString()
//                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_AR).toString()
//
//            }
//            else -> {
//                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_EN).toString()
//                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_EN).toString()
//            }
//        }
//        driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_EN).toString()
//    }
//
//    private fun saveLocale(it: ProfileResponse.ProfileInfo?) {
//        user = PrefsUtils.getUserInfo(this!!)
//        user.name = it!!.fullName
//        user.email = it.email
//        if (it.gender != null)
//            user.gender = it.gender
//        user.profilePictureUrl = it.profilePictureUrl
//        user.nationalId = it.nationalId
//        PrefsUtils.setUserInfo(user, this!!)
//    }
//
//}
