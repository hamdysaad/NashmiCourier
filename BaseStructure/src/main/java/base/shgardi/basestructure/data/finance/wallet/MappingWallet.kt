package base.shgardi.basestructure.data.finance.wallet

import base.shgardi.basestructure.data.finance.wallet.dto.transaction.TransactionHistoryData
import base.shgardi.basestructure.data.finance.wallet.dto.walletconfig.WalletChargeConfigurationsDto
import base.shgardi.basestructure.domain.finance.wallet.entity.WalletConfigModel
import base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory.TransactionItem

fun mapWalletTransaction(result: List<TransactionHistoryData>?): List<TransactionItem> {
    val promoCodeModeList: MutableList<TransactionItem> = mutableListOf()
    result?.forEach { yearResponse ->
        yearResponse.monthData.forEach { monthData ->
            monthData.dayData.forEach { dayData ->
                promoCodeModeList.add(
                    TransactionItem(
                        amount = dayData.amount,
                        createdAt = dayData.createdAt,
                        description = dayData.description,
                        transactionNumber = dayData.transactionNumber.ifEmpty { "" },
                        transactionType = dayData.transactionType,
                        transactionTypeId = dayData.transactionTypeId,
                        paymentId = dayData.paymentId.toString(),
                        orderId = dayData.orderId.toString(),
                    )
                )
            }
        }

    }
    return promoCodeModeList
}

fun WalletChargeConfigurationsDto.mapToModel(): WalletConfigModel = WalletConfigModel(
    minimumAmount = this.response.minimumAmount.toFloat(),
    maximumAmount = this.response.maximumAmount.toFloat()
)

