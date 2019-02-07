package com.mnasat.nashmi.courier.ui.activity.login

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.firebase.ui.auth.ErrorCodes
import com.firebase.ui.auth.IdpResponse
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.enablelocation.EnableLocationActivity
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.sign_in_layout.*
import com.mnasat.nashmi.courier.utilis.LocaleUtils.ARABIC_LANG_CODE
import com.mnasat.nashmi.courier.utilis.LocaleUtils.ENGLISH_LANG_CODE




class LoginActivity : BaseActivity() {

    private val TAG = "LoginActivity"
    private var storedVerificationId :String? = ""
    private var countryCode :String? = ""
    private var phoneNumber :String? = ""
    private var lang :String? = ""
    private var resendToken :PhoneAuthProvider.ForceResendingToken? = null

    private var dialog : AlertDialog? = null
    var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideActionBar(supportActionBar = supportActionBar)
        setContentView(R.layout.sign_in_layout)

       dialog = SpotsDialog.Builder().setCancelable(false).setContext(this).build()
        //init ViewModel
        btn_langauge.setOnClickListener {
            changeLanguage()
        }

       initFireBaseCallBack()

        btnNext.setOnClickListener {
            //check InternetConnection
            if (etPhoneNumber.text.toString().length in 9..11) {
                if (!isInternetConnected(this)) {
                    startActivity(Intent(this, NoInternetConnection::class.java))
                    return@setOnClickListener
                }

                dialog?.show()
                countryCode = tvCountryCode.selectedCountryCode.toString()
                phoneNumber = etPhoneNumber.text.toString()
                loginWithFirebase(this, "+" + countryCode + "" + phoneNumber, callbacks!!)

            }else{
                Toast.makeText(this@LoginActivity,getString(R.string.incorrect_phone_number),Toast.LENGTH_SHORT).show()
            }
        }

        btnSkip.setOnClickListener {
            startActivity(Intent(this, EnableLocationActivity::class.java))
        }

        //set policy and terms text
        customTextView(tv_terms_policy, this)

    }

    private fun changeLanguage(){
        if (btn_langauge.text.toString() == "English") {
            LocaleUtils.setLocale(this@LoginActivity, LocaleUtils.ARABIC_LANG_CODE)
        } else {
            LocaleUtils.setLocale(this@LoginActivity, LocaleUtils.ENGLISH_LANG_CODE)
        }
        val refresh = Intent(this@LoginActivity, SplashActivity::class.java)
        startActivity(refresh)
        this@LoginActivity.finish()
    }

    private fun initFireBaseCallBack(){
         callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                dialog?.dismiss()
                Log.d("Sh", "onVerificationCompleted:" + credential)
//                signInWithPhoneAuthCredential(credential,this@VerificationActivity,auth)
                Toast.makeText(this@LoginActivity,"Verification failed",Toast.LENGTH_LONG).show()
            }
            override fun onVerificationFailed(e: FirebaseException) {
                dialog?.dismiss()
                Log.w(TAG, "onVerificationFailed", e);
                e.printStackTrace()
                if (e is FirebaseAuthInvalidCredentialsException) {
                    e.printStackTrace()
                    Toast.makeText(this@LoginActivity,"Invalid request",Toast.LENGTH_LONG).show()
                } else if (e is FirebaseTooManyRequestsException) {

                }
            }
            override fun onCodeSent(
                    verificationId: String?,
                    token: PhoneAuthProvider.ForceResendingToken
            ) {
                dialog?.dismiss()
                Toast.makeText(this@LoginActivity,"Success",Toast.LENGTH_LONG).show()
                // Save verification ID and resending token so we can use them later
                storedVerificationId = verificationId
                resendToken = token

                var intent = Intent(this@LoginActivity, VerificationActivity::class.java)
                intent.putExtra(COUNTRY_CODE,tvCountryCode.selectedCountryCode.toString())
                intent.putExtra(PHONE_NUMBER,etPhoneNumber.text.toString())
                intent.putExtra(FIREBASE_VERIFICATION_ID,verificationId)
                startActivity(intent)
            }
        }
    }

}
