package shgardi.finance.wallet.domain.models

import android.os.Parcelable
import androidx.databinding.ObservableField
import kotlinx.android.parcel.Parcelize

@Parcelize
class BankAccountModel(
        var bank: BankModel? = BankModel(),
        var bankId: String = "",
        var bankName: String? = "",
        var currency: Currency? = Currency(),
        var currencyId: String? = "",
        var currencyName: String? = "",
        var iban: String? = "",
        var id: String = "",
        var isActive: Boolean? = false,
        var isPrimary: ObservableField<Boolean> = ObservableField(false),
        var name: String? = "",
        var number: String? = "",
        var bankLogoUrl: String? = null,
        var commissionApplied: Boolean? = false
) : Parcelable