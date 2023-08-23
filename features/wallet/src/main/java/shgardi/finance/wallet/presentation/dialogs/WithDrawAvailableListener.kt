package shgardi.finance.wallet.presentation.dialogs

import shgardi.finance.wallet.data.dto.ClaimResponse

interface WithDrawAvailableListener {
    fun onItemClicked(response: ClaimResponse)
}