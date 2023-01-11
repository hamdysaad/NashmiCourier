package base.shgardi.basestructure.presentation.authentication.changephonenumber.verifynewphonenumber

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.profile.ChangePhoneNumberUseCase
import base.shgardi.basestructure.presentation.BaseEvent
import base.shgardi.basestructure.presentation.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyNewPhoneNumberViewModel @Inject constructor(
    private val changePhoneNumberUseCase: ChangePhoneNumberUseCase
) : BaseViewModel<VerifyNewPhoneNumberUiState, BaseEvent>() {


    fun changePhoneNumber(newPhoneNumber: String, userType: Int) {
        viewModelScope.launch(exceptionHandler) {
            changePhoneNumberUseCase.invoke(newPhoneNumber, userType).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> triggerUiState(VerifyNewPhoneNumberUiState(isPhoneChanged = true))
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }


    override val loadingUiState: VerifyNewPhoneNumberUiState
        get() = VerifyNewPhoneNumberUiState(isLoading = true)

    override fun initialUiState(): VerifyNewPhoneNumberUiState {
        return VerifyNewPhoneNumberUiState()
    }

    override fun errorState(errorMessage: String?, errorResId: Int): VerifyNewPhoneNumberUiState {
        return VerifyNewPhoneNumberUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }
}