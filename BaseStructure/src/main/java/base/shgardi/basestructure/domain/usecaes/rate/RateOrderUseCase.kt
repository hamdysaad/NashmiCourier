package base.shgardi.basestructure.domain.usecaes.rate

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.request.RateOrderRequest
import base.shgardi.basestructure.data_layer.models.request.RatedUser
import base.shgardi.basestructure.data_layer.repositories.rate.OrderRateRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class RateOrderUseCase @Inject constructor(
    private val rateRepository: OrderRateRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(
        orderId: String,
        ratedUser: List<RatedUser>
    ): Flow<Resource<Boolean>> {
        return flowOf(
            rateRepository.rateOrder(
                RateOrderRequest(
                    orderId = orderId,
                    ratedUsers = ratedUser
                )
            )
        ).flowOn(dispatcher)
    }

}