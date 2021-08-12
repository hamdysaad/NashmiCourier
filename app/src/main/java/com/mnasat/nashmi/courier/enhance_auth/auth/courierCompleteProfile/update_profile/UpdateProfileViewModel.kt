package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileResponse
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import com.mnasat.nashmi.courier.presentation.completeprofile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.presentation.utiles.getFileFromImageView

class UpdateProfileViewModel(val updateRepo: CourierUpdateProfileRepo) :
    CourierCompleteProfileViewModel(updateRepo) {


    fun updateProfile(user: Any?): LiveData<Resource<CompleteProfileResponse?>> {
        return updateRepo.updateProfile(user)
    }

    override fun handleImages(completeProfileRequest: CourierCompleteProfileRequest) {
        if (!profilePref.getUserInfo().profilePicturePath.isNullOrEmpty())
            getFileFromImageView(
                profilePref.getUserInfo().profilePicturePath,
                NashmiApplication.context
            ) {
                completeProfileRequest.profileImage = it
            }
        if (!profilePref.getUserInfo().nationalIdImageUrl.isNullOrEmpty())
            getFileFromImageView(
                profilePref.getUserInfo().nationalIdImageUrl,
                NashmiApplication.context
            ) {
                completeProfileRequest.nationalityImage = it
            }

        if (!profilePref.getUserInfo().natilonalityWithProfileImage.isNullOrEmpty())
            getFileFromImageView(
                profilePref.getUserInfo().natilonalityWithProfileImage,
                NashmiApplication.context
            ) {
                completeProfileRequest.natilonalityWithProfileImage = it
            }
        if (!profilePref.getUserInfo().licenseNumberPicture.isNullOrEmpty())
            getFileFromImageView(
                profilePref.getUserInfo().licenseNumberPicture,
                NashmiApplication.context
            ) {
                completeProfileRequest.licenceImage = it
            }

        if (!profilePref.getUserInfo().VehicleRegistrationImageURL.isNullOrEmpty())
            getFileFromImageView(
                profilePref.getUserInfo().VehicleRegistrationImageURL,
                NashmiApplication.context
            ) {
                completeProfileRequest.VehicleRegistration = it
            }

    }

}