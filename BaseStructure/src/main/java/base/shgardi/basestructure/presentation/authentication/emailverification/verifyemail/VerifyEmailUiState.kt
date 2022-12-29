package base.shgardi.basestructure.presentation.authentication.emailverification.verifyemail

import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

data class VerifyEmailUiState(
    val isVerifiedLater: Boolean = false,

    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    override val errorResId: Int = R.string.anErrorOccured
): BaseUiState(isLoading){

}
