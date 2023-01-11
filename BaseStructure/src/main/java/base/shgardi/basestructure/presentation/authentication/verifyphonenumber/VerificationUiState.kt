package base.shgardi.basestructure.presentation.authentication.verifyphonenumber

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.identity.models.LoginResult
import base.shgardi.basestructure.presentation.BaseUiState

data class VerificationUiState(
    val isCodeSent: Boolean = false,
    val isVerified: Boolean = false,
    val isLoggedIn: Boolean = false,
    val loginResult: LoginResult? = null,
    override val isLoading: Boolean = false,
    override val isError: Boolean = false,
    override  val errorMessage: String? = null,
    @StringRes override  val errorResId: Int = R.string.anErrorOccured
) : BaseUiState(isLoading,isError,errorMessage,errorResId)