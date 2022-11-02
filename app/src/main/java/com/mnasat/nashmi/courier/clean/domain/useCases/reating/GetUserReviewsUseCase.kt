package com.mnasat.nashmi.courier.clean.domain.useCases.reating

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.AbstractPagingSource
import com.mnasat.nashmi.courier.domain.models.responses.GetUserReviewsResponse
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserReviewsUseCase  @Inject constructor(private val apiServices: ApiServices) {

    fun getAllReviews(userId: String): Flow<PagingData<GetUserReviewsResponse.ReviewItemEntity>> {
        return Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<GetUserReviewsResponse.ReviewItemEntity>() {

                    override val startPageIndex: Int
                        get() = 1

                    override suspend fun fetchData(
                        PageIndex: Int,
                        PageSize: Int
                    ): List<GetUserReviewsResponse.ReviewItemEntity> {
                        val response =
                            apiServices.getUserReviewsAsync(PageIndex, PageSize, userId).await()
                        if (response.body()?.response?.items != null) nextPage = false
                        return response.body()?.response?.items!!
                    }

                    override fun hasNextPages(): Boolean {
                        return nextPage
                    }
                }.getPagingSource()
            }
        ).flow
    }
}