package shgardi.finance.wallet.data.dto

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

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
    val isAvailable: Boolean = false
) :Parcelable {
    fun getFinalCommission() = finalCommission
    fun getMinTransaction() = minAmountAllowed
    fun getMaxTransaction() = maxAmountAllowed
}