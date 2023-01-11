package base.shgardi.basestructure.domain.finance.wallet.entity

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize


data class MoneyTransferConfigModel(val userToUserConfig: TransferConfigModel)

@Parcelize
data class TransferConfigModel(
        val minTransfer: Float = 0F,
        val maxTransfer: Float = 0F,
        val transferFee: Float = 0F,
        val transferToUser: Boolean = false,
        var walletAmount: Float = 0F,
) : Parcelable