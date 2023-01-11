package base.shgardi.basestructure.presentation.authentication.completeprofile.user

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

class UserCompleteProfileUiState(
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    val isSuccess: Boolean = false,
    override val errorMessage: String? = null,
    @StringRes override val errorResId: Int = R.string.anErrorOccured
) :BaseUiState()