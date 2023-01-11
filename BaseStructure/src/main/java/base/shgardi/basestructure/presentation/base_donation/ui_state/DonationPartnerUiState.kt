package base.shgardi.basestructure.presentation.base_donation.ui_state

import android.content.Context
import android.os.Parcelable
import base.shgardi.basestructure.R
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class DonationPartnerUiState(
    var description: String? = "",
    var title: String? = "",
    var logoUrl: String? = "",
    var bannerUrl: String? = "",
    var coverUrl: String? = "",
    var partnerId: String? = "",
    var minAmount: Int? = 0,
    var maxAmount: Int? = 0,
    var name: String? = ""
) : Parcelable {
    fun getDonateCharityName(context: Context) =
        context.getString(R.string.donate_benna_title).plus(" ").plus(name)
}


data class DonationPartnerDto(
    @SerializedName("partnerId") var partnerId: String? = null,
    @SerializedName("title") var title: DonationItemLocalization? = DonationItemLocalization(),
    @SerializedName("description") var description: DonationItemLocalization? = DonationItemLocalization(),
    @SerializedName("name") var name: DonationItemLocalization? = DonationItemLocalization(),
    @SerializedName("logoUrl") var logoUrl: DonationItemLocalization? = DonationItemLocalization(),
    @SerializedName("bannerUrl") var bannerUrl: DonationItemLocalization? = DonationItemLocalization(),
    @SerializedName("coverUrl") var coverUrl: DonationItemLocalization? = DonationItemLocalization(),
    @SerializedName("minAmount") var minAmount: Int? = null,
    @SerializedName("maxAmount") var maxAmount: Int? = null
)

data class DonationItemLocalization(
    @SerializedName("ar") var ar: String? = null,
    @SerializedName("en") var en: String? = null
)




