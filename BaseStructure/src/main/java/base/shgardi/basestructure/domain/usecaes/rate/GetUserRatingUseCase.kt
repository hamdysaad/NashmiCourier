package base.shgardi.basestructure.domain.usecaes.rate

import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.repositories.reviews.ReviewsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetUserRatingUseCase @Inject constructor(
    private val ratingRepository: ReviewsRepository,
    private val profilePref: ProfilePref,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Float {
        return withContext(dispatcher) {
            profilePref.getUserInfo().id?.let { userId ->
                ratingRepository.getUserRate(userId).data?.response?.calculatedRate ?: 5F
            } ?: 5F
        }
    }
}