package shgardi.finance.wallet.domain.models.responses

import com.shgardi.network.AppBaseResponse
import shgardi.finance.wallet.domain.models.ActiveBankItem

data class GetActiveBanksList(val response : List<ActiveBankItem>) : AppBaseResponse()