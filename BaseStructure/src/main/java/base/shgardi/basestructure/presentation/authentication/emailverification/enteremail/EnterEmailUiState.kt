package base.shgardi.basestructure.presentation.authentication.emailverification.enteremail

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

data class EnterEmailUiState(
    val isEmailSent: Boolean = false,
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    @StringRes override val errorResId: Int = R.string.anErrorOccured
) : BaseUiState(isLoading, isError, errorMessage, errorResId)