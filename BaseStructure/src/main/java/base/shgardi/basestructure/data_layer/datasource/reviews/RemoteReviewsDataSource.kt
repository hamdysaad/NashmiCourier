package base.shgardi.basestructure.data_layer.datasource.reviews

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.rate.UserRateResponse
import base.shgardi.basestructure.data_layer.models.response.rate.UserReviewsResponse
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class RemoteReviewsDataSource(
    private val api: BaseApiService,
    private val dispatcher: CoroutineDispatcher
) : ReviewsDataSource {


    override suspend fun getUserReviews(map: Map<String, Any>): Resource<UserReviewsResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getUserReviews(map)
            }.run()
        }
    }



    override suspend fun getUserRate(userId: String): Resource<UserRateResponse?>{
        return withContext(dispatcher){
            remoteDataLayerOf {
                api.getUserRate(userId)
            }.run()
        }
    }
}