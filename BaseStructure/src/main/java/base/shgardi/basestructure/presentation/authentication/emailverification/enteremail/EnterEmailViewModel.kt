package base.shgardi.basestructure.presentation.authentication.emailverification.enteremail

import android.util.Patterns
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.profile.GetUserEmailAddressUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.profile.SaveUserEmailUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.emailverification.SendEmailUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EnterEmailViewModel @Inject constructor(
    private val sendEmailUseCase: SendEmailUseCase,
    private val getUserEmailAddress: GetUserEmailAddressUseCase,
    private val saveUserEmailUseCase: SaveUserEmailUseCase
) : BaseViewModel<EnterEmailUiState, EnterEmailEvent>() {


    fun getUserEmailAddress(observe: (String?) -> Unit) {
        viewModelScope.launch {
            observe.invoke(getUserEmailAddress.invoke())
        }
    }


    fun isCurrentEmailVerify(observe: (Boolean?) -> Unit) {
        viewModelScope.launch {
            observe.invoke(getUserEmailAddress.emailVerified())
        }
    }

    fun sendEmail(email: String) {
        viewModelScope.launch(exceptionHandler) {
            if (isEmailValid(email)) {
                triggerLoadingState()
                val it = sendEmailUseCase(email)
                when (it.status) {
                    Status.SUCCESS -> {
                        saveUserEmailUseCase.invoke(email)
                        triggerUiState(EnterEmailUiState(isEmailSent = true))
                        triggerEvent(EnterEmailEvent.GoToVerificationCode)
                    }
                    else -> {
                        triggerErrorState(it.message)
                    }
                }
            }
        }
    }


    private fun isEmailValid(email: String): Boolean {
        if (email.isEmpty()) {
            triggerErrorState(errorResId = R.string.email_is_empty)
            return false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            triggerErrorState(errorResId = R.string.email_invalid)
            return false
        }
        return true
    }

    override val loadingUiState: EnterEmailUiState
        get() = EnterEmailUiState(isLoading = true)

    override fun initialUiState(): EnterEmailUiState = EnterEmailUiState()

    override fun errorState(errorMessage: String?, errorResId: Int): EnterEmailUiState {
        return EnterEmailUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }
}