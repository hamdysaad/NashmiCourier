package shgardi.finance.wallet.presentation.withdraw

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize

class BankModel(
    var id: String? = "",
    var name: String? = ""
) : Parcelable