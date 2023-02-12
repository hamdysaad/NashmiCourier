package shgardi.finance.wallet.domain.models.responses

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
class CreateBankAccountRequest(
    @SerializedName("name")
    @Expose
    var name: String? = null,

    @SerializedName("bankName")
    @Expose
    var bankName: String? = null,

    @SerializedName("currencyId")
    @Expose
    var currencyId: String? = null,

    @SerializedName("number")
    @Expose
    var number: String? = null,

    @SerializedName("iban")
    @Expose
    var iban: String? = null,

    @SerializedName("bankId")
    @Expose
    var bankId: String? = null
) : Parcelable