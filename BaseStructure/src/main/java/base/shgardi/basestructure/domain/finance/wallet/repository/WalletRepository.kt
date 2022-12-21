package base.shgardi.basestructure.domain.finance.wallet.repository

import base.shgardi.basestructure.data.service.requests.ChargeWalletWithCodeRequest
import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.PaymentResponseDto
import base.shgardi.basestructure.data.service.response.WalletFirstStat
import base.shgardi.basestructure.data.service.response.WalletFirstStateDto
import base.shgardi.basestructure.data.service.response.WalletTransferRequest
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.wallet.entity.AddMoneyTransferRequestModel
import base.shgardi.basestructure.domain.finance.wallet.entity.MoneyTransferConfigModel
import base.shgardi.basestructure.domain.finance.wallet.use_case.ChargeWalletWithCodeModel
import base.shgardi.basestructure.domain.finance.wallet.entity.WalletConfigModel
import base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory.TransactionItem


interface WalletRepository {

    suspend fun getCheckoutProvider(request: PaymentRequestDto): Resource<PaymentResponseDto?>
    suspend fun getTransactionHistory(pageIndex: Int, pageSize: Int): Resource<List<TransactionItem>>
    suspend fun getWalletConfigurations(): Resource<WalletConfigModel?>
    suspend fun chargeWalletWithCode(code: ChargeWalletWithCodeRequest): Resource<ChargeWalletWithCodeModel?>
    suspend fun updateEnableWalletFirst(state: WalletFirstStat): Resource<WalletFirstStateDto?>
    suspend fun getEnableWalletFirst(): Resource<WalletFirstStateDto?>
    suspend fun getWalletMoneyTransferConfig(): Resource<MoneyTransferConfigModel?>
    suspend fun addMoneyTransferRequest(request: WalletTransferRequest): Resource<AddMoneyTransferRequestModel?>
}