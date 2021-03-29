package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.base.CompleteProfileViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.FinalRegionsResponse
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileRequest
import base.shgardi.basestructure.data_layer.Resource
import org.koin.core.inject

class CourierCompleteProfileViewModel(val mRepo: CourierCompleteProfileRepo) :
    CompleteProfileViewModel(mRepo) {
    val profilePref by inject<ProfilePref>()
    val request = MutableLiveData<CompleteProfileRequest?>()

    init {
        request.value = CompleteProfileRequest().apply {
            this.email = profilePref.getUserInfo().email
            this.fullName = profilePref.getUserInfo().name
            this.gender = profilePref.getUserInfo().gender
            this.nationalId = profilePref.getUserInfo().nationalId
            //this.licenseNumber = profilePref.getUserInfo().licenseNumber
            this.cityId = profilePref.getUserInfo().cityId
            this.areaId = profilePref.getUserInfo().areaId
        }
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