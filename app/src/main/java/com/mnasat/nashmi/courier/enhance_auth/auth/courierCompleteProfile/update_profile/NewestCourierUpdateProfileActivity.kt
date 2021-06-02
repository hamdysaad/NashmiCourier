package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile

import androidx.lifecycle.Observer
import base.shgardi.basestructure.base.authentication.completeProfile.base.BaseCompleteProfileViewModel
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileRequest
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.doToast
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.NewestCourierCompleteProfileActivity
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.WaitingForReviewDialog
import com.mnasat.nashmi.courier.newest_login.dialogs.ReviewSuccessDialog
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
                        //courierRequest?.licenceImage?.delete()
                        courierRequest?.natilonalityWithProfileImage?.delete()
                    } catch (e: Exception) {

                    }
                    getCompleteProfileViewModel()?.updateRequest(CompleteProfileRequest())

                    if (profilePref.newUserWaitForReview == true)
                        WaitingForReviewDialog.showDialog(this@NewestCourierUpdateProfileActivity) {
                            finishActivityAndPreventBack()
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
                    }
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
}