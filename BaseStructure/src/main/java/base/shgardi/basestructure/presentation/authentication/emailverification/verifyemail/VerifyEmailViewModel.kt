package base.shgardi.basestructure.presentation.authentication.emailverification.verifyemail

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.emailverification.VerifyLaterUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyEmailViewModel @Inject constructor(
    private val verifyLaterUseCase: VerifyLaterUseCase
) : BaseViewModel<VerifyEmailUiState, VerifyEmailEvent>() {

    fun verifyLater() {
        viewModelScope.launch(exceptionHandler) {
            val it = verifyLaterUseCase()
            when (it.status) {
                Status.LOADING -> {
                    triggerLoadingState()
                }
                else -> {
                    triggerUiState(VerifyEmailUiState(isVerifiedLater = true))
                    triggerEvent(VerifyEmailEvent.CloseVerificationActivity)
                }
            }
        }
    }

    override val loadingUiState: VerifyEmailUiState
        get() = VerifyEmailUiState(isLoading = true)

    override fun initialUiState(): VerifyEmailUiState = VerifyEmailUiState()

    override fun errorState(errorMessage: String?, errorResId: Int): VerifyEmailUiState {
        return VerifyEmailUiState(
            isError = true,
            errorResId = errorResId,
            errorMessage = errorMessage
        )
    }
}