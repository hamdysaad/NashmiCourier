package base.shgardi.basestructure.data.identity.datasources.user

import base.shgardi.basestructure.app_base.RefreshTokenModel
import base.shgardi.basestructure.data.identity.models.requests.*
import base.shgardi.basestructure.data.identity.models.responses.*
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.CourierCompleteProfileResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.ValidateNationIdResponse
import base.shgardi.basestructure.data_layer.Resource
import okhttp3.MultipartBody

interface UserDataSource {

    suspend fun login(loginRequest: LoginRequest): Resource<LoginResponse?>

    suspend fun loginWithPassword(request: LoginWithPasswordRequest): Resource<LoginWithPasswordResponse?>

    suspend fun getUserProfile(): Resource<UserProfileResponse?>

    suspend fun createPassword(request: CreateUserPasswordRequest): Resource<CreateUserPasswordResponse?>

    suspend fun resetPassword(request: ResetPasswordRequest): Resource<ResetPasswordResponse?>

    suspend fun completeProfile(request: CompleteProfileRequest): Resource<CompleteProfileResponse?>

    suspend fun validateNationalId(
        nationalId: String,
        userType: Int
    ): Resource<ValidateNationIdResponse?>

    suspend fun completeCourierProfile(request: MultipartBody): Resource<CourierCompleteProfileResponse?>

    suspend fun changePhoneNumber(request: ChangePhoneNumberRequest): Resource<ChangePhoneNumberResponse?>

    suspend fun changePassword(request: ChangePasswordRequest): Resource<ChangePasswordResponse?>

    suspend fun refreshToken(model: RefreshTokenModel): Resource<RefreshTokenResponse?>

    suspend fun checkSession(request: CheckSessionRequest): Resource<CheckSessionResponse?>

    suspend fun getUserStatus(): Resource<UserStatusResponse?>

    suspend fun logout()

    suspend fun changeServerLanguage(request: LanguageRequest): Resource<LanguageResponse?>

    /**
     * This is for persons of type user Only
     */
    suspend fun updateUserProfile(request: UpdateUserProfileRequest): Resource<UpdateUserProfileResponse?>

}