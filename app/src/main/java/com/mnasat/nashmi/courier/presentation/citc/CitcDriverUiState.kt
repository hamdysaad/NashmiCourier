package com.mnasat.nashmi.courier.presentation.citc

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.BaseUiState

class CitcDriverUiState(
    val isLinkShown: Boolean = false,
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override val errorMessage: String? = null,
    @StringRes override val errorResId: Int = R.string.anErrorOccured
): BaseUiState(isLoading,isError,errorMessage,errorResId)
