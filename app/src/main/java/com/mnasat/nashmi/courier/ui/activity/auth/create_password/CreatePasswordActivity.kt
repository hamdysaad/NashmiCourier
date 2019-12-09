package com.mnasat.nashmi.courier.ui.activity.auth.create_password

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.appizona.yehiahd.fastsave.FastSave
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordModel
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.utilis.FIREBASE_TOKEN
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.showErrorToast
import kotlinx.android.synthetic.main.activity_create_password.*
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

class CreatePasswordActivity : AppCompatActivity(), View.OnClickListener {

    private var isClicked = false
    private lateinit var viewModel: AuthViewModel
    private lateinit var mainActivityViewModel: MainActivityViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_password)

        viewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)
        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)


        checkTextValidity(etUserNumber, etPassword, etConfirmPassword)
        checkTextValidity(etPassword, etUserNumber, etConfirmPassword)
        checkTextValidity(etConfirmPassword, etPassword, etUserNumber)

        observeSetUserPasswordResponse()

        ivPasswordVisibility.setOnClickListener(this)
        btnConfirm.setOnClickListener(this)
    }


    override fun onClick(v: View?) {
        when (v) {
            btnConfirm -> {
                if (checkValidation()) {
                    SetUserPasswordModel().apply {
                        password = etPassword.text.toString().trim()
                        fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
                        viewModel.setUserPassword(this)
                    }
                }
            }

            ivPasswordVisibility -> {
                setIcVisibilityIcon()
            }
        }
    }


    private fun checkTextValidity(editTextChanges: EditText, editText1: EditText, editText2: EditText) {
        RxTextView.textChanges(editTextChanges).debounce(0, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    when {
                        editTextChanges.text.toString().isNotEmpty()
                                && editText1.text.toString().isNotEmpty()
                                && editText2.text.toString().isNotEmpty()
                        -> {
                            btnConfirm.setBackgroundResource(R.drawable.active_btn_rounded_bg)
                        }
                        else -> {
                            btnConfirm.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)
                        }
                    }
                }
    }


    private fun setIcVisibilityIcon() {
        if (isClicked) {
            isClicked = false
            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_invisible)
            etPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            etConfirmPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

        } else {
            isClicked = true
            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_visible)
            etPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            etConfirmPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        }
    }


    private fun checkValidation(): Boolean {
        val userNameText = etUserNumber.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        when {
            !checkInputTextIsEmpty(userNameText) -> {
                etUserNumber.error = getString(R.string.create_password_username_validation)
                return false
            }
            !checkInputTextIsEmpty(password) -> {
                etPassword.error = getString(R.string.create_password_password_validation)
                return false
            }
            !checkInputTextIsEmpty(confirmPassword) -> {
                etConfirmPassword.error = getString(R.string.create_password_confirm_password_validation)
                return false
            }
        }

        when {
            !checkInputTextLength(password) -> {
                etPassword.error = getString(R.string.minimum_length_should_be_6)
                return false
            }
            !checkInputTextLength(confirmPassword) -> {
                etConfirmPassword.error = getString(R.string.minimum_length_should_be_6)
                return false
            }
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = getString(R.string.confirm_password_incorrect)
            return false
        }

        return true
    }


    private fun observeSetUserPasswordResponse() {
        viewModel.userPasswordLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer

            val isActivated = it.response!!.isActivated
            val isSuspended = it.response!!.isSuspended
            val userAccessToken = it.response!!.accessToken
            val refreshToken = it.response!!.refreshToken

            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, userAccessToken)
            FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)

            if (userAccessToken!!.isNotEmpty()) {
                when {
                    isActivated!! && !isSuspended!! -> {
                        val intent = Intent(this, MainActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                    }
                    isSuspended!! || !isActivated -> {
                        startActivity(Intent(this, PendingActivity::class.java))
                        this.finish()
                    }
                }
            } else {
                startActivity(Intent(this, SplashActivity::class.java))
                finish()
            }

        })
    }
}
