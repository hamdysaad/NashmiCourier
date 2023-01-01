package base.shgardi.basestructure.data.identity.datasources.user

import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.RefreshTokenModel
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.app_base.data.identity.IdentityApiServices
import base.shgardi.basestructure.data.identity.Encryptor
import base.shgardi.basestructure.data.identity.models.requests.*
import base.shgardi.basestructure.data.identity.models.responses.*
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.CourierCompleteProfileResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.ValidateNationIdResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import retrofit2.HttpException

class UserDataSourceImpl(
    private val identityApiServices: IdentityApiServices,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserDataSource {

    override suspend fun login(loginRequest: LoginRequest): Resource<LoginResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.login(
                    loginRequest.copy(
                        phoneNumber = Encryptor.encryptPhoneNumber(
                            loginRequest.phoneNumber
                        )
                    )
                )
            }.run()
        }
    }


    override suspend fun loginWithPassword(request: LoginWithPasswordRequest): Resource<LoginWithPasswordResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.loginWithPasswordAsync(
                    request.copy(
                        password = Encryptor.encryptPhoneNumber(request.password ?: ""),
                        phoneNumber = Encryptor.encryptPhoneNumber(request.phoneNumber ?: "")
                    )
                )
            }.run()
        }
    }


    override suspend fun getUserProfile(): Resource<UserProfileResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.getUserProfile()
            }.run()
        }
    }


    override suspend fun createPassword(request: CreateUserPasswordRequest): Resource<CreateUserPasswordResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.setUserPassword(request)
            }.run()
        }
    }

    override suspend fun changePassword(request: ChangePasswordRequest): Resource<ChangePasswordResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.changePassword(request)
            }.run()
        }
    }

    override suspend fun resetPassword(request: ResetPasswordRequest): Resource<ResetPasswordResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.resetPassword(request)
            }.run()
        }
    }

    override suspend fun completeProfile(request: CompleteProfileRequest): Resource<CompleteProfileResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.completeUserProfile(request)
            }.run()
        }
    }

    override suspend fun validateNationalId(
        nationalId: String,
        userType: Int
    ): Resource<ValidateNationIdResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.validateNationalID(nationalId, userType)
            }.run()
        }
    }

    override suspend fun completeCourierProfile(request: MultipartBody): Resource<CourierCompleteProfileResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf { identityApiServices.completeProfileDriverAsync(request) }.run()
        }
    }

    override suspend fun changePhoneNumber(request: ChangePhoneNumberRequest): Resource<ChangePhoneNumberResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.changePhoneNumberAsync(request)
            }.run()
        }
    }


    override suspend fun refreshToken(model: RefreshTokenModel): Resource<RefreshTokenResponse?> {
        return remoteDataLayerOf {
            identityApiServices.refreshTokenSuspend(model)
        }.addOnError {
            if (it is HttpException) {
                when (it.code()) {
                    400 -> Resource.error(R.string.anErrorOccured)
                    else -> Resource.success(null)
                }
            } else
                Resource.error(R.string.anErrorOccured)
        }.run()
    }

    override suspend fun checkSession(request: CheckSessionRequest): Resource<CheckSessionResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.checkSessionAsync(request)
            }.run()
        }
    }

    override suspend fun getUserStatus(): Resource<UserStatusResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf { identityApiServices.getUserStatus() }.run()
        }
    }

    override suspend fun logout() {
        try {
            identityApiServices.logout()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    override suspend fun changeServerLanguage(request: LanguageRequest): Resource<LanguageResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.changeLanguageAsync(request)
            }.run()
        }
    }

    override suspend fun updateUserProfile(request: UpdateUserProfileRequest): Resource<UpdateUserProfileResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.updateUserProfile(request)
            }.run()
        }
    }

}