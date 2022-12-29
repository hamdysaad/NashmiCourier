package base.shgardi.basestructure.presentation.authentication.verifyaccount

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.utils.Event

data class VerifyAccountUiState(
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    @StringRes override val errorResId: Int = R.string.anErrorOccured,
    val action: Event<VerifyAccountAction>? = null
) : BaseUiState(isLoading, isError, errorMessage, errorResId)

sealed class VerifyAccountAction {
    data class GoToLoginWithPasswordScreen(val phoneNumber: String) : VerifyAccountAction()
    data class GoToUserSuspendedScreed(
        val reason: String,
        val time: Long
    ) :
        VerifyAccountAction()

    data class GoToVerifyPhoneNumberScreen(val phoneNumber: String, val isUsingFirebase: Boolean) :
        VerifyAccountAction()
}