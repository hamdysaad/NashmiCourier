package base.shgardi.basestructure.presentation.authentication.createPassword


import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.profile.CreatePasswordUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.profile.GetUserPhoneNumberUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.profile.ResetPasswordUseCase
import base.shgardi.basestructure.presentation.BaseEvent
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateNewPasswordViewModel @Inject constructor(
    private val createUserPasswordUseCase: CreatePasswordUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val getUserPhoneNumberUseCase: GetUserPhoneNumberUseCase
) : BaseViewModel<CreatePasswordUiState, BaseEvent>() {

    fun getUserPhoneNumber(observe: (String?) -> Unit) {
        viewModelScope.launch {
            observe.invoke(getUserPhoneNumberUseCase.invoke())
        }
    }

    fun createPassword(pass: String, confirmPass: String) {
        viewModelScope.launch {
            if (validator(pass, confirmPass)) {
                createUserPasswordUseCase.invoke(pass).collectLatest {
                    when (it.status) {
                        Status.LOADING -> {
                            triggerLoadingState()
                        }
                        Status.SUCCESS -> {
                            triggerUiState(CreatePasswordUiState(isSuccess = true))
                        }
                        else -> {
                            triggerErrorState(it.message)
                        }
                    }
                }
            }
        }
    }

    fun resetPassword(pass: String, confirmPass: String) {
        viewModelScope.launch {
            if (validator(pass, confirmPass)) {
                resetPasswordUseCase.invoke(pass).collectLatest {
                    when (it.status) {
                        Status.LOADING -> {
                            triggerLoadingState()
                        }
                        Status.SUCCESS -> {
                            triggerUiState(CreatePasswordUiState(isSuccess = true))
                        }
                        else -> {
                            triggerErrorState(it.message)
                        }
                    }
                }
            }
        }
    }

    override fun initialUiState(): CreatePasswordUiState {
        return CreatePasswordUiState()
    }

    override val loadingUiState: CreatePasswordUiState
        get() = CreatePasswordUiState(isLoading = true)

    override fun errorState(
        errorMessage: String?,
        errorResId: Int
    ): CreatePasswordUiState {
        return CreatePasswordUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    private fun validator(pass: String, confirmPass: String): Boolean {

        AuthenticationValidator.validatePassword(pass).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(CreateNewPasswordEvent.InvalidPass)
                return false
            }
        }

        AuthenticationValidator.validatePassword(confirmPass).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(CreateNewPasswordEvent.InvalidConfirmPass)
                return false
            }
        }

        if (pass != confirmPass) {
            triggerErrorState(errorResId = R.string.new_password_not_matched)
            return false
        }

        return true
    }


}