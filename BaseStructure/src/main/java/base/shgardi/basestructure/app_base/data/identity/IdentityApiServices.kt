package base.shgardi.basestructure.app_base.data.identity

import base.shgardi.basestructure.app_base.RefreshTokenModel
import base.shgardi.basestructure.app_base.data.ApiUrls
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data.identity.models.requests.*
import base.shgardi.basestructure.data.identity.models.responses.*
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.CourierCompleteProfileResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.ValidateNationIdResponse
import base.shgardi.basestructure.notify_func.testNotificationsFragment.model.TestNotificationModel
import io.reactivex.Single
import kotlinx.coroutines.Deferred
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface IdentityApiServices {

    @POST(V3P2_FORGET_USER_PASSWORD)
    suspend fun resetPassword(@Body request: ResetPasswordRequest): ResetPasswordResponse

    @POST(V3P2_LOGOUT)
    suspend fun logout()

    @POST(V3P2_CHANGE_PASSWORD)
    suspend fun changePassword(@Body request: ChangePasswordRequest): ChangePasswordResponse

    @POST(V3P2_SET_USER_PASSWORD)
    suspend fun setUserPassword(@Body request: CreateUserPasswordRequest): CreateUserPasswordResponse

    @POST(V3P2_CHECK_SESSION)
    suspend fun checkSessionAsync(@Body request: CheckSessionRequest): CheckSessionResponse

    @GET(V3P2_GET_USER_ACTIVATION)
    suspend fun getUserStatus(): UserStatusResponse

    @POST(V3P2_LOGIN)
    suspend fun login(@Body loginRequest: LoginRequest): LoginResponse

    @POST(V3P2_CHANGE_PHONE_NUMBER)
    suspend fun changePhoneNumberAsync(@Body request: ChangePhoneNumberRequest): ChangePhoneNumberResponse

    @POST(V3P2_PRE_FORGET_PASSWORD)
    suspend fun preForgetPassword(@Body request: PreForgetPasswordRequest): PreForgetPassResponse

    @POST(V3P2_VERIFY_SMS)
    suspend fun verifySMSCode(@Body request: VerifySmsCodeRequest): VerifySMSCodeResponse

    @POST(V3P2_USER_PROFILE)
    suspend fun completeUserProfile(@Body request: CompleteProfileRequest): CompleteProfileResponse

    @GET(V3P2_USER_PROFILE)
    suspend fun getUserProfile(): UserProfileResponse

    @POST(V3P2_VERIFY_PHONE_NUMBER)
    suspend fun verifyPhoneNumber(@Body request: VerifyPhoneNumberRequest): VerifyPhoneNumberResponse

    @POST(V3P2_LOGIN_WITH_PASSWORD)
    suspend fun loginWithPasswordAsync(@Body request: LoginWithPasswordRequest): LoginWithPasswordResponse

    @POST(V3P2_VERIFY_ACCOUNT)
    suspend fun verifyAccount(@Body request: VerifyAccountRequest): VerifyAccountResponse

    @POST(V3P2_RETRY_SMS)
    suspend fun resendVerificationSMS(@Body request: RetrySmsCodeRequest): ResendSMSResponse

    @POST(V3P2_REFRESH_TOKEN)
    suspend fun refreshTokenSuspend(@Body refreshToken: RefreshTokenModel): RefreshTokenResponse?

    @Deprecated("Use getDonationPartnersAsync")
    @GET(V3P2_DONATION_PARTNER)
    fun getDonationPartners(): Deferred<Response<DonationPartnersResponse>>

    @GET(V3P2_DONATION_PARTNER)
    suspend fun getDonationPartnersAsync(): DonationPartnersResponse

    @Deprecated("Use changeLanguageAsync")
    @POST(V3P2_CHANGE_LANGUAGE)
    fun changeLanguage(@Body request: LanguageRequest): Single<LanguageResponse>

    @POST(V3P2_CHANGE_LANGUAGE)
    suspend fun changeLanguageAsync(@Body request: LanguageRequest): LanguageResponse

    @PUT(V3P2_USER_PROFILE)
    suspend fun updateUserProfile(@Body request: UpdateUserProfileRequest): UpdateUserProfileResponse


    @POST(V3P2_SEND_EMAIL)
    suspend fun sendVerificationEmail(@Body request: SendVerificationEmailRequest): SendVerificationEmailResponse

    @POST(V3P2_VERIFY_EMAIL)
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): VerifyEmailResponse

    @POST(V3P2_VERIFY_LATER)
    suspend fun verifyLater(): VerifyEmailLaterResponse


    @GET(V3P2_VALIDATE_NATIONAL_ID)
    suspend fun validateNationalID(
        @Query("NationalId") NationalId: String,
        @Query("UserTypeId") UserTypeId: Int
    ): ValidateNationIdResponse

    @POST(V3P2_UPDATE_NOTIFICATION_TOKEN)
    suspend fun updateNotificationToken(@Body testNotificationModel: TestNotificationModel): AppBaseResponse


    @Headers("Accept: multipart/form-data")
    @POST(V3P2_COMPLETE_COURIER_PROFILE)
    suspend fun completeProfileDriverAsync(@Body files: RequestBody?): CourierCompleteProfileResponse


    companion object {

        const val SHGARDI_KEY_HEADER_TAG = "ShgardiKey"
        const val SHGARDI_KEY_VALUE = "rAy9UhMUw6Y="

        private const val V3P2_FORGET_USER_PASSWORD = "identity/api/3.2/Account/profile/ForgetUserPassword"
        private const val V3P2_LOGOUT = "identity/api/3.2/Account/Logout"
        private const val V3P2_CHANGE_PASSWORD = "identity/api/3.2/Account/profile/ChangeUserPassword"
        private const val V3P2_SET_USER_PASSWORD = "identity/api/3.2/Account/profile/SetUserPassword"
        private const val V3P2_CHECK_SESSION = "/identity/api/3.2/Account/CheckSession"
        private const val V3P2_GET_USER_ACTIVATION = "/identity/api/3.2/Account/GetUserActivationStatus"
        private const val V3P2_LOGIN = "identity/api/3.2/Account/login"
        private const val V3P2_CHANGE_PHONE_NUMBER = "identity/api/3.2/Account/changePhoneNumber"
        private const val V3P2_PRE_FORGET_PASSWORD = "identity/api/3.2/Account/PreForgetPassword"
        private const val V3P2_VERIFY_SMS = "identity/api/3.2/Account/VerifySMSCode"
        private const val V3P2_USER_PROFILE = "identity/api/3.2/Account/profile"
        private const val V3P2_VERIFY_PHONE_NUMBER = "identity/api/3.2/Account/VerifyPhoneNumber"
        private const val V3P2_LOGIN_WITH_PASSWORD = "identity/api/3.2/Account/LoginWithPassword"
        private const val V3P2_VERIFY_ACCOUNT = "identity/api/3.2/Account/VerifyAccount"
        private const val V3P2_RETRY_SMS = "identity/api/3.2/Account/RetrySMSCode"
        private const val V3P2_REFRESH_TOKEN = "identity/api/3.2/Account/RefreshToken"

        private const val V3P2_DONATION_PARTNER = "identity/api/3.2/Account/DonationPartners"
        private const val V3P2_CHANGE_LANGUAGE = "/identity/api/3.2/Account/Language"

        private const val V3P2_SEND_EMAIL = "identity/api/3.2/EmailVerification/SendVerifyEmail"
        private const val V3P2_VERIFY_EMAIL = "identity/api/3.2/EmailVerification/VerifyEmail"
        private const val V3P2_VERIFY_LATER = "identity/api/3.2/EmailVerification/VerifyLater"

        private const val V3P2_VALIDATE_NATIONAL_ID = "identity/api/3.2/Account/profile/ValidateNationalID"
        private const val V3P2_COMPLETE_COURIER_PROFILE = "identity/api/3.2/Account/driver/CompleteDriverProfile"

        private const val V3P2_UPDATE_NOTIFICATION_TOKEN = "/identity/api/3.2/Account/UpdateNotificationToken"
    }
}