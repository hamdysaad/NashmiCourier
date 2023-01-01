package base.shgardi.basestructure.data.service.requests

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class ChargeWalletWithCodeRequest(
        @SerializedName("walletCode") val code: String
) : Parcelable