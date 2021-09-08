package com.mnasat.nashmi.courier.sms_login.final_change_phone

import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.v3_login_sms.model.change_phone_number.request.ChangePhoneNumberRequest
import base.shgardi.basestructure.v3_login_sms.model.verify_phone_number.request.VerifyPhoneNumberRequest
import base.shgardi.basestructure.v3_login_sms.repo.AuthRepoV3

class FinalChangePhoneViewModel(
    val authRepoV3: AuthRepoV3,
    val profilePref: ProfilePref
) : ViewModel() {

    fun verifyPhoneNumber(request: VerifyPhoneNumberRequest) = authRepoV3.verifyPhoneNumber(request)
    fun changePhoneNumber(request: ChangePhoneNumberRequest) = authRepoV3.changePhoneNumber(request)

    fun getCurrentNumber(): String? {
        return profilePref.getUserInfo().phoneNumber
    }
}