package base.shgardi.basestructure.data.identity.models.responses.courierrelated

import android.os.Parcelable
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import kotlinx.parcelize.Parcelize


class RegionsResponse(
    var response: List<Region>?,
) : AppBaseResponse()

@Parcelize
data class Region(
    var cities: List<City>?,
    var id: Int,
    var name: String?,
): Parcelable

@Parcelize
data class City(
    var id: Int,
    var name: String?
): Parcelable