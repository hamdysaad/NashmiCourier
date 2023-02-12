package shgardi.finance.wallet.domain.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class Bank(
    var id: String? = "",
    var name: String? = ""
):Parcelable