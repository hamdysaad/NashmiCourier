package base.shgardi.basestructure.presentation.authentication.changepassword.changepassword

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

class ChangePasswordUIState(
    val isSuccess: Boolean = false,
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    @StringRes override val errorResId: Int = R.string.anErrorOccured
) : BaseUiState()