package base.shgardi.basestructure.data_layer.repositories.reviews

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.rate.UserRateResponse
import base.shgardi.basestructure.data_layer.models.response.rate.UserReviewsResponse

interface ReviewsRepository {

    suspend fun getReviewsList(map: Map<String, Any>): Resource<UserReviewsResponse?>

    suspend fun getUserRate(userId: String): Resource<UserRateResponse?>
}