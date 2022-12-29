package base.shgardi.basestructure.presentation.authentication.changepassword.changepassword

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.profile.ChangePasswordUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.profile.GetUserPhoneNumberUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.PreForgetPasswordUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase,
    private val preForgetPasswordUseCase: PreForgetPasswordUseCase,
    private val getUserPhoneNumberUseCase: GetUserPhoneNumberUseCase
) : BaseViewModel<ChangePasswordUIState, ChangePasswordEvent>() {

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            if (validator(currentPassword, newPassword))
                changePasswordUseCase.invoke(currentPassword, newPassword).collect {
                    when (it.status) {
                        Status.LOADING -> {
                            triggerLoadingState()
                        }
                        Status.SUCCESS -> {
                            triggerUiState(ChangePasswordUIState(isSuccess = true))
                        }
                        else -> {
                            triggerErrorState(it.message)
                        }
                    }
                }
        }
    }

    private fun validator(currentPass: String, newPassword: String): Boolean {
        AuthenticationValidator.validatePassword(currentPass).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(ChangePasswordEvent.InvalidCurrentPassword)
                return false
            }
        }

        AuthenticationValidator.validatePassword(newPassword).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(ChangePasswordEvent.InvalidNewPass)
                return false
            }
        }

        if (currentPass == newPassword) {
            triggerErrorState(errorResId = R.string.current_password_and_new_password_is_matched)
            triggerEvent(ChangePasswordEvent.InvalidNewPass)
            return false
        }

        return true

    }

    fun forgetPassword(userType: Int) {
        viewModelScope.launch(exceptionHandler) {

            val phone = getUserPhoneNumberUseCase.invoke()
            if (phone.isNullOrEmpty()) {
                triggerErrorState(errorResId = R.string.anErrorOccured)
                return@launch
            }

            preForgetPasswordUseCase.invoke(phone, userType).collectLatest {
                when (it.status) {
                    Status.LOADING -> {
                        triggerLoadingState()
                    }
                    Status.SUCCESS -> {
                        if (it.data?.valid == true) {
                            triggerUiState(initialUiState())
                            triggerEvent(
                                ChangePasswordEvent.GoToVerifyPhoneNumberScreen(
                                    phone,
                                    it.data.isSMSSent
                                )
                            )
                        } else {
                            triggerErrorState()
                        }
                    }
                    else -> {
                        triggerErrorState(it.message)
                    }
                }
            }
        }
    }


    override val loadingUiState: ChangePasswordUIState
        get() = ChangePasswordUIState(isLoading = true)


    override fun initialUiState(): ChangePasswordUIState {
        return ChangePasswordUIState()
    }


    override fun errorState(errorMessage: String?, errorResId: Int): ChangePasswordUIState {
        return ChangePasswordUIState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }


}