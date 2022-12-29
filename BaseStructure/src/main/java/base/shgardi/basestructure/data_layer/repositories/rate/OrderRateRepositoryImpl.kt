package base.shgardi.basestructure.data_layer.repositories.rate

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.datasource.rate.OrderRateDataSource
import base.shgardi.basestructure.data_layer.models.request.RateOrderRequest
import base.shgardi.basestructure.data_layer.models.response.rate.LastUnratedOrderResponse
import base.shgardi.basestructure.domain.models.MappedRatingTags
import base.shgardi.basestructure.presentation.rate.RatingTypeEnum
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class OrderRateRepositoryImpl(
    private val remoteOrderRateDataSource: OrderRateDataSource,
    private val dispatcher: CoroutineDispatcher
) : OrderRateRepository {

    override suspend fun getRateTags(): Resource<MappedRatingTags> {
        return withContext(dispatcher) {
            remoteOrderRateDataSource.getRateTags().map {
                val map = (it?.response ?: emptyList()).let { list ->
                    list.groupBy { it.ratingType }
                }
                MappedRatingTags(
                    userRateCourier = map[RatingTypeEnum.USER_RATES_COURIER.value] ?: emptyList(),
                    userRateStore = map[RatingTypeEnum.USER_RATES_STORE.value] ?: emptyList(),
                    courierRateUser = map[RatingTypeEnum.COURIER_RATES_USER.value] ?: emptyList(),
                )
            }
        }
    }

    override suspend fun rateOrder(rateOrderRequest: RateOrderRequest): Resource<Boolean> {
        return withContext(dispatcher) {
            remoteOrderRateDataSource.rateOrder(rateOrderRequest).map { true }
        }
    }

    override suspend fun getLastUnratedOrder(): Resource<LastUnratedOrderResponse.Response?> {
        return withContext(dispatcher) {
            remoteOrderRateDataSource.getLastUnratedOrder().map {
                it?.response
            }
        }
    }
}
