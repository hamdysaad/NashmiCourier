package shgardi.finance.wallet.domain.models.responses

import com.shgardi.network.AppBaseResponse
import com.shgardi.network.BaseApiResponse
import com.shgardi.network.BaseResponseModel
import shgardi.finance.wallet.domain.models.ActiveBankItem
import shgardi.finance.wallet.domain.models.CurrenciesResponse

data class GetActiveCurrenciesList(val response: List<CurrenciesResponse>) : AppBaseResponse()