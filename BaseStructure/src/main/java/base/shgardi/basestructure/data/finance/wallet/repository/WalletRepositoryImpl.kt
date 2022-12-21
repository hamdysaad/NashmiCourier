package base.shgardi.basestructure.data.finance.wallet.repository

import base.shgardi.basestructure.data.finance.wallet.data_source.WalletRemoteDataSource
import base.shgardi.basestructure.data.finance.wallet.mapToModel
import base.shgardi.basestructure.data.finance.wallet.mapWalletTransaction
import base.shgardi.basestructure.data.service.requests.ChargeWalletWithCodeRequest
import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.*
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.wallet.entity.AddMoneyTransferRequestModel
import base.shgardi.basestructure.domain.finance.wallet.entity.MoneyTransferConfigModel
import base.shgardi.basestructure.domain.finance.wallet.entity.TransferConfigModel
import base.shgardi.basestructure.domain.finance.wallet.use_case.ChargeWalletWithCodeModel
import base.shgardi.basestructure.domain.finance.wallet.entity.WalletConfigModel
import base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory.TransactionItem
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository

class WalletRepositoryImpl(
        private val walletRemoteDataSource: WalletRemoteDataSource
) : WalletRepository {

    override suspend fun getCheckoutProvider(request: PaymentRequestDto): Resource<PaymentResponseDto?> =
            walletRemoteDataSource.addPaymentTransAction(request)

    override suspend fun getTransactionHistory(
            pageIndex: Int,
            pageSize: Int
    ): Resource<List<TransactionItem>> {
        return walletRemoteDataSource.getWalletTransaction(pageIndex, pageSize).map {
            mapWalletTransaction(it?.response)
        }
    }

    override suspend fun getWalletConfigurations(): Resource<WalletConfigModel?> {
        return walletRemoteDataSource.getWalletConfigurations().map {
            it?.mapToModel()
        }
    }

    override suspend fun chargeWalletWithCode(code: ChargeWalletWithCodeRequest): Resource<ChargeWalletWithCodeModel?> {
        return walletRemoteDataSource.chargeWalletWithCode(code).map {
            ChargeWalletWithCodeModel(amount = it?.response?.amount?.toFloat())
        }
    }

    override suspend fun updateEnableWalletFirst(state: WalletFirstStat): Resource<WalletFirstStateDto?> =
            walletRemoteDataSource.updateWalletFirstState(state)

    override suspend fun getEnableWalletFirst(): Resource<WalletFirstStateDto?> =
            walletRemoteDataSource.getWalletFirstState()


    override suspend fun getWalletMoneyTransferConfig(): Resource<MoneyTransferConfigModel?> =
            walletRemoteDataSource.getTransferAmountConfigurations().map {
                val toUserTransfer : MoneyTransferConfigurationsDto? =
                        it?.response?.takeIf { !it.isNullOrEmpty() }?.last { it.toUserType == base.shgardi.basestructure.data.identity.UserType.USER.typeId }
                MoneyTransferConfigModel(
                        userToUserConfig = TransferConfigModel(
                                minTransfer = toUserTransfer?.minimumAmount?.toFloat() ?: 0f,
                                maxTransfer = toUserTransfer?.maximumAmount?.toFloat() ?: 0f,
                                transferToUser = toUserTransfer != null,
                                transferFee = toUserTransfer?.totalCommissionValue?.toFloat()
                                        ?: 0f
                        )
                )
            }
    override suspend fun addMoneyTransferRequest(request: WalletTransferRequest): Resource<AddMoneyTransferRequestModel?> =
        walletRemoteDataSource.addMoneyTransferRequest(request).map {
            AddMoneyTransferRequestModel(id = it?.response?.id)
        }
}