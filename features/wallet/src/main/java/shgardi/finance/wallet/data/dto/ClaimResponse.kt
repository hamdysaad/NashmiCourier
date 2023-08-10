package shgardi.finance.wallet.data.dto

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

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
    val isAvailable: Boolean = false
) : Parcelable {
    // fun getFinalCommission() = finalCommission
    fun getMinTransaction() = minAmountAllowed
    fun getMaxTransaction() = maxAmountAllowed
    fun getIsPercentage() = isPrecentage
}