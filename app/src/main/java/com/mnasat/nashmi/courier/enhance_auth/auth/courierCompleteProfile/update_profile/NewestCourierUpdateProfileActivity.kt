package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile

import android.content.Context
import android.content.Intent
import androidx.lifecycle.Observer
import base.shgardi.basestructure.base.authentication.completeProfile.base.BaseCompleteProfileViewModel
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.doToast
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import com.mnasat.nashmi.courier.presentation.completeprofile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.presentation.completeprofile.NewestCourierCompleteProfileActivity
import com.mnasat.nashmi.courier.presentation.dialogs.ReviewSuccessDialog
import com.mnasat.nashmi.courier.presentation.waitforreview.WaitingForReviewDialog
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewestCourierUpdateProfileActivity : NewestCourierCompleteProfileActivity() {

    val mModel by viewModel<UpdateProfileViewModel>()


    override fun getViewModel(): BaseCompleteProfileViewModel? {
        return mModel
    }

    override fun getCompleteProfileViewModel(): CourierCompleteProfileViewModel? {
        return mModel
    }

    override fun handle() {
        if (step == 3) {
            updateProfile()
            return
        }
        super.handle()
    }

    fun updateProfile() {
        mModel.updateProfile(mModel.request.value).observe(this, Observer {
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
                        courierRequest?.VehicleRegistration?.delete()
                    } catch (e: Exception) {

                    }
                    getCompleteProfileViewModel()?.updateRequest(CourierCompleteProfileRequest())

                    if (profilePref.newUserWaitForReview == true) {
                        WaitingForReviewDialog.showDialog(this@NewestCourierUpdateProfileActivity) {
                            finishActivityAndPreventBack()
                        }
                        return@Observer
                    }
                    if (profilePref.oldUserNeedUpdate == false
                        && profilePref.newUserWaitForReview == false
                        && !CompleteProfilePrefs.getStatus().isSeen
                    ) {
                        ReviewSuccessDialog.showDialog(
                            this@NewestCourierUpdateProfileActivity,
                            name = profilePref.getUserInfo().name,
                            image = profilePref.getUserInfo().profilePictureUrl
                        ) {
                            finishActivityAndPreventBack()
                        }
                        return@Observer
                    }
                    goToMain()

                }
                Status.ERROR -> {
                    doToast(this@NewestCourierUpdateProfileActivity, it.data?.message ?: errMsg)
                }
                else -> {
                    hideDialogLoading()
                }

            }
        })

    }

    companion object{

        fun start(context: Context?, mobile : String?){
            context?.startActivity(Intent(context , NewestCourierUpdateProfileActivity::class.java).apply {
                putExtra(AbstractLoginWithPasswordActivity.EXTRA_PHONE, mobile)

            })
        }
    }
}