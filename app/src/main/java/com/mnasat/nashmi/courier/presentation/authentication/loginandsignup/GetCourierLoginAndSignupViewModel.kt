package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.shgardi.auth.domain.profile.GetLocaleUserUseCase
import com.shgardi.basecore.pref.User
import dagger.hilt.android.lifecycle.HiltViewModel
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