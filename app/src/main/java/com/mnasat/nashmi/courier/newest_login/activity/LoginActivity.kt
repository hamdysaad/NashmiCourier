package com.mnasat.nashmi.courier.newest_login.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.widget.addTextChangedListener
import androidx.databinding.ObservableField
import androidx.lifecycle.Observer
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.base.authentication.login.dialog.SelectCountryCodeDialog
import com.appizona.yehiahd.fastsave.FastSave
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.databinding.ActivityNewLoginBinding
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.newest_login.MainAuthActivity
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.set_user_password.SetPasswordActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.login.LoginViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.activity_new_login.*
import kotlinx.android.synthetic.main.sign_in_layout.*
import org.json.JSONObject
import org.koin.android.ext.android.inject
import java.util.*


class LoginActivity : BaseActivity<ActivityNewLoginBinding>() {
    val auth by inject<Auth>()

    private var dialog: AlertDialog? = null

    var user: User = User()

    private lateinit var remoteConfig: FirebaseRemoteConfig
    private var driverTerms: String? = null
    private var driverPrivacy: String? = null

    private val authViewModel by viewModels<AuthViewModel>()
    private val model by viewModels<LoginViewModel>()


    val maxlengthPassword = ObservableField<Int>(9)

    // private lateinit var remoteConfigFirbase: FirebaseRemoteConfig
    private var countryCode: String? = ""
    private var phoneNumber: String? = ""

    private var selectedCountryCode = COUNTRY_CODE_SAUDI

    override val layoutRes: Int
        get() = R.layout.activity_new_login

    override fun initUI(savedInstanceState: Bundle?) {
        binding?.loginActivity = this@LoginActivity

        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog).setContext(this).build()

        //intiFirebaseDozen()
        setOnClickHandlers()
        // setupSomeViews()
        parseRemoteConfigStaticUrls()
        // parseRemoteConfigStaticUrls()
        addTextWatcher()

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

    private fun addTextWatcher() {

        binding?.etCurrentNumber?.addTextChangedListener {
            binding?.btnContinue?.isEnabled = !it.isNullOrEmpty()
        }
    }

