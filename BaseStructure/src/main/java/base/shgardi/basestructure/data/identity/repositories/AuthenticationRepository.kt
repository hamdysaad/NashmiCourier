package base.shgardi.basestructure.data.identity.repositories

import base.shgardi.basestructure.app_base.RefreshTokenModel
import base.shgardi.basestructure.app_base.auth.AuthData
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.LoginResult
import base.shgardi.basestructure.data.identity.models.requests.CourierCompleteProfileRequest
import base.shgardi.basestructure.data.identity.models.responses.*
import base.shgardi.basestructure.data.identity.models.responses.PreForgetPassResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.CourierCompleteProfileResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.ValidateNationIdResponse
import base.shgardi.basestructure.data.identity.models.responses.VerifyEmailLaterResponse
import base.shgardi.basestructure.data.identity.models.responses.VerifyEmailResponse
import base.shgardi.basestructure.presentation.authentication.completeprofile.user.UserCompleteProfileModel
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerificationInfo
import kotlinx.coroutines.flow.Flow

interface AuthenticationRepository {

    suspend fun verifySMSCode(
        code: String,
        info: VerificationInfo
    ): Resource<Boolean>


    suspend fun resendVerificationCodeSMS(
        info: VerificationInfo
    ): Resource<ResendSMSSuccessResponse>

    suspend fun login(info: VerificationInfo): Resource<LoginResult>

    suspend fun verifyAccount(phoneNumber: String, userType: Int): Resource<VerifyAccountResponse>

    suspend fun createPassword(pass: String): Resource<CreateUserPasswordResponse?>

    suspend fun resetPassword(pass: String): Resource<Boolean>

    suspend fun loginWithPassword(
        phoneNumber: String,
        password: String,
        userType: Int
    ): Resource<Unit>

    suspend fun preForgetPassword(
        phoneNumber: String,
        userType: Int
    ): Resource<PreForgetPassResponse.Response>

    suspend fun sendVerifyEmail(email: String): Resource<SendVerificationEmailResponse>

    suspend fun verifyEmailCode(code: String): Resource<VerifyEmailResponse>

    suspend fun verifyEmailLater(): Resource<VerifyEmailLaterResponse>

    suspend fun getUserProfile(refresh: Boolean): Flow<User>

    suspend fun getLocaleUserProfileAsync(): User

    suspend fun updateLocaleUserProfile(user: User)

    suspend fun validationNationalId(
        nationalId: String,
        userType: Int
    ): Resource<ValidateNationIdResponse.Response>

    suspend fun createCourierProfile(request: CourierCompleteProfileRequest): Resource<CourierCompleteProfileResponse>

    suspend fun createProfile(completeProfileRequest: UserCompleteProfileModel): Resource<CompleteProfileResponse?>

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Resource<ChangePasswordResponse?>

    suspend fun verifyPhoneNumber(phoneNumber: String): Resource<VerifyPhoneNumberResponse.Response>
    suspend fun changePhoneNumber(newPhoneNumber: String, userType: Int): Resource<Boolean>

    suspend fun refreshToken(model: RefreshTokenModel): Resource<AuthData?>

    suspend fun checkUserSession(): Resource<CheckSessionResponse.Response>

    suspend fun getUserStatus(): Resource<UserStatusResponse.Response>

    suspend fun logout(triggerLogoutAPI: Boolean = false)

    suspend fun changeServerLanguage(lang: String): Resource<Unit>

    suspend fun updateUserProfile(
        name: String,
        gender: String,
        image: String?
    ): Resource<Unit>

}