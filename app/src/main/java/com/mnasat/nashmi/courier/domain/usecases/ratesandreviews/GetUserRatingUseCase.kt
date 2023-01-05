package com.mnasat.nashmi.courier.domain.usecases.ratesandreviews

import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.repositories.reviews.ReviewsRepository
import com.mnasat.nashmi.courier.presentation.side_menu.UserRateUiState
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetUserRatingUseCase @Inject constructor(
    private val ratingRepository: ReviewsRepository,
    private val profilePref: ProfilePref,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {


    suspend operator fun invoke(): NetworkResource<UserRateUiState> {
        return withContext(dispatcher) {
            profilePref.getUserInfo().id?.let { userId ->
                ratingRepository.getUserRate(userId).map { response ->
                    response?.response?.let {
                        UserRateUiState(
                            commentsCount = it.totalComments ?: 0,
                            rate = it.calculatedRate ?: 0F
                        )
                    } ?: UserRateUiState()
                }
            } ?: NetworkResource.error("No user found")
        }
    }
}
