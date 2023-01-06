package base.shgardi.basestructure.presentation.authentication.verifyaccount

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.VerifyAccountUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator
import base.shgardi.basestructure.utils.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyAccountViewModel @Inject constructor(
    private val verifyAccountUseCase: VerifyAccountUseCase
) : BaseViewModel<VerifyAccountUiState, VerifyAccountEvents>() {

    override val loadingUiState: VerifyAccountUiState
        get() = VerifyAccountUiState(isLoading = true)

    override fun initialUiState(): VerifyAccountUiState = VerifyAccountUiState()

    override fun errorState(errorMessage: String?, errorResId: Int): VerifyAccountUiState {
        return VerifyAccountUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    var selectedCountryCode = COUNTRY_CODE_SAUDI


    fun verifyPhoneNumber(phoneNumber: String, userType: Int) {
        val validPhoneNumber: String =
            AuthenticationValidator.validatePhoneNumber(selectedCountryCode, phoneNumber).run {
                if (first.isNotValid()) {
                    triggerEvent(
                        VerifyAccountEvents.Error.InvalidPhoneNumber(
                            first.errorResId ?: R.string.anErrorOccured
                        )
                    )
                    return
                }
                second
            }

        viewModelScope.launch {
            verifyAccountUseCase.invoke(validPhoneNumber, userType).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.ERROR -> {
                        if (it.message?.contains("You Exeeded The Number Of Trails Per Day") == true) {
                            triggerUiState(
                                VerifyAccountUiState(
                                    action = Event(
                                        VerifyAccountAction.GoToVerifyPhoneNumberScreen(
                                            validPhoneNumber,
                                            true
                                        )
                                    )
                                )
                            )
                        } else {
                            triggerErrorState(it.message)
                        }
                    }
                    Status.SUCCESS -> {
                        it.data?.response?.let { response ->
                            if (response.isSuspended && response.suspend?.isTempSuspenden == false) {
                                val suspendedReason = response.suspend.reason ?: ""
                                val time = response.suspend.suspendedTill ?: 0
                                triggerUiState(
                                    VerifyAccountUiState(
                                        action = Event(
                                            VerifyAccountAction.GoToUserSuspendedScreed(
                                                suspendedReason,
                                                time
                                            )
                                        )
                                    )
                                )
                            } else if (response.phoneNumberExist && response.hasPassword) {
                                triggerUiState(
                                    VerifyAccountUiState(
                                        action = Event(
                                            VerifyAccountAction.GoToLoginWithPasswordScreen(
                                                validPhoneNumber
                                            )
                                        )
                                    )
                                )
                            } else {
                                triggerUiState(
                                    VerifyAccountUiState(
                                        action = Event(
                                            VerifyAccountAction.GoToVerifyPhoneNumberScreen(
                                                validPhoneNumber,
                                                !response.isSMSSent
                                            )
                                        )
                                    )
                                )
                            }
                        }
                    }
                    Status.EMPTY -> {
                        //Should never happen here
                        triggerErrorState()
                    }
                }
            }
        }
    }

}