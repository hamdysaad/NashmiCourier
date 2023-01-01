package base.shgardi.basestructure.presentation.rate.rateuser

import androidx.annotation.StringRes
import base.shgardi.basestructure.R


data class RateUserUiState(
    val tags: List<RatingTagUiState> = emptyList(),
    @StringRes val rateName: Int? = null,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    @StringRes val errorResId: Int = R.string.anErrorOccured,
)

data class RatingTagUiState(
    val id: String,
    val text: String,
    val onClick: (Boolean) -> Unit
)
