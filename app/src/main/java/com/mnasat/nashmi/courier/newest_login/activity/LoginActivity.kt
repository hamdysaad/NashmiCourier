package com.mnasat.nashmi.menu_auth.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.databinding.ObservableField
import base.shgardi.basestructure.data_layer.Status
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.mnasat.nashmi.Internet_utility.ConnectionLiveData
import com.mnasat.nashmi.R
import com.mnasat.nashmi.cusomization.app_base.ClearTaskActivity
import com.mnasat.nashmi.databinding.ActivityNewLoginBinding
import com.mnasat.nashmi.databinding.LayoutNoSoOnFoundBinding
import com.mnasat.nashmi.newAuth.LoginWithPasswordActivity
import com.mnasat.nashmi.no_bla_found.NoBlaBlaFound
import com.mnasat.nashmi.no_bla_found.NoBlaFoundEnum
import com.mnasat.nashmi.repo.repo.ChangeConfigActivity
import com.mnasat.nashmi.repo.repo.DebugEnvPrefs
import com.mnasat.nashmi.ui.activity.auth.ProfilePref
import com.mnasat.nashmi.ui.activity.login.LoginViewModel
import com.mnasat.nashmi.ui.activity.main.MainActivity
import com.mnasat.nashmi.ui.dialogs.SelectCountryCodeDialog
import com.mnasat.nashmi.ui.grocery.GroceryType
import com.mnasat.nashmi.ui.grocery.grocery.GroceryPrefs
import com.mnasat.nashmi.utilis.*
import com.mnasat.nashmi.utilis.LocalizationUtils.Companion.changeAppLang
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import timber.log.Timber


class LoginActivity : ClearTaskActivity<ActivityNewLoginBinding>() {

    val profilePref by inject<ProfilePref>()
    val maxlengthPassword = ObservableField<Int>(9)
    private lateinit var keyBoardDisposable: Disposable
    private var compositeDisposable: CompositeDisposable = CompositeDisposable()
    private var flagRipple = true

    // private lateinit var remoteConfigFirbase: FirebaseRemoteConfig
    private var countryCode: String? = ""
    private var phoneNumber: String? = ""
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private val modelLogin: LoginViewModel by viewModel()
    private var phoneAuthCallbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null
    private var storedVerificationId: String? = ""
    /* private var driverTerms: String? = ""
     private var driverPrivacy: String? = ""*/

    private var selectedCountryCode = COUNTRY_CODE_SAUDI

    override val layoutRes: Int
        get() = R.layout.activity_new_login

    override fun initUI(savedInstanceState: Bundle?) {
        binding?.loginActivity = this@LoginActivity
        hideActionBar(supportActionBar = supportActionBar)
        //intiFirebaseDozen()
        setOnClickHandlers()
        // setupSomeViews()
        initFireBaseCallBack()
        // parseRemoteConfigStaticUrls()
        addTextWatcher()
        addKeyBoardListener()

    }

    private fun addKeyBoardListener() {
        keyBoardDisposable = KeyboardDetector(this).observe().subscribe { status ->
            when (status) {
                KeyboardStatus.OPEN -> {
//                    binding?.viewLogo?.root?.scalingViewY(0.3f, 1.0f)
//                    val logoMoveAnimation: Animation = AnimationUtils.loadAnimation(this, R.anim.anim_zoom_bottom_top)
//                    binding?.viewLogo?.root?.startAnimation(logoMoveAnimation)
//                    YoYo.with(Techniques.ZoomOut)
//                            .playOn(binding?.viewLogo?.root)

                }
                KeyboardStatus.CLOSED -> {
                }

            }
        }
        compositeDisposable.add(keyBoardDisposable)
    }