    fun openCountryCodeDialog() {
        SelectCountryCodeDialog.showDialog(this@LoginActivity, object : SelectCountryCodeDialog.CountryCodeListener {
            override fun onChooseKSA() {
                maxlengthPassword.set(9)
                selectedCountryCode = COUNTRY_CODE_SAUDI
                tvCountryCodeNumber.text = COUNTRY_CODE_SAUDI
                tvCountryCodeNumber.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_auth_ksa, 0, 0, 0)
            }

            override fun onChooseEG() {
                maxlengthPassword.set(11)
                selectedCountryCode = COUNTRY_CODE_EGYPT
                tvCountryCodeNumber.text = COUNTRY_CODE_EGYPT
                tvCountryCodeNumber.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_auth_eg, 0, 0, 0)
            }

        }, selectedCountryCode)
    }


    fun checkUserExist() {


        if (!validatePhoneNumber())
            return

        phoneNumber = binding?.etCurrentNumber?.text.toString()
        countryCode = /*"+" + binding?.tvCountryCodeNumber?.selectedCountryCode.toString()*/ selectedCountryCode

        if (phoneNumber?.first() == '0')
            phoneNumber = phoneNumber?.substring(1)

        if (!isInternetConnected(this)) {
            showErrorToast(this, getString(R.string.no_internet_connection))
            return
        }
        if (etPhoneNumber.text.toString().length !in 9..11) {
            showErrorToast(this, getString(R.string.incorrect_phone_number))
            return
        }

        btnNext.isEnabled = false
        dialog?.show()
        countryCode = tvCountryCode.selectedCountryCode.toString()
        phoneNumber = etPhoneNumber.text.toString()

        if (phoneNumber!!.first() == '0')
            phoneNumber = phoneNumber!!.substring(1)

        user.phoneNumber = "+$countryCode$phoneNumber"
        user.countryCode = tvCountryCode.selectedCountryCodeAsInt
        user.numberWithoutCountryCode = phoneNumber.toString()
        PrefsUtils.setUserInfo(user, this)

        observeCheckPhoneNumberLivedata()
        checkPhoneNumberWithPassword()
    }

    private fun checkPhoneNumberWithPassword() {
        CheckPhoneNumberWithPasswordModel().apply {
            phoneNumber = "+" + countryCode + "" + this@LoginActivity.phoneNumber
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
            user.hasPassword = it.response?.hasPassword ?: false
            PrefsUtils.setUserInfo(user, this)

            if (it.response?.exists == false) {
                // todo navigate to verification activity and add observeLoginRespoonse in onCreate
                val intent = Intent(this@LoginActivity, VerificationActivity::class.java)
                intent.putExtra("ActivityName", this@LoginActivity::class.java.name.toString())
                startActivity(intent)
                return@Observer
            }

            if (it.response?.hasPassword == false) {
                val intent = Intent(this@LoginActivity, VerificationActivity::class.java)
                intent.putExtra("ActivityName", this@LoginActivity::class.java.name.toString())
                startActivity(intent)
                return@Observer
            }

            if (it.response?.hasPassword == true) {
                login()
                startActivity(Intent(this@LoginActivity, SetPasswordActivity::class.java))
            }
        })
    }


    private fun setOnClickHandlers() {
        layout_change_app_lang.setOnClickListener {
            changeAppLocalization()
        }

        binding?.onWidgetClicked = View.OnClickListener {
            when (it.id) {
                R.id.login_face_id -> {

                }

            }

        }
    }

    fun changeAppLocalization() {
        changeAppLang(baseContext)
        startActivity(Intent(baseContext, LoginActivity::class.java))
        finish()
    }


    private fun login() {
        val user = User()
        user.phoneNumber = "+$countryCode$phoneNumber"
        model.addUser(user)
        btnNext.isEnabled = false
        FastSave.getInstance().saveString(IS_MOBILE_VERIFIED, "true")
        model.observableLoginResponse.observe(this, androidx.lifecycle.Observer {
            user.accessToken = it!!.response.access_token
            user.refreshToken = it.response.refreshToken
            user.isComplete = it.response.isComplete
            user.isActivated = it.response.isActivated
            user.isSuspended = it.response.isSuspended
            user.hasPassword = it.response.hasPassword

            PrefsUtils.setUserInfo(user, this)

            NashmiApplication.accessToken = it.response.access_token
            NashmiApplication.refreshToken = it.response.refreshToken
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.access_token)
            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)

            //Save Access token
            auth.saveAuthData(auth.getAuthData()?.also { auth ->
                auth.accessToken = it.response.access_token
                auth.refreshToken = it.response.refreshToken
            })


        })
    }


    private fun openCompleteActivity() {
        startActivity(Intent(this, MainAuthActivity::class.java))
        finish()
    }

    private fun openMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        hideKeyboard(this)
        finish()
    }


    fun showTermsAndConditions() {
        if (!checkInternet(this@LoginActivity))
            return
        openWebViewActivity(driverTerms
                ?: "", getString(R.string.policy_of_privacy), this@LoginActivity)
    }


    fun showPrivacyPolicy() {
        if (!checkInternet(this@LoginActivity))
            return
        openWebViewActivity(driverPrivacy
                ?: "", getString(R.string.policy_of_privacy), this@LoginActivity)
    }

    fun validatePhoneNumber(): Boolean {
        val number = binding?.etCurrentNumber?.text?.trim().toString()
        if (number.isNullOrEmpty()) {
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.llPhoneNumber)
            doToast(this@LoginActivity, getString(R.string.please_enter_a_valid_phone_number))
            return false
        }
        if (number.length !in 9..11) {
            Toast.makeText(this@LoginActivity, getString(R.string.incorrect_phone_number), Toast.LENGTH_SHORT).show()
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.llPhoneNumber)
            return false
        }

        return true
    }

}