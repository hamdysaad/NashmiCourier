package shgardi.finance.wallet.data.dto

import android.annotation.SuppressLint
import android.content.Context
import android.os.Parcelable
import androidx.annotation.Keep
import base.coreresource.BaseStrings
import kotlinx.android.parcel.Parcelize
import shgardi.finance.wallet.R
import shgardi.finance.wallet.presentation.withdraw.bankaccount.ClaimType

@Keep
@Parcelize
data class ClaimResponse(
    val name: String = "",
    val id: String? = "",
    val commission: Double? = 0.0,
    val claimType: Int?=0,
    val commissionVat: Double? = 0.0,
    val finalCommission: Double? = 0.0,
    val maxAmountAllowed: Double? = 0.0,
    val minAmountAllowed: Double? = 0.0,
    val isPrecentage: Boolean? = false,
    val isAvailable: Boolean = false,
    var isSelected: Boolean = false
) : Parcelable {


    @JvmName("getFinalCommission1")
    fun getFinalCommission() = finalCommission
    fun getMinTransaction() = minAmountAllowed
    fun getMaxTransaction() = maxAmountAllowed

    fun getTypeTips(context: Context): String =
        if (isPrecentage == true){
            String.format(
                context.getString(R.string.transaction_fee),
                getFinalCommission().toString().plus(" ").plus("%"))
        }else {
            String.format(
                context.getString(R.string.transaction_fee),
                getFinalCommission().toString()).plus(" ").plus(context.getString(BaseStrings.sar))
        }


    @SuppressLint("UseCompatLoadingForDrawables")
    fun getBankImage(context: Context) = if (ClaimType.NCBBank.value == claimType) context.getDrawable(R.drawable.bank) else
        context.getDrawable(R.drawable.ic_stc_withdraw)

    fun getBankName(context: Context): String =
        if (ClaimType.NCBBank.value == claimType) context.getString(R.string.bank_account) else name
}