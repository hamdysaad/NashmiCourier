package shgardi.finance.wallet.domain.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import shgardi.finance.wallet.presentation.withdraw.Currency

@Parcelize
class BankItem(
    var bank: Bank? = Bank(),
    var bankId: String? = "",
    var bankName: String? = "",
    var currency: Currency? = Currency(),
    var currencyId: String? = "",
    var currencyName: String? = "",
    var iban: String? = "",
    var id: String? = "",
    var isActive: Boolean? = false,
    var isPrimary: Boolean? = false,
    var name: String? = "",
    var number: String? = "",
    var bankLogoUrl: String? =null
): Parcelable