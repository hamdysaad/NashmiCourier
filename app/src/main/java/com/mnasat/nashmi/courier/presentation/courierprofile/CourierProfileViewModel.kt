package com.mnasat.nashmi.courier.presentation.courierprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetCourierProfileUseCase
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourierProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetCourierProfileUseCase,
    private val profilePref: ProfilePref
) : ViewModel() {

    private val _state = MutableStateFlow(CourierProfileUiState())
    val state = _state.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        _state.value = CourierProfileUiState.createErrorStateWithCurrentDataIfExists(
            _state.value,
            throwable.localizedMessage
        )
    }

    private var user: User = profilePref.getUserInfo()

    fun refreshUserProfile() {
        viewModelScope.launch(exceptionHandler) {
            _state.value = CourierProfileUiState(isLoading = true)
            getProfileUseCase.invoke(true).collectLatest {
                _state.value = it
                val userUpdated = user.copy(name = it.user.name, email = it.user.email, vehicleRegistrationImageURL = it.user.vehiclePictureUrl)
                updateUserPref(userUpdated)
            }
        }
    }

    private fun updateUserPref(userUpdated: User) {
        profilePref.setUserInfo(userUpdated)
    }
}