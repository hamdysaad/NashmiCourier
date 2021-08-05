package com.mnasat.nashmi.courier.presentation.completeprofile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.base.BaseCompleteProfileViewModel
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileRequest
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.responses.FinalRegionsResponse
import com.mnasat.nashmi.courier.data.source.repositries.CourierCompleteProfileRepo
import java.io.File
import java.net.URI
open class CourierCompleteProfileViewModel(val mRepo: CourierCompleteProfileRepo) :
    BaseCompleteProfileViewModel(mRepo) {

    val request = MutableLiveData<CompleteProfileRequest?>()
    val profilePref: ProfilePref = mRepo.profilePref

    init {
        initRequest()
    }

     fun initRequest() {
        request.value = CompleteProfileRequest().apply {
            this.email = profilePref.getUserInfo().email
            this.fullName = profilePref.getUserInfo().name
            this.gender = profilePref.getUserInfo().gender
            this.nationalId = profilePref.getUserInfo().nationalId
            this.licenseNumber = profilePref.getUserInfo().licenseNumber
            this.cityId = profilePref.getUserInfo().cityId
            this.areaId = profilePref.getUserInfo().areaId
            handleImages(this)
        }
    }

    open fun handleImages(completeProfileRequest: CompleteProfileRequest) {
        if (!profilePref.getUserInfo().profilePicturePath.isNullOrEmpty())
            completeProfileRequest.profileImage = File(URI(profilePref.getUserInfo().profilePicturePath).path)
        if (!profilePref.getUserInfo().licenseNumberPicture.isNullOrEmpty())
            completeProfileRequest.licenceImage = File(URI(profilePref.getUserInfo().licenseNumberPicture).path)
        if (!profilePref.getUserInfo().nationalIdImageUrl.isNullOrEmpty())
            completeProfileRequest.nationalityImage = File(URI(profilePref.getUserInfo().nationalIdImageUrl).path)
        if (!profilePref.getUserInfo().natilonalityWithProfileImage.isNullOrEmpty())
            completeProfileRequest.natilonalityWithProfileImage = File(URI(profilePref.getUserInfo().natilonalityWithProfileImage).path)
    }


    fun getRegions(): LiveData<Resource<FinalRegionsResponse>> {
        return mRepo.getRegions()
    }

    fun validateNationalId(nationalId: String?) = mRepo.validateNationalId(nationalId)
    fun getDriverAreaCity() = mRepo.getDriverAreaCity()

    fun updateRequest(mRequest: CompleteProfileRequest?) {
        request.value = mRequest
    }


}