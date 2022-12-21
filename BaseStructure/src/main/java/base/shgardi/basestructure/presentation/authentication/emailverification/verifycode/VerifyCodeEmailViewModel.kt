package base.shgardi.basestructure.presentation.authentication.emailverification.verifycode

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.emailverification.SendEmailUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.emailverification.VerifyEmailUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyCodeEmailViewModel @Inject constructor(
    private val verifyEmailUseCase: VerifyEmailUseCase,
    private val sendEmailUseCase: SendEmailUseCase
) : BaseViewModel<VerifyCodeEmailUiState, VerifyCodeEmailEvent>() {

    fun verifyEmailCode(code: String) {
        viewModelScope.launch(exceptionHandler) {
            if (validateCode(code)) {
                triggerLoadingState()
                val it = verifyEmailUseCase(code)
                when (it.status) {
                    Status.SUCCESS -> {
                        triggerUiState(VerifyCodeEmailUiState(isCodeVerified = true))
                    }
                    else -> {
                        triggerErrorState(it.message)
                    }
                }
            } else {
                triggerEvent(VerifyCodeEmailEvent.ShakeCodeEditText)
            }
        }
    }

    fun resendEmail(email: String) {
        viewModelScope.launch(exceptionHandler) {
            triggerLoadingState()
            val it = sendEmailUseCase(email)
            when (it.status) {
                Status.SUCCESS -> {
                    triggerUiState(VerifyCodeEmailUiState(isEmailSent = true))
                }
                else -> {
                    triggerErrorState(it.message)
                }
            }
        }
    }

    private fun validateCode(code: String?): Boolean {
        if (code.isNullOrEmpty()) {
            triggerErrorState(errorResId = R.string.validator)
            return false
        } else if (code.length < 6) {
            triggerErrorState(errorResId = R.string.validator2)
            return false
        }
        return true
    }

    override val loadingUiState: VerifyCodeEmailUiState
        get() = VerifyCodeEmailUiState(isLoading = true)

    override fun initialUiState(): VerifyCodeEmailUiState = VerifyCodeEmailUiState()

    override fun errorState(errorMessage: String?, errorResId: Int): VerifyCodeEmailUiState {
        return VerifyCodeEmailUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }
}