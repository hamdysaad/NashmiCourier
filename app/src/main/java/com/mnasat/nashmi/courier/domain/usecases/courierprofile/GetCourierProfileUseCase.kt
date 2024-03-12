package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.mnasat.nashmi.courier.presentation.courierprofile.CourierProfileUiState
import com.shgardi.auth.data.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetCourierProfileUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val getDriverAreaUseCase: GetDriverCityAreaUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {


    suspend operator fun invoke(refresh: Boolean): Flow<CourierProfileUiState> {
        val city = withContext(dispatcher) { async { getDriverAreaUseCase.invoke() } }
        return authenticationRepository.getUserProfile(refresh).map { user ->
            CourierProfileUiState(
                user = CourierProfileUiState.UserUiState(
                    name = user.name ?: "",
                    phoneNumber = user.phoneNumber ?: "",
                    profilePictureUrl = user.profilePictureUrl?.let { imageName ->
                        imageIdentityURL.plus(
                            imageName
                        )
                    },
                    email = user.email ?: "",
                    nationalId = user.nationalId ?: "",
                    licenceNumber = user.licenseNumber ?: "",
                    gender = user.gender ?: "",
                    isEmailConfirmed = user.emailConfirmed,
                    vehiclePictureUrl = user.vehicleRegistrationImageURL,
                    vehicleTypeId =user.vehicleTypeId
                ),
                area = city.await().let { cityArea ->
                    CourierProfileUiState.CityAreaUiState(
                        city = cityArea.city ?: "",
                        area = cityArea.area ?: ""
                    )
                }
            )
        }.flowOn(dispatcher)

    }
}