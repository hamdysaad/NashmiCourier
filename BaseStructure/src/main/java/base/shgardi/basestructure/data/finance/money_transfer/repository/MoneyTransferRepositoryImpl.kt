package base.shgardi.basestructure.data.finance.money_transfer.repository

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data.finance.money_transfer.data_source.MoneyTransferRemoteDataSource
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.money_transfer.entity.ConfirmTransferRequest
import base.shgardi.basestructure.domain.finance.money_transfer.repository.MoneyTransferRepository

class MoneyTransferRepositoryImpl(private val moneyTransferRemoteDataSource: MoneyTransferRemoteDataSource) :
    MoneyTransferRepository {
    override suspend fun confirmMoneyTransfer(request: ConfirmTransferRequest): Resource<AppBaseResponse?> =
        moneyTransferRemoteDataSource.confirmTransfer(request)

    override suspend fun resendOtpMoneyTransfer(id: String): Resource<AppBaseResponse?> =
        moneyTransferRemoteDataSource.resendOtpTransfer(id)
}