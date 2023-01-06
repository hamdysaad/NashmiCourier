package base.shgardi.basestructure.domain.usecaes.rate

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.models.response.rate.RateTagsResponse
import base.shgardi.basestructure.data_layer.repositories.rate.OrderRateRepository
import base.shgardi.basestructure.domain.models.MappedRatingTags
import base.shgardi.basestructure.presentation.rate.RatingTypeEnum
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetRateTagsUseCase @Inject constructor(
    private val rateRepository: OrderRateRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    private var mappedRatingTags: MappedRatingTags? = null

    suspend operator fun invoke(
        ratingType: RatingTypeEnum,
        ratingValue: Int
    ): List<RateTagsResponse.RateTag> {

        if (mappedRatingTags == null)
            loadMappedRatingTags()

        return when (ratingType) {
            RatingTypeEnum.USER_RATES_COURIER -> mappedRatingTags!!.userRateCourier.filter { it.rateValue == ratingValue }
            RatingTypeEnum.USER_RATES_STORE -> mappedRatingTags!!.userRateStore.filter { it.rateValue == ratingValue }
            RatingTypeEnum.COURIER_RATES_USER -> mappedRatingTags!!.courierRateUser.filter { it.rateValue == ratingValue }
        }
    }

    private suspend fun loadMappedRatingTags() {
       withContext(dispatcher){
           val result = rateRepository.getRateTags()
           if (result.status == Status.SUCCESS && result.data != null)
               mappedRatingTags = result.data
           else throw Exception(result.message?: "Error occurred, please try again")
       }
    }

}
