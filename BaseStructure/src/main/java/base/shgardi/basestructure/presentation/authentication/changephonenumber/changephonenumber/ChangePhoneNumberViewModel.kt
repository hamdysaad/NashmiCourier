package base.shgardi.basestructure.presentation.authentication.changephonenumber.changephonenumber

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.profile.GetUserPhoneNumberUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.profile.VerifyPhoneNumberUseCase
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator
import base.shgardi.basestructure.presentation.authentication.verifyaccount.CountryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePhoneNumberViewModel @Inject constructor(
    private val getUserPhoneNumberUseCase: GetUserPhoneNumberUseCase,
    private val verifyPhoneNumberUseCase: VerifyPhoneNumberUseCase
) : BaseViewModel<BaseUiState, ChangePhoneNumberEvents>() {


    fun getCurrentUserPhoneNumber(
        onSuccess: (Pair<String, CountryUiState>) -> Unit,
        onError: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val phoneNumber = getUserPhoneNumberUseCase.invoke()
                if (!phoneNumber.isNullOrEmpty()) {
                    onSuccess((phoneNumber to CountryUiState.createFromPhoneNumber(phoneNumber)))
                } else {
                    throw Exception("Error while getting current user phone")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e.message)
            }

        }
    }


    override val loadingUiState: BaseUiState
        get() = BaseUiState(isLoading = true)

    override fun initialUiState(): BaseUiState {
        return BaseUiState()
    }

    override fun errorState(errorMessage: String?, errorResId: Int): BaseUiState {
        return BaseUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    fun changePhoneNumber(currentPhone: String, newPhoneNumber: String, countryCode: String) {

        val validPhoneNumber: String =
            AuthenticationValidator.validatePhoneNumber(countryCode, newPhoneNumber).run {
                if (first.isNotValid()) {
                    triggerErrorState(errorResId = first.errorResId ?: R.string.anErrorOccured)
                    triggerEvent(ChangePhoneNumberEvents.ShakePhoneEditText)
                    return
                }
                second
            }

        if (validPhoneNumber == currentPhone) {
            triggerErrorState(errorResId = R.string.enter_different_number)
            triggerEvent(ChangePhoneNumberEvents.ShakePhoneEditText)
            return

        }

        viewModelScope.launch(exceptionHandler) {
            verifyPhoneNumberUseCase.invoke(validPhoneNumber).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(initialUiState())
                        if (!it.data!!.valid) {
                            triggerEvent(ChangePhoneNumberEvents.ShowInvalidPhoneNumberDialog)
                        } else {
                            triggerEvent(
                                ChangePhoneNumberEvents.GoToVerificationScreen(
                                    !it.data.isSMSSent,
                                    validPhoneNumber
                                )
                            )
                        }
                    }
                    else -> {
                        triggerErrorState(it.message)
                    }
                }
            }
        }

    }


    fun setPhoneNumberWithoutCountryCode(phoneNumber: String) : String{
        return when{
            phoneNumber.startsWith(COUNTRY_CODE_EGYPT) -> phoneNumber.substring(3)
            phoneNumber.startsWith(COUNTRY_CODE_SAUDI) -> phoneNumber.substring(4)
            else -> throw Exception("Unknown country code exception")
        }
    }

    fun setCountryCodeDrawable(countryCode:String): Int{
        return if (countryCode == COUNTRY_CODE_EGYPT)R.drawable.ic_auth_eg
        else R.drawable.ic_auth_ksa
    }


}