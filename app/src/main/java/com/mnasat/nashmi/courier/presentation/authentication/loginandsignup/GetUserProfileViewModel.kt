package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.domain.usecaes.authentication.profile.GetUserProfileUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


class GetUserProfileViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase
) : BaseViewModel(){

    fun getProfileData(observe : (User) -> Unit) {
        viewModelScope.launch {
            getUserProfileUseCase.invoke(true).collectLatest {
                observe(it)
            }
        }
    }
}