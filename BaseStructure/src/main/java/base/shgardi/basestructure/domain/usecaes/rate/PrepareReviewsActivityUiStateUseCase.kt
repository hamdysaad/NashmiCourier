package base.shgardi.basestructure.domain.usecaes.rate

import androidx.paging.cachedIn
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.presentation.reviews.UserReviewsUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PrepareReviewsActivityUiStateUseCase @Inject constructor(
    private val getReviewsListUseCase: GetReviewsListUseCase,
    private val userRatingUseCase: GetUserRatingUseCase,
    private val profilePref: ProfilePref,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(scope: CoroutineScope): Flow<UserReviewsUiState> {

        return withContext(dispatcher) {
            val userInfo = async { profilePref.getUserInfo() }
            val userRate = async { userRatingUseCase.invoke() }

            getReviewsListUseCase.invoke().cachedIn(scope).map {
                val user = userInfo.await()
                UserReviewsUiState(
                    userInfo = UserReviewsUiState.UserUiState(
                        name = user.name ?: "",
                        phoneNumber = user.phoneNumber ?: "",
                        image = imageIdentityURL.plus(user.profilePictureUrl),
                        rate = userRate.await()
                    ),
                    reviews = it
                )
            }

        }
    }

}