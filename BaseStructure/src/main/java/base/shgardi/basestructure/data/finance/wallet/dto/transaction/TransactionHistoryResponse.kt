package base.shgardi.basestructure.data.finance.wallet.dto.transaction

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class TransactionHistoryResponse(
    val response: List<TransactionHistoryData>,
) :AppBaseResponse()