    private fun checkForInternetConnection(savedInstanceState: Bundle?) {

        binding?.container.let { container ->

            ConnectionLiveData(this).observe(this, androidx.lifecycle.Observer { isconnected ->
                isconnected?.let {
                    if (!it) {
                        container?.removeAllViews()
                        LayoutNoSoOnFoundBinding.inflate(layoutInflater).let {
                            val noBlaBlaFound = NoBlaBlaFound(this)
                            noBlaBlaFound.noBlaFoundTypeEnum = NoBlaFoundEnum.NO_INTERNET_CONNECTION_FOUND
                            it.noBlaBlaFoundFound = noBlaBlaFound
                            container?.addView(it.root)
                        }
                    } else {
                        onCreate(savedInstanceState)
                    }
                }
            })
        }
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

        modelLogin.isUserExist( this ,phoneNumber ?: "", countryCode
                ?: "").observe(this, androidx.lifecycle.Observer {
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {

                    val user = profilePref.getUserInfo()
                    user.phoneNumber = "$countryCode$phoneNumber"
                    profilePref.setUserInfo(user)
                    //phonePref.setPhone("$countryCode$phoneNumber")
                    if (it.data?.response?.hasPassword == true) {
                        hideDialogLoading()
                        LoginWithPasswordActivity.start(this, "$countryCode$phoneNumber")
                        return@Observer
                    }
                    loginWithFirebase(this, "$countryCode$phoneNumber", phoneAuthCallbacks!!)
                }
                else -> {
                    hideDialogLoading()
                    showErrorMsgDialog(it.message ?: getAnErrorOccuredMsg())
                }
            }
        })
    }

    private fun initFireBaseCallBack() {
        phoneAuthCallbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Timber.d("Sh onVerificationCompleted:$credential")
                login("$countryCode$phoneNumber")
            }

            override fun onVerificationFailed(e: FirebaseException) {
                hideDialogLoading()
                e.printStackTrace()

                if (e is FirebaseAuthInvalidCredentialsException) {
                    e.printStackTrace()
                    doToast(this@LoginActivity, getString(R.string.incorrect_phone_number))
                } else
                    doToast(this@LoginActivity, getAnErrorOccuredMsg())
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                try {
                    hideDialogLoading()
                } catch (e: Exception) {
                }
//                Toast.makeText(this@LoginActivity,"Success",Toast.LENGTH_LONG).show()
                // Save verification ID and resending accessToken so we can use them later
                storedVerificationId = verificationId
                resendToken = token

//                VerificationActivity.start(
//                        this@LoginActivity,
//                        tvCountryCode.selectedCountryCode.toString(),
//                        etPhoneNumber.text.toString(),
//                        verificationId
//                )
                VerificationCodeActivity.start(
                        this@LoginActivity,
                        "",
                        "$countryCode$phoneNumber",
                        verificationId
                )


            }
        }
    }

    /* private fun intiFirebaseDozen() {
         remoteConfigFirbase = initFireBaseRemoteConfig()
     }
 */
    /*  private fun setupSomeViews() {

  //        By pressing continue you are agreeing to our Terms &amp; Conditions In addition to our Privacy policy

          val wordTermsCond = "Terms & Conditions"
          val startTerms = 45
          val endTerms = startTerms + wordTermsCond.length + 1


          val wordPrivacyPolicy = "Privacy policy"
          val startPrivacy = 19 + endTerms
          val endPrivacy = startPrivacy + wordPrivacyPolicy.length + 1


          //for accessing the bottom  texView
          val spannableString = SpannableString(getString(R.string.by_pressing_contimnue_you_are))
          val spanTermsCondiotions: ClickableSpan = object : ClickableSpan() {
              override fun onClick(textView: View) {
                  // do some thing
  //                doToast(this@LoginActivity, "spanTermsCondiotions")
                  showTermsAndConditions()

              }
          }
          val spanPrivacyPolicy: ClickableSpan = object : ClickableSpan() {
              override fun onClick(textView: View) {
                  // do some thing
  //                doToast(this@LoginActivity, "spanPrivacyPolicy")
                  showPrivacyPolicy()
              }
          }

          //Terms and conditoins
          spannableString.setSpan(
                  ForegroundColorSpan(ContextCompat.getColor(this, R.color.black)),
                  startTerms, endTerms, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
          spannableString.setSpan(spanTermsCondiotions, startTerms, endTerms, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)


          //Privacy and policy
          spannableString.setSpan(
                  ForegroundColorSpan(ContextCompat.getColor(this, R.color.black)),
                  startPrivacy, endPrivacy, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
          spannableString.setSpan(spanPrivacyPolicy, startPrivacy, endPrivacy, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)



          binding?.tvTermsConditions?.movementMethod = LinkMovementMethod.getInstance()
          binding?.tvTermsConditions?.text = spannableString
      }*/

    private fun setOnClickHandlers() {
        layout_change_app_lang.setOnClickListener {
            changeAppLocalization()
        }

        tvChangeConfig.text = getString(R.string.env).plus(DebugEnvPrefs.getFlavorName())
        tvChangeConfig.setOnClickListener {
            ChangeConfigActivity.start(this)
        }

        binding?.onWidgetClicked = View.OnClickListener {
            when (it.id) {
                /*  R.id.btn_continue -> {
                      checkUserExist()
                  }*/

                R.id.login_face_id -> {

                }

                R.id.continue_no_login -> {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("ArgsLoginWithOutUser", true)
                    })
                    finish()
                }

                /*  R.id.layout_change_app_lang -> {
  //                    Log.e("TAG", "setOnClickHandlers: " )
  //                    doToast(this, "hi from cl_change_language_login ")
                      changeAppLocalization()
                  }*/

            }

        }
    }

    fun changeAppLocalization() {
        changeAppLang(baseContext)
        if (GroceryPrefs.isThereItems(GroceryType.All))
            GroceryPrefs.clear(GroceryType.All)
        startActivity(Intent(baseContext, LoginActivity::class.java))
        finish()
    }


    private fun login(phoneNumber: String) {
        modelLogin.login(this ,  phoneNumber).observe(this, androidx.lifecycle.Observer {
            hideDialogLoading()
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {

                    if (it.data?.isComplete == false) {
                        openCompleteActivity()
                        return@Observer
                    }
                    openMainActivity()
                }
                else -> showErrorMsgDialog(it.message ?: getAnErrorOccuredMsg())
            }
        })
    }


    private fun openCompleteActivity() {
        startActivity(Intent(this, CompleteProfileActivity::class.java))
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
        /* remoteConfigFirbase.fetch(cacheExpiration!!)
         remoteConfigFirbase.activateFetched()*/
        openWebViewActivity(driverTerms, getString(R.string.policy_of_privacy), this@LoginActivity)
    }


    fun showPrivacyPolicy() {
        if (!checkInternet(this@LoginActivity))
            return
        /* remoteConfigFirbase.fetch(cacheExpiration!!)
         remoteConfigFirbase.activateFetched()*/
        openWebViewActivity(driverPrivacy, getString(R.string.policy_of_privacy), this@LoginActivity)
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