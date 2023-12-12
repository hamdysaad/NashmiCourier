package shgardi.finance.wallet.domain.models

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.dto.UserClaimModel

sealed interface ClaimMoneyResult{

    object  None : ClaimMoneyResult
    object  Loading : ClaimMoneyResult
    object  CantWithdraw : ClaimMoneyResult
    object  Success : ClaimMoneyResult
    class  Error(val  resource : NetworkResource<UserClaimModel?>) : ClaimMoneyResult

}