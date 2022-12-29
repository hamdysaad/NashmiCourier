package base.shgardi.basestructure.data_layer.repositories.rate

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.request.RateOrderRequest
import base.shgardi.basestructure.data_layer.models.response.rate.LastUnratedOrderResponse
import base.shgardi.basestructure.domain.models.MappedRatingTags

interface OrderRateRepository {

    suspend fun getRateTags(): Resource<MappedRatingTags>
    suspend fun rateOrder(rateOrderRequest: RateOrderRequest): Resource<Boolean>

    suspend fun getLastUnratedOrder(): Resource<LastUnratedOrderResponse.Response?>
}