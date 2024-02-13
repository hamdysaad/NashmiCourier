package shgardi.finance.wallet.presentation.uistate

import com.shgardi.basecore.presentation.bases.BaseUiState
import shgardi.finance.wallet.data.dto.ClaimResponse

data class WalletCourierUiState(
        val list: List<ClaimResponse>? = null,
        val openConfirmTransaction: Boolean = false
) : BaseUiState() {


}