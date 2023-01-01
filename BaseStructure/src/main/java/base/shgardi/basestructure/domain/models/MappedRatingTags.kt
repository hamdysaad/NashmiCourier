package base.shgardi.basestructure.domain.models

import base.shgardi.basestructure.data_layer.models.response.rate.RateTagsResponse

data class MappedRatingTags(
    val userRateCourier: List<RateTagsResponse.RateTag> = emptyList(),
    val userRateStore: List<RateTagsResponse.RateTag> = emptyList(),
    val courierRateUser: List<RateTagsResponse.RateTag> = emptyList()
)
