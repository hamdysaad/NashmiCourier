package base.shgardi.basestructure.data_layer.datasource.rate

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.request.RateOrderRequest
import base.shgardi.basestructure.data_layer.models.response.rate.LastUnratedOrderResponse
import base.shgardi.basestructure.data_layer.models.response.rate.RateOrderResponse
import base.shgardi.basestructure.data_layer.models.response.rate.RateTagsResponse
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class RemoteOrderRateDataSource(
    private val api: BaseApiService,
    private val dispatcher: CoroutineDispatcher
) : OrderRateDataSource {

    override suspend fun getRateTags(): Resource<RateTagsResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getRatingTags()
            }.run()
        }
    }

    override suspend fun rateOrder(rateOrderRequest: RateOrderRequest): Resource<RateOrderResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.rateOrder(rateOrderRequest)
            }.run()
        }
    }


    override suspend fun getLastUnratedOrder(): Resource<LastUnratedOrderResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getLastUnratedOrder()
            }.run()
        }
    }
}