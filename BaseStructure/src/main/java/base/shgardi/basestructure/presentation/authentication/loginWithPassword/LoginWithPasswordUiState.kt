package base.shgardi.basestructure.presentation.authentication.loginWithPassword

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

data class LoginWithPasswordUiState(
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    @StringRes override val errorResId: Int = R.string.anErrorOccured,
) : BaseUiState(isLoading, isError, errorMessage, errorResId)
