package base.shgardi.basestructure.presentation.authentication.completeprofile.user

import android.text.Editable
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.profile.CompleteProfileUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import io.intercom.android.sdk.utilities.SimpleTextWatcher
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserCompleteProfileViewModel @Inject constructor(
    private val completeProfileUseCase: CompleteProfileUseCase
) : BaseViewModel<UserCompleteProfileUiState, UserCompleteProfileEvent>() {

    private val _request = MutableLiveData(UserCompleteProfileModel())
    val request: LiveData<UserCompleteProfileModel> = _request

    override val loadingUiState: UserCompleteProfileUiState
        get() = UserCompleteProfileUiState(isLoading = true)

    override fun initialUiState(): UserCompleteProfileUiState {
        return UserCompleteProfileUiState()
    }

    fun setProfilePicture(profilePicture: String?) {
        _request.value = _request.value?.copy(profileImage = profilePicture)
    }

    override fun errorState(errorMessage: String?, errorResId: Int): UserCompleteProfileUiState {
        return UserCompleteProfileUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    val nameWatcher = object : SimpleTextWatcher() {
        override fun afterTextChanged(s: Editable?) {
            s?.let {
                _request.value = _request.value?.copy(fullName = it.toString().trim())
            }
        }
    }

    val emailWatcher = object : SimpleTextWatcher() {
        override fun afterTextChanged(s: Editable?) {
            s?.let {
                _request.value = _request.value?.copy(email = it.toString().trim())
            }
        }
    }

    fun setSelectedGender(gender: String) {
        _request.value = _request.value?.copy(gender = gender)
    }

    fun getSelectedGender(): String? = _request.value?.gender

    fun completeProfile() {
        viewModelScope.launch {
            if (validator()) {
                val request = _request.value!!
                completeProfileUseCase.invoke(request).collect {
                    when (it.status) {
                        Status.LOADING -> {
                            triggerLoadingState()
                        }
                        Status.SUCCESS -> {
                            triggerUiState(UserCompleteProfileUiState(isSuccess = true))
                        }
                        else -> {
                            triggerErrorState(it.message)
                        }
                    }
                }
            }
        }
    }

    private fun validator(): Boolean {
        val request = _request.value

        if (request == null) {
            triggerErrorState()
            return false
        }
        AuthenticationValidator.validateUserFullName(request.fullName).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(UserCompleteProfileEvent.InvalidName)
                return false
            }
        }

        AuthenticationValidator.validateEmail(request.email).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(UserCompleteProfileEvent.InvalidEmail)
                return false
            }
        }

        if (request.gender.isNullOrEmpty()) {
            triggerErrorState(errorResId = R.string.choose_your_gender)
            return false
        }

        return true
    }

}