package base.shgardi.basestructure.data_layer.datasource.reviews

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.datasource.AbstractPagingSource
import base.shgardi.basestructure.data_layer.models.response.rate.ReviewItemEntity
import base.shgardi.basestructure.data_layer.repositories.reviews.ReviewsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RemoteReviewsPainDataSource @Inject constructor(
    private val repository: ReviewsRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
): AbstractPagingSource<ReviewItemEntity>() {

    private var mMap = HashMap<String,Any>()
    private var canGoNext = false

    override suspend fun fetchData(pageIndex: Int, pageSize: Int): List<ReviewItemEntity> {
       return withContext(dispatcher){
           mMap["PageIndex"] = pageIndex
           mMap["PageSize"] = pageSize
           canGoNext = false
           repository.getReviewsList(mMap).let {
                when(it.status){
                    Status.SUCCESS->{
                        it.data?.response?.let { response->
                            canGoNext = response.hasNextPage
                            response.items?: emptyList()
                        }?: emptyList()
                    }
                    Status.ERROR -> throw Exception(it.message)
                    else -> throw Exception()
                }
            }
        }
    }

    override fun hasNextPages(): Boolean {
        return canGoNext
    }

    fun setPagingConfiguration(map: HashMap<String, Any>){
        mMap = map
    }

}