package shgardi.finance.wallet.presentation.withdraw

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Currency(
    var id: String = "",
    var isActivee: Boolean = false,
    var name: String = ""
): Parcelable