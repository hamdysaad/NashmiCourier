package com.mnasat.nashmi.courier.ui.activity.login

import android.app.AlertDialog
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v4.app.FragmentActivity
import android.util.Log
import android.view.View
import android.widget.Toast
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.sign_in_layout.*
import kotlinx.android.synthetic.main.verification_layout.*

class VerificationActivity : AppCompatActivity(),View.OnClickListener {

    private val TAG = "VerificationActivity"

    private lateinit var auth: FirebaseAuth

    private var storedVerificationId :String? = ""
    private var countryCode :String? = ""
    private var phoneNumber :String? = ""
    private var resendToken :PhoneAuthProvider.ForceResendingToken? = null
    private var model: LoginViewModel? = null
    var code : String? = null
    var callbacks : PhoneAuthProvider.OnVerificationStateChangedCallbacks? =null

    var user: User = User()
    private var dialog : AlertDialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.verification_layout)
        auth = FirebaseAuth.getInstance()

        dialog = SpotsDialog.Builder().setCancelable(false).setContext(this).build()

        val intent = intent
        countryCode = intent.getStringExtra(COUNTRY_CODE)
        phoneNumber = intent.getStringExtra(PHONE_NUMBER)
        storedVerificationId = intent.getStringExtra(FIREBASE_VERIFICATION_ID)

        tvPhoneNumber.text = countryCode + "" + phoneNumber

        model = ViewModelProviders.of(this).get(LoginViewModel::class.java)

        //observe token
        model!!.tokenMutableLiveData.observe(this, Observer<String> {
            saveTokenInsharedPreference(it!!, context = baseContext)

        })

        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                dialog?.dismiss()
                Log.d("Sh", "onVerificationCompleted:" + credential)
//                signInWithPhoneAuthCredential(credential,this@VerificationActivity,auth)
                Toast.makeText(this@VerificationActivity,"Verification failed",Toast.LENGTH_LONG).show()
            }

            override fun onVerificationFailed(e: FirebaseException) {
                dialog?.dismiss()
                Log.w(TAG, "onVerificationFailed", e)
                e.printStackTrace()
                if (e is FirebaseAuthInvalidCredentialsException) {
                    e.printStackTrace()
                    Toast.makeText(this@VerificationActivity,"Invalid request",Toast.LENGTH_LONG).show()
                } else if (e is FirebaseTooManyRequestsException) {

                }
            }
            override fun onCodeSent(
                    verificationId: String?,
                    token: PhoneAuthProvider.ForceResendingToken
            ) {
                dialog?.dismiss()
                Toast.makeText(this@VerificationActivity,"Success",Toast.LENGTH_LONG).show()
                // Save verification ID and resending token so we can use them later
                storedVerificationId = verificationId
                resendToken = token
            }
        }

        btnVerify.setOnClickListener(this)
        btnEdit.setOnClickListener(this)
        tvResendVeri.setOnClickListener(this)

    }


    override fun onClick(v: View?) {
        when(v?.id){
            R.id.btnVerify ->{
                code = etFirstNumberFromLeft.text.toString()+
                        etSecondNumberFromLeft.text.toString()+
                        etThirdNumberFromLeft.text.toString()+
                        etForthNumberFromLeft.text.toString()+
                        etFifthNumberFromLeft.text.toString()+
                        etSixthNumberFromLeft.text.toString()

                val credential = PhoneAuthProvider.getCredential(storedVerificationId!!, code!!)

                signInWithPhoneAuthCredential(credential,this,auth)

            }
            R.id.btnEdit ->{
                finish()
            }
            R.id.tvResendVeri ->{
                if (!isInternetConnected(this)) {
                    startActivity(Intent(this, NoInternetConnection::class.java))
                    return
                }

                dialog?.show()
                countryCode = tvCountryCode.selectedCountryCode.toString()
                phoneNumber = etPhoneNumber.text.toString()
                loginWithFirebase(this, "+"+countryCode + "" + phoneNumber, callbacks!!)
            }
        }
    }


    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, fragmentActivity: FragmentActivity, auth: FirebaseAuth) {
        auth.signInWithCredential(credential)
                .addOnCompleteListener(fragmentActivity) { task ->
                    if (task.isSuccessful) {
                        // Sign in success, update UI with the signed-in user's information
                        Log.d(TAG, "signInWithCredential:success")
                        Toast.makeText(fragmentActivity,"Success",Toast.LENGTH_LONG).show()

                        user.phoneNumber = getUserPhoneNumber()
                        //save user in database
                        model!!.addUser(user)
                        //finish LoginActivity
                        this.finish()
                        //launch next activity
                        startActivity(Intent(this, CompleteProfileActivity::class.java))

                    } else {
                        // Sign in failed, display a message and update the UI
                        Log.w("Unable to login", "signInWithCredential:failure", task.exception)
                        Toast.makeText(fragmentActivity,"Failed",Toast.LENGTH_LONG).show()

                        if (task.exception is FirebaseAuthInvalidCredentialsException) {
                            // The verification code entered was invalid
                            Toast.makeText(fragmentActivity,"The verification code entered was invalid",Toast.LENGTH_LONG).show()
                        }
                    }
                }
    }

}
