package base.shgardi.basestructure.presentation.authentication.loginWithPassword

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.login.LoginWithPasswordUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.PreForgetPasswordUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.utils.checkInputTextIsEmpty
import base.shgardi.basestructure.utils.checkInputTextLength
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginWithPasswordViewModel @Inject constructor(
    private val loginWithPasswordUseCase: LoginWithPasswordUseCase,
    private val preForgetPasswordUseCase: PreForgetPasswordUseCase
) : BaseViewModel<LoginWithPasswordUiState, LoginWithPasswordEvent>() {


    fun login(
        phoneNumber: String,
        password: String,
        userType: Int
    ) {
        viewModelScope.launch(exceptionHandler) {
            if (validatePassword(password)) {
                loginWithPasswordUseCase.invoke(
                    phoneNumber,
                    password,
                    userType
                ).collect {
                    when (it.status) {
                        Status.LOADING -> {
                            triggerLoadingState()
                        }
                        Status.SUCCESS -> {
                            triggerEmptyState()
                            triggerEvent(LoginWithPasswordEvent.GoToMainScreen)
                        }
                        else -> {
                            triggerErrorState(it.message)
                        }
                    }
                }
            }
        }
    }


    fun resetPassword(phoneNumber: String, userType: Int) {
        viewModelScope.launch(exceptionHandler) {
            preForgetPasswordUseCase.invoke(phoneNumber, userType).collectLatest {
                when (it.status) {
                    Status.LOADING -> {
                        triggerLoadingState()
                    }
                    Status.SUCCESS -> {
                        if (it.data?.valid == true) {
                            triggerEmptyState()
                            triggerEvent(LoginWithPasswordEvent.GoToVerifyPhoneNumberScreen(it.data.isSMSSent))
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


    override fun errorState(errorMessage: String?, errorResId: Int): LoginWithPasswordUiState {
        return LoginWithPasswordUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    private fun triggerEmptyState() {
        triggerUiState(initialUiState())
    }

    private fun validatePassword(password: String): Boolean {
        if (!checkInputTextIsEmpty(password)) {
            triggerEvent(LoginWithPasswordEvent.ShakePasswordView(R.string.create_password_password_validation))
            return false
        }
        if (!checkInputTextLength(password)) {
            triggerEvent(LoginWithPasswordEvent.ShakePasswordView(R.string.minimum_length_should_be_6))
            return false
        }
        return true
    }

    override val loadingUiState: LoginWithPasswordUiState
        get() = LoginWithPasswordUiState(isLoading = true)

    override fun initialUiState(): LoginWithPasswordUiState = LoginWithPasswordUiState()

}