package base.shgardi.basestructure.data_layer.repositories.reviews

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.datasource.reviews.ReviewsDataSource
import base.shgardi.basestructure.data_layer.models.response.rate.UserRateResponse
import base.shgardi.basestructure.data_layer.models.response.rate.UserReviewsResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class ReviewsRepositoryImpl(
    private val remoteDataSource: ReviewsDataSource,
    private val dispatcher: CoroutineDispatcher
) : ReviewsRepository {

    override suspend fun getReviewsList(map: Map<String, Any>): Resource<UserReviewsResponse?> {
        return withContext(dispatcher) {
            remoteDataSource.getUserReviews(map)
        }
    }


    override suspend fun getUserRate(userId: String): Resource<UserRateResponse?> {
        return withContext(dispatcher) {
            remoteDataSource.getUserRate(userId)
        }
    }

}