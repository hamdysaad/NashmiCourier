package base.shgardi.basestructure.domain.usecaes.rate

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.utiles.DateUtils
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.datasource.reviews.RemoteReviewsPainDataSource
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.presentation.reviews.UserReviewsUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import javax.inject.Inject

class GetReviewsListUseCase @Inject constructor(
    private val reviewsPainDataSource: RemoteReviewsPainDataSource,
    private val profilePref: ProfilePref,
   @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    init {
        reviewsPainDataSource.setPagingConfiguration(
            HashMap<String, Any>()
                .apply {
                    put("RatedUserId", profilePref.getUserInfo().id ?: "")
                })
    }

    suspend operator fun invoke(): Flow<PagingData<UserReviewsUiState.ReviewUiState>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { reviewsPainDataSource.getPagingSource() }
        ).flow.mapLatest { page ->
            page.map { item ->
                with(item) {
                    UserReviewsUiState.ReviewUiState(
                        orderId = orderId,
                        reviewerName = raterName,
                        reviewerImage = getImage(raterProfilePicImageUrl),
                        rate = ratedValue,
                        comment = comments ?: "",
                        dateTime = getTimeAndDateString(createDate),
                        tagsList = tags.map { it.tag }
                    )
                }
            }
        }.flowOn(dispatcher)
    }


    private fun getTimeAndDateString(dateTime: String): String {
        return DateUtils.convertDate(
            date = dateTime,
            fromFormat = DateUtils.simpleDateFormat(DateUtils.SERVER_FORMAT),
            toFormat = DateUtils.simpleDateFormat("hh:mm aa  d/M/yyyy")
        )
    }

    private fun getImage(reviewerImage: String?): String {
        return imageIdentityURL.plus(reviewerImage)
    }


}