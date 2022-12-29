package base.shgardi.basestructure.domain.finance.money_transfer.repository

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.money_transfer.entity.ConfirmTransferRequest

interface MoneyTransferRepository {
    suspend fun confirmMoneyTransfer(request: ConfirmTransferRequest): Resource<AppBaseResponse?>
    suspend fun resendOtpMoneyTransfer(id: String): Resource<AppBaseResponse?>
}