package com.mnasat.nashmi.courier.newest_login.activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.mnasat.nashmi.R
import com.mnasat.nashmi.data.User
import com.mnasat.nashmi.ui.activity.base.BaseActivity
import com.mnasat.nashmi.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.ui.activity.verification.AbstractVerificationActivity
import com.mnasat.nashmi.utilis.*
import timber.log.Timber

abstract class NewAbstractVerificationActivity : BaseActivity(), View.OnClickListener {

    private lateinit var auth: FirebaseAuth
    private var storedVerificationId: String? = ""
    protected var newPhoneNumber: String? = ""
    protected var countryCode: String? = ""
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    var code: String? = null
    private var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null
    var user: User = User()
    private var dialog: AlertDialog? = null
    private var cTimer: CountDownTimer? = null

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification_code)

//        etFirstNumberFromLeft.requestFocus()
        et_confirm_code.requestFocus()

        auth = FirebaseAuth.getInstance()

        val intent = intent
        newPhoneNumber = intent.getStringExtra(PHONE_NUMBER)
        storedVerificationId = intent.getStringExtra(FIREBASE_VERIFICATION_ID)

//        tvPhoneNumber.text = newPhoneNumber

        initLoginCallBacks()


        view_resend.visibility = View.GONE
        countDownTimer()

//        editTextWatcher(etFirstNumberFromLeft, etSecondNumberFromLeft)
//        editTextWatcher(etSecondNumberFromLeft, etThirdNumberFromLeft)
//        editTextWatcher(etThirdNumberFromLeft, etForthNumberFromLeft)
//        editTextWatcher(etForthNumberFromLeft, etFifthNumberFromLeft)
//        editTextWatcher(etFifthNumberFromLeft, etSixthNumberFromLeft)

//        editTextWatcherPerfomClick(etSixthNumberFromLeft)
        editTextWatcherPerfomClick(et_confirm_code)

//        btn_confirm_code.setOnClickListener(this)
//        btnEdit.setOnClickListener(this)
//        image_close_screen.setOnClickListener(this)
//        tvResendVeri.setOnClickListener(this)


        setupSomeViews()


        view_resend.setOnClickListener {
//            Log.e("TAG", "onCreate: ")
            resendVerificationCode()
        }

        btn_confirm_code.setOnClickListener {
            onBtnVerifyClick()
        }

        image_close_screen.setOnClickListener {
            onBackPressed()
        }


    }


    override fun onClick(v: View?) {
//        when (v?.id) {
//            R.id.btn_confirm_code -> {
//                onBtnVerifyClick()
//            }
//            R.id.image_close_screen -> {
//                onBackPressed()
//            }
//            R.id.tvResendVeri -> {
//                resendVerificationCode()
//
//            }
//        }
    }

    private fun resendVerificationCode() {
        if (!isInternetConnected(this)) {
            startActivity(Intent(this, NoInternetConnection::class.java))
            return
        }

        view_resend.visibility = View.GONE
        layout_wait_to_resned.visibility = View.VISIBLE


        countDownTimer()
        dialog?.show()

        loginWithFirebase(this, newPhoneNumber ?: "", callbacks!!)

    }


    private fun onBtnVerifyClick() {
        if (checkValidation()) {
//                    etSecondNumberFromLeft.text.toString() +//            code = etFirstNumberFromLeft.text.toString() +
//                    etThirdNumberFromLeft.text.toString() +
//                    etForthNumberFromLeft.text.toString() +
//                    etFifthNumberFromLeft.text.toString() +
//                    etSixthNumberFromLeft.text.toString()

            code = et_confirm_code.text.toString()
            val credential = PhoneAuthProvider.getCredential(storedVerificationId!!, code!!)
            signInWithPhoneAuthCredential(credential, this, auth)


        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
        /*val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)*/
        hideKeyboard(this)
        finish()
    }

    private fun initLoginCallBacks() {
        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                dialog?.dismiss()
                Timber.d("Sh onVerificationCompleted:$credential")
//                signInWithPhoneAuthCredential(credential,this@VerificationActivity,auth)
                Toast.makeText(applicationContext, "Verification failed", Toast.LENGTH_LONG).show()
            }

            override fun onVerificationFailed(e: FirebaseException) {
                dialog?.dismiss()
                e.printStackTrace()
                if (e is FirebaseAuthInvalidCredentialsException) {
                    e.printStackTrace()
                    Toast.makeText(applicationContext, "Invalid request", Toast.LENGTH_LONG).show()
                }
            }

            override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
            ) {
                dialog?.dismiss()
//                Toast.makeText(this@VerificationActivity, "Success", Toast.LENGTH_LONG).show()
                // Save verification ID and resending accessToken so we can use them later
                storedVerificationId = verificationId
                resendToken = token
            }
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, fragmentActivity: androidx.fragment.app.FragmentActivity, auth: FirebaseAuth) {

        showDialogLoading()

        auth.signInWithCredential(credential).addOnCompleteListener(fragmentActivity) { task ->

            hideDialogLoading()

            if (!task.isSuccessful) {
                doToast(this@NewAbstractVerificationActivity, task.exception?.localizedMessage.toString())

                //Toast.makeText(fragmentActivity, "Failed", Toast.LENGTH_LONG).show()
                return@addOnCompleteListener
            }

            if (task.exception is FirebaseAuthInvalidCredentialsException) {
                doLongToast(fragmentActivity, (task.exception as FirebaseAuthInvalidCredentialsException).localizedMessage!!)
                return@addOnCompleteListener
            }

            onVerificationSuccess()
        }

    }

    abstract fun onVerificationSuccess()


    private fun countDownTimer() {
        cTimer = object : CountDownTimer(60000, 1000) {

            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
//                tvResendVeri.isEnabled = false
//                tvResendVeri.setTextColor(ContextCompat.getColor(applicationContext, R.color.paynegrey))
//                tv_timer.setTextColor(ContextCompat.getColor(applicationContext, R.color.selectiveyellow))
//                tv_timer.text = "Wait 00:" + millisUntilFinished / 1000

                tv_timer.text = "00:" + millisUntilFinished / 1000


            }

            override fun onFinish() {
//                tvResendVeri.isEnabled = true
//                tvResendVeri.setTextColor(ContextCompat.getColor(applicationContext, R.color.selectiveyellow))
//                tv_timer.setTextColor(ContextCompat.getColor(applicationContext, R.color.paynegrey))

                view_resend.visibility = View.VISIBLE
                layout_wait_to_resned.visibility = View.GONE

            }

        }.start()

    }

    //cancel timer
    private fun cancelTimer() {
        if (cTimer != null)
            cTimer!!.cancel()
    }

    internal fun checkValidation(): Boolean {
        if (et_confirm_code.text.isEmpty()) {
            toast(getString(R.string.enter_verification_code))
            YoYo.with(Techniques.Shake).duration(500)
                    .playOn(layout_code)
            return false
        } else {
            if (et_confirm_code.text.isNotEmpty() && et_confirm_code.text.length < 6) {
                YoYo.with(Techniques.Shake).duration(500)
                        .playOn(layout_code)
                toast(getString(R.string.complete_verification_code))
                return false
            }
        }
        return true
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
                if (firstEditText.text.isNotEmpty() && firstEditText.text.length == 6) {
                    btn_confirm_code.performClick()
                }
            }

        })
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelTimer()
    }

    companion object {

        fun start(context: Context, countryCode: String, phoneNumber: String, verificationId: String) {

            val intent = Intent(context, AbstractVerificationActivity::class.java)
            intent.putExtra(COUNTRY_CODE, countryCode)
            intent.putExtra(PHONE_NUMBER, phoneNumber)
            intent.putExtra(FIREBASE_VERIFICATION_ID, verificationId)
            context.startActivity(intent)
        }
    }

    private fun setupSomeViews() {

        //for accessing the top textView with chanagabke phone number
        textview_send_verivication_code?.text =
                String.format(getString(R.string.send_verfication_code_on), "$newPhoneNumber")

        val word = "deactivate"
        val start = 50
        val end = start + word.length + 1
        //for accessing the bottom  texView
        val spannableString = SpannableString(getString(R.string.str_if_didnot_receive_please_deactivate))
        val span1: ClickableSpan = object : ClickableSpan() {
            override fun onClick(textView: View) {
                // do some thing
                toast("hi from deactivate")


            }
        }
        spannableString.setSpan(
//                ForegroundColorSpan(Color.BLUE),
                ForegroundColorSpan(ContextCompat.getColor(this, R.color.outrageous_orange)),
                start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
//        SpannableString.setSpan(UnderlineSpan(), start, end, 0)
        spannableString.setSpan(span1, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        tv_deactivate?.movementMethod = LinkMovementMethod.getInstance()
//        binding?.tvDeactivate?.setText(spannableString, TextView.BufferType.SPANNABLE)
        tv_deactivate?.text = spannableString


    }

    private fun smashActivity() {
        finish()
    }


    fun Context?.toast(message: String?) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }


}
