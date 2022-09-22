package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.domain.usecaes.authentication.profile.GetUserProfileUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GetCourierLoginAndSignupViewModel @Inject constructor(
    private val getLocaleUserUseCase: GetLocaleUserUseCase
) : BaseViewModel(){

    fun getLocaleUserData(observe : (User) -> Unit) {
        viewModelScope.launch {
            observe.invoke(getLocaleUserUseCase.invoke())
        }
    }
}