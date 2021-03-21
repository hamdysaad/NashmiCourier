package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.observe
import base.shgardi.basestructure.base.authentication.completeProfile.base.CompleteProfileActivity
import base.shgardi.basestructure.base.authentication.completeProfile.base.CompleteProfileViewModel
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileRequest
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.doToast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityMainAuthBinding
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.WaitingForReviewDialog
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.fragments.CompleteProfileFragment
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.fragments.IdentitiyCardsFragment
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.fragments.PhotoWithIdFragment
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.fragments.ProfileCreateSuccessfullyFragment
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.create_password.CourierCreatePasswordActivity
import com.mnasat.nashmi.courier.newest_login.dialogs.ReviewSuccessDialog
import kotlinx.android.synthetic.main.activity_main_auth.*
import org.koin.androidx.viewmodel.ext.android.viewModel

open class NewestCourierCompleteProfileActivity : CompleteProfileActivity<ActivityMainAuthBinding>(), AuthNavigationListener {

    val model: CourierCompleteProfileViewModel by viewModel()

    companion object {

        fun start(context: Context?, mobile: String?) {
            context?.startActivity(Intent(context, NewestCourierCompleteProfileActivity::class.java).apply {
                putExtra(AbstractLoginWithPasswordActivity.EXTRA_PHONE, mobile)

            })
        }
    }

    var courierRequest: CompleteProfileRequest? = CompleteProfileRequest()

    override var request: Any
        get() = courierRequest!!
        set(value) {}

    var fragments = arrayOf(
            CompleteProfileFragment(),
            IdentitiyCardsFragment(),
            PhotoWithIdFragment(),
            ProfileCreateSuccessfullyFragment()
    )
    var step = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_auth)

        model.request.observe(this@NewestCourierCompleteProfileActivity) {
            courierRequest = it
        }
        addCompleteProfileFragment()

        image_close_screen.setOnClickListener {
            onBackPressed()
        }


    }

    private fun setStepView() {
        step_view_auth.go(step, true)
        if (step == 4) step_view_auth.done(true)
    }

    private fun addCompleteProfileFragment() {
        supportFragmentManager.beginTransaction()
                .replace(R.id.main_container, CompleteProfileFragment())
                .addToBackStack(null)
                .commit()
    }

    override fun observeResponses() {
        model.result.observe(this, Observer {
            hideDialogLoading()
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    hideDialogLoading()
                    try {
                        courierRequest?.profileImage?.delete()
                        courierRequest?.nationalityImage?.delete()
                        courierRequest?.licenceImage?.delete()
                        courierRequest?.natilonalityWithProfileImage?.delete()
                    } catch (e: Exception) {

                    }
                    model.updateRequest(CompleteProfileRequest())

                    if (profilePref.newUserWaitForReview == true)
                        WaitingForReviewDialog.showDialog(this@NewestCourierCompleteProfileActivity) {
                            finishActivityAndPreventBack()
                        }
                    if (profilePref.oldUserNeedUpdate == false
                            && profilePref.newUserWaitForReview == false
                            && !CompleteProfilePrefs.getStatus().isSeen
                    ) {
                        ReviewSuccessDialog.showDialog(
                                this@NewestCourierCompleteProfileActivity,
                                name = profilePref.getUserInfo().name,
                                image = profilePref.getUserInfo().profilePictureUrl
                        ) {
                            finishActivityAndPreventBack()
                        }
                    }
                }
                Status.ERROR -> {
                    doToast(this@NewestCourierCompleteProfileActivity, it.data?.message ?: errMsg)
                }
                else -> {
                    hideDialogLoading()
                }

            }
        })
    }

    fun navigateToLoginAndFinish() {
        startActivity(
                Intent(
                        this@NewestCourierCompleteProfileActivity,
                        CourierLoginActivity::class.java
                ).apply {
                    this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
        )
        finish()
    }

    override fun onNavigate() {
        if (step == 4) finishActivityAndPreventBack()
        handle()
    }

    fun handle() {
        when (step) {
            0, 1 -> {
                step++
                setStepView()
                navigateToNextStep()
            }
            2 -> {
                step++
                setStepView()
                navigateToNextStep()
            }
            3 -> {
                doRequest()
            }
        }
    }

    private fun finishActivityAndPreventBack() {
        if (profilePref.getUserInfo().hasPassword == false) {
            startActivity(Intent(this, CourierCreatePasswordActivity::class.java))
            this.finish()
            return
        }
        goToMain()
    }

    override fun onBack() {
        onBackPressed()
    }

    fun navigateToNextStep() {
        supportFragmentManager.beginTransaction()
                .replace(R.id.main_container, fragments[step])
                .addToBackStack(null)
                .commit()
    }

    override fun onBackPressed() {
        if (step == 0) return
        step--
        setStepView()
        super.onBackPressed()

    }

    override fun validate(): Boolean {
        return true
    }

    override val layoutRes: Int
        get() = R.layout.activity_main_auth

    override fun getViewModel(): CompleteProfileViewModel? {
        return model
    }


}

interface AuthNavigationListener {
    fun onNavigate()
    fun onBack()
}