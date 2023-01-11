package base.shgardi.basestructure.data_layer.datasource.rate

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.request.RateOrderRequest
import base.shgardi.basestructure.data_layer.models.response.rate.LastUnratedOrderResponse
import base.shgardi.basestructure.data_layer.models.response.rate.RateTagsResponse

interface OrderRateDataSource {

    suspend fun getRateTags(): Resource<RateTagsResponse?>
    suspend fun rateOrder(rateOrderRequest: RateOrderRequest): Resource<AppBaseResponse?>
    suspend fun getLastUnratedOrder(): Resource<LastUnratedOrderResponse?>
}