package com.mnasat.nashmi.courier.presentation.completeprofile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.observe
import base.shgardi.basestructure.base.authentication.completeProfile.base.AbstractCompleteProfileActivity
import base.shgardi.basestructure.base.authentication.completeProfile.base.BaseCompleteProfileViewModel
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity.Companion.EXTRA_PHONE
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.doToast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityMainAuthBinding
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.CourierCreatePasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.createaccount.ProfileCreateSuccessfullyFragment
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.presentation.dialogs.ReviewSuccessDialog
import com.mnasat.nashmi.courier.presentation.waitforreview.WaitingForReviewDialog
import kotlinx.android.synthetic.main.activity_main_auth.*
import org.koin.androidx.viewmodel.ext.android.viewModel

open class NewestCourierCompleteProfileActivity : AbstractCompleteProfileActivity<ActivityMainAuthBinding>(), AuthNavigationListener {


    private  val viewModel : CourierCompleteProfileViewModel by viewModel()

    var courierRequest  = CourierCompleteProfileRequest()




    override var request: Any
        get() = courierRequest
        set(value) {}


    var fragments = arrayOf(
        CompleteProfileFragment(),
        IdentitiyCardsFragment(),
        PhotoWithIdFragment(),
        ProfileCreateSuccessfullyFragment()
    )

    override val layoutRes: Int
        get() = R.layout.activity_main_auth

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        getCompleteProfileViewModel()?.request?.observe(this@NewestCourierCompleteProfileActivity) {
            it ?: return@observe
            courierRequest = it
        }

        replaceFragment(fragments[0] , false)

        image_close_screen.setOnClickListener {
            onBackPressed()
        }
    }

    private fun setStepView(step : Int) {
        step_view_auth?.go(step, true)
    }

    fun setStepViewDone() {
        step_view_auth?.done(true)
    }

    private fun replaceFragment(fragment : Fragment , addToBack : Boolean = true) {
       replaceFragment(fragment  , R.id.main_container , addToBack)
    }

    override fun observeResponses() {
//        getCompleteProfileViewModel()?.result?.observe(this, Observer {
//            hideDialogLoading()
//            when (it.status) {
//                Status.LOADING -> showDialogLoading()
//                Status.SUCCESS -> {
//                    hideDialogLoading()
//
//                    if (profilePref.newUserWaitForReview == true) {
//                        WaitingForReviewDialog.showDialog(this@NewestCourierCompleteProfileActivity) {
//                            finishActivityAndPreventBack()
//                        }
//                        return@Observer
//                    }
//
//                    if (profilePref.oldUserNeedUpdate == false
//                        && profilePref.newUserWaitForReview == false
//                        && !CompleteProfilePrefs.getStatus().isSeen
//                    ) {
//                        ReviewSuccessDialog.showDialog(
//                            this@NewestCourierCompleteProfileActivity,
//                            name = profilePref.getUserInfo().name,
//                            image = profilePref.getUserInfo().profilePictureUrl
//                        ) {
//                            finishActivityAndPreventBack()
//                        }
//                        return@Observer
//                    }
//
//                    finishActivityAndPreventBack()
//
//                }
//                Status.ERROR -> {
//                    doToast(this@NewestCourierCompleteProfileActivity, it.data?.message ?: errMsg)
//                }
//                else -> {
//                    hideDialogLoading()
//                }
//
//            }
//        })
    }

    fun navigateToLoginAndFinish() {
        startActivity(
            Intent(
                this@NewestCourierCompleteProfileActivity,
                CourierLoginWithPhoneActivity::class.java
            ).apply {
                this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
        )

        finish()
    }

    fun finishActivityAndPreventBack() {
        try {
            courierRequest.profileImage?.delete()
            courierRequest.nationalityImage?.delete()
            courierRequest.licenceImage?.delete()
            courierRequest.natilonalityWithProfileImage?.delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        getCompleteProfileViewModel()?.updateRequest(CourierCompleteProfileRequest())

        if (profilePref.getUserInfo().hasPassword == false) {
            CourierCreatePasswordActivity.start(this)
            finish()
            return
        }
        onSubmitSuccess()
    }


    override fun setStep(i: Int) {
        setStepView(i)
        binding?.imageCloseScreen?.isVisible = i != 0

    }

    override fun setStepDone() {
        setStepViewDone()
    }


    override fun submit() {

        getViewModel()?.repo?.completeProfile(request)?.observe(this){
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    hideDialogLoading()
                    if (profilePref.newUserWaitForReview == true) {
                        WaitingForReviewDialog.showDialog(this@NewestCourierCompleteProfileActivity) {
                            finishActivityAndPreventBack()
                        }
                        return@observe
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
                        return@observe
                    }

                    finishActivityAndPreventBack()
                }

                Status.ERROR -> {
                    hideDialogLoading()
                    doToast(this@NewestCourierCompleteProfileActivity, it.data?.message ?: errMsg)
                }
                else -> {
                    hideDialogLoading()
                }
            }

        }
    }

    override fun validate(): Boolean {
        return true
    }


    companion object{

        fun start(context: Context?, mobile : String?){
            context?.startActivity(Intent(context , NewestCourierCompleteProfileActivity::class.java).apply {
                putExtra(EXTRA_PHONE, mobile)

            })
        }
    }



    override fun goToMain() {
        MainActivity.start(this)
    }

    override fun onSubmitSuccess() {
        goToMain()
        finish()
    }

    override fun nextToStep(i: Int) {
        try {
            replaceFragment(fragments[i])
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }

    override fun getViewModel(): BaseCompleteProfileViewModel? {
        return getCompleteProfileViewModel()
    }

    open fun getCompleteProfileViewModel() : CourierCompleteProfileViewModel? = viewModel


    override fun showDialogLoading() {
        super.showDialogLoading(60 * 1000L , null)
    }

    override fun startCreatePasswordActivity() {
        CourierCreatePasswordActivity.start(this)
    }
}

interface AuthNavigationListener {
    fun setStep(i: Int)
    fun setStepDone()
    fun submit()
    fun onSubmitSuccess()
    fun nextToStep(i: Int)
}