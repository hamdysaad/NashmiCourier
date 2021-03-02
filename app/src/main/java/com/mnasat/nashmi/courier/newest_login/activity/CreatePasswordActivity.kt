package com.mnasat.nashmi.courier.newest_login.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Observer
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.BaseActivity
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.databinding.ActivityCreatePasswordNewBinding
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordModel
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkInputTextIsEmpty
import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkInputTextLength
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_create_password.*
import kotlinx.android.synthetic.main.activity_create_password_new.*
import org.koin.android.ext.android.inject


class CreatePasswordActivity : BaseActivity<ActivityCreatePasswordNewBinding>() {

    lateinit var userDetails: User

    val auth by inject<Auth>()

    var flagShowPass1 = true
    private var isForgetPassword = false
    private val viewModel by viewModels<AuthViewModel>()
    private var phoneNumber: String? = ""
    private var countryCode: Int? = 0
    private var numberWithoutCountryCode: String = ""

    override val layoutRes: Int
        get() = R.layout.activity_create_password_new

    override fun initUI(savedInstanceState: Bundle?) {
        setOnClickHandlers()
        userDetails = PrefsUtils.getUserInfo(this)

        bindings()
        addTextListener()
        isForgetPassword = userDetails.isForgetPassword
    }

    private fun bindings() {
        binding?.textViewPhone?.text = userDetails.phoneNumber
        binding?.createPasswordActivity = this@CreatePasswordActivity
    }


    private fun setOnClickHandlers() {

        binding?.onWidgetClicked = View.OnClickListener {
            when (it.id) {
                R.id.image_close_screen -> {
                    onBackPressed()
                }

                R.id.btn_confirm_changes -> {
                    btnConfirmPassChanges()

                }


            }
        }
    }

    private fun btnConfirmPassChanges() {


        if (!checkValidation()) return

        if (isForgetPassword) {
            forgetPassword()
        } else {
            SetUserPasswordModel().apply {
                password = etPassword.text.toString().trim()
                fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
                viewModel.setUserPassword(this)
            }
        }

    }

    private fun showHidePassword1(et: EditText?) {
        if (flagShowPass1) {
            et?.transformationMethod = null
            iv_enter_password?.setImageResource(R.drawable.ic_show_hide_password)

        } else {
            et?.transformationMethod = PasswordTransformationMethod()
            iv_enter_password?.setImageResource(R.drawable.ic_auth_eye_off)

        }
        flagShowPass1 = !flagShowPass1
    }
    //  et?.transformationMethod = PasswordTransformationMethod()

    fun Context?.toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }


    fun addTextListener() {
        binding?.etEnterPassword?.addTextChangedListener {
            binding?.btnConfirmChanges?.isEnabled = it?.isNullOrEmpty() == false && binding?.etConfPass?.text.isNullOrEmpty() == false
        }
        binding?.etConfPass?.addTextChangedListener {
            binding?.btnConfirmChanges?.isEnabled = it?.isNullOrEmpty() == false && binding?.etEnterPassword?.text.isNullOrEmpty() == false

        }
    }

    override fun onBackPressed() {
        doToast(this, getString(R.string.please_create_a_password))
        return
    }


    private fun checkValidation(): Boolean {
        val password = binding?.etEnterPassword?.text.toString().trim()
        val confirmPassword = binding?.etConfPass?.text.toString().trim()

        when {
            !checkInputTextIsEmpty(password) -> {
                binding?.etEnterPassword?.error = getString(R.string.create_password_password_validation)
                return false
            }
            !checkInputTextIsEmpty(confirmPassword) -> {
                binding?.etConfPass?.error = getString(R.string.create_password_confirm_password_validation)
                return false
            }
        }

        when {
            !checkInputTextLength(password) -> {
                binding?.etEnterPassword?.error = getString(R.string.minimum_length_should_be_6)
                return false
            }
            !checkInputTextLength(confirmPassword) -> {
                binding?.etConfPass?.error = getString(R.string.minimum_length_should_be_6)
                return false
            }
        }

        if (password != confirmPassword) {
            doToast(this@CreatePasswordActivity, getString(R.string.new_password_not_matched))
            return false
        }

        return true
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun forgetPassword() {
        CheckPhoneNumberWithPasswordModel().apply {
            newPassword = etPassword.text.toString().trim()
            fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
            viewModel.forgetPassword(this)
        }
        observeForgetPasswordLiveData()
    }

    private fun observeForgetPasswordLiveData() {
        viewModel.forgetPasswordLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer
            userDetails.numberWithoutCountryCode = numberWithoutCountryCode
            userDetails.countryCode = countryCode!!
            userDetails.verified = true
            userDetails.accessToken = it.response!!.accessToken!!
            userDetails.refreshToken = it.response!!.refreshToken!!
            userDetails.isComplete = it.response!!.isComplete!!
            userDetails.isActivated = it.response!!.isActivated!!
            userDetails.isSuspended = it.response!!.isSuspended!!
            userDetails.hasPassword = it.response!!.hasPassword!!
            userDetails.enteredPassword = true
            PrefsUtils.setUserInfo(userDetails, this)


            NashmiApplication.accessToken = userDetails.accessToken
            NashmiApplication.refreshToken = userDetails.refreshToken
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response?.accessToken)
            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response?.refreshToken)

            //Save Access token
            auth.saveAuthData(auth.getAuthData()?.also { auth ->
                auth.accessToken = it.response?.accessToken
                auth.refreshToken = it.response?.refreshToken
            })


            if (!userDetails.isComplete) {
                startActivity(Intent(this, CompleteProfileActivity::class.java))
                finish()
                return@Observer
            }

            if (it.response!!.isSuspended!! || !it.response!!.isActivated!!) {
                startActivity(Intent(this, PendingActivity::class.java))
                this.finish()
                return@Observer
            }

            if (userDetails.isForgetPassword) {
                val user = PrefsUtils.getUserInfo(this)
                user.isForgetPassword = false
                PrefsUtils.setUserInfo(user, this)
                if (user.isComplete && user.isActivated && !user.isSuspended) {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    com.mnasat.nashmi.courier.utilis.hideKeyboard(this)
                    finish()
                }

            }

//            navigate to MainActivity when something goes wrong to prevent getting stuck
            val intent = Intent(this, MainActivity::class.java)
            intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            com.mnasat.nashmi.courier.utilis.hideKeyboard(this)
            finish()


        })
    }

}