package shgardi.finance.wallet.data.dto

import android.annotation.SuppressLint
import android.content.Context
import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize
import shgardi.finance.wallet.R
import shgardi.finance.wallet.presentation.withdraw.bankaccount.ClaimType

@Keep
@Parcelize
data class ClaimResponse(
    val name: String = "",
    val id: String? = "",
    private val commission: Double? = 0.0,
    private val commissionVat: Double? = 0.0,
    private val finalCommission: Double? = 0.0,
    private val maxAmountAllowed: Double? = 0.0,
    private val minAmountAllowed: Double? = 0.0,
    val isAvailable: Boolean = false,
    val claimType: Int = 0
) :Parcelable {
    fun getFinalCommission() = finalCommission
    fun getMinTransaction() = minAmountAllowed
    fun getMaxTransaction() = maxAmountAllowed
    fun getTypeTips(context: Context): String =
        if (ClaimType.NCBBank.value == claimType) context.getString(R.string.no_transaction_fee) else String.format(
            context?.getString(R.string.transaction_fee).orEmpty(),
           getFinalCommission()?.toString()?.plus("%"))

    @SuppressLint("UseCompatLoadingForDrawables")
    fun getBankImage(context: Context) = if (ClaimType.NCBBank.value == claimType) context.getDrawable(R.drawable.bank_withdraw) else
        context.getDrawable(R.drawable.ic_stc_withdraw)
}