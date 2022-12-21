package base.shgardi.basestructure.presentation.authentication.changephonenumber.verifynewphonenumber

import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

class VerifyNewPhoneNumberUiState(
    val isPhoneChanged: Boolean = false,

    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    override val errorResId: Int = R.string.anErrorOccured
) : BaseUiState(isLoading = isLoading, isError = isError, errorMessage, errorResId)
