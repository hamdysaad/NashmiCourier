package base.shgardi.basestructure.presentation.rate

import androidx.annotation.StringRes
import base.shgardi.basestructure.R

data class RateOrderUiState(
    val selectedPage: Int = 0,
    @StringRes val nextBtn: Int = R.string.btn_submit,
    @StringRes val cancelBtn: Int = R.string.btn_cancel,

    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null
)
