package base.shgardi.basestructure.data.identity.models.responses

import android.os.Parcelable
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable


class DonationPartnersResponse(
    @SerializedName("response")
    var response: List<DonationPartnerApiModel>? = listOf(),
) : AppBaseResponse()


@Parcelize
class DonationPartnerApiModel(
    var description: String? = "",
    var logoUrl: String? = "",
    var partnerId: String? = "",
    var name: String? = ""
) : Serializable, Parcelable