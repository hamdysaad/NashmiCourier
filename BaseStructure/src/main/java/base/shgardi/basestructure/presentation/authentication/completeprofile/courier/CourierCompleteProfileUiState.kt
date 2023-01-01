package base.shgardi.basestructure.presentation.authentication.completeprofile.courier

import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

data class CourierCompleteProfileUiState(
    val isProfileCompletedSuccessfully: Boolean = false,
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    override val errorResId: Int = R.string.anErrorOccured
) : BaseUiState(isLoading = isLoading, isError = isError, errorMessage, errorResId)
