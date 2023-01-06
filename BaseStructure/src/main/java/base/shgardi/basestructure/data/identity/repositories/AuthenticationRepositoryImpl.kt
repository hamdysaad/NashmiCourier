package base.shgardi.basestructure.data.identity.repositories

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.RefreshTokenModel
import base.shgardi.basestructure.app_base.auth.AuthData
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data.identity.datasources.user.UserDataSource
import base.shgardi.basestructure.data.identity.datasources.verification.VerificationDataSource
import base.shgardi.basestructure.data.identity.models.LoginResult
import base.shgardi.basestructure.data.identity.models.requests.*
import base.shgardi.basestructure.data.identity.models.responses.*
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.CourierCompleteProfileResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.ValidateNationIdResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.presentation.authentication.completeprofile.user.UserCompleteProfileModel
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerificationInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import javax.inject.Inject
import kotlin.coroutines.suspendCoroutine


internal class AuthenticationRepositoryImpl @Inject constructor(
    private val serverDataSource: VerificationDataSource,//TODO to change the var name to verificationDataSource not server datasource
    private val userDataSource: UserDataSource,
    private val app: App, //TODO FCM need refactoring, We don't need to pass the App to pass the App here. best way is to make a datasource for providing FCM token.
    private val auth: ShgardiAuthenticate,
    private val profilePref: ProfilePref,//TODO to be refactored
    private val dispatcher: CoroutineDispatcher
) : AuthenticationRepository {

    override suspend fun verifySMSCode(
        code: String,
        info: VerificationInfo
    ): Resource<Boolean> {
        return withContext(dispatcher) {
            serverDataSource.verifySMSCode(code, info).map { true }
        }
    }

    override suspend fun resendVerificationCodeSMS(info: VerificationInfo): Resource<ResendSMSSuccessResponse> {
        return withContext(dispatcher) {
            serverDataSource.resendVerificationCodeSMS(info).map {
                ResendSMSSuccessResponse(isCodeSent = it?.response ?: false)
            }
        }
    }

    override suspend fun sendVerifyEmail(email: String): Resource<SendVerificationEmailResponse> {
        return withContext(dispatcher) {
            serverDataSource.sendVerifyEmail(SendVerificationEmailRequest(email)).map { it!! }
        }
    }

    override suspend fun verifyEmailCode(code: String): Resource<VerifyEmailResponse> {
        return withContext(dispatcher) {
            serverDataSource.verifyEmail(VerifyEmailRequest(code)).map {
                profilePref.setUserInfo(profilePref.getUserInfo().apply {
                    emailConfirmed = true
                    shouldShowVerifyEmailScreen = false
                })
                it!!
            }
        }
    }

    override suspend fun verifyEmailLater(): Resource<VerifyEmailLaterResponse> {
        return withContext(dispatcher) {
            serverDataSource.verifyLater().map { it!! }
        }
    }


    override suspend fun login(info: VerificationInfo): Resource<LoginResult> =
        withContext(dispatcher) {
            val request = LoginRequest(
                phoneNumber = info.phoneNumber,
                userType = info.userType,
                fcmToken = getFCMToken(),
                userVerificationId = info.verificationId
            )

            userDataSource.login(request).map {
                handleLoginResponse(info.phoneNumber, it!!.response)
                LoginResult(
                    isComplete = it.response.isComplete,
                    hasPassword = it.response.hasPassword
                )
            }
        }

    override suspend fun verifyAccount(
        phoneNumber: String,
        userType: Int
    ): Resource<VerifyAccountResponse> {
        return withContext(dispatcher) {
            serverDataSource.verifyAccount(phoneNumber, userType).map { it!! }
        }
    }

    override suspend fun createPassword(
        pass: String
    ): Resource<CreateUserPasswordResponse?> {
        return withContext(dispatcher) {
            userDataSource.createPassword(
                CreateUserPasswordRequest(
                    password = pass,
                    fcmToken = getFCMToken(),
                    newPassword = pass
                )
            ).map {

                it?.response?.let { response ->

                    updateAuthData(
                        accessToken = response.accessToken ?: "",
                        refreshToken = response.refreshToken ?: ""
                    )


                    profilePref.setUserInfo(
                        profilePref.getUserInfo().apply {
                            isComplete = response.isComplete
                            isActivated = response.isActivated
                            isSuspended = response.isSuspended
                            hasPassword = response.hasPassword
                        }
                    )

                }

                it!!
            }
        }
    }

    override suspend fun resetPassword(pass: String): Resource<Boolean> {
        return withContext(dispatcher) {
            userDataSource.resetPassword(
                ResetPasswordRequest(
                    newPassword = pass,
                    fcmToken = getFCMToken()
                )
            ).map {
                it?.response?.let { response ->
                    updateAuthData(
                        accessToken = response.accessToken,
                        refreshToken = response.refreshToken
                    )
                }
                true
            }
        }
    }

    override suspend fun loginWithPassword(
        phoneNumber: String,
        password: String,
        userType: Int
    ): Resource<Unit> {
        return withContext(dispatcher) {
            userDataSource.loginWithPassword(
                LoginWithPasswordRequest(
                    phoneNumber = phoneNumber,
                    password = password,
                    userType = userType,
                    fcmToken = getFCMToken()
                )
            ).map {
                it!!.response?.let { response ->
                    handleLoginWithPasswordResponse(phoneNumber, response)
                }
                Unit
            }
        }
    }

    override suspend fun preForgetPassword(
        phoneNumber: String,
        userType: Int
    ): Resource<PreForgetPassResponse.Response> {
        return withContext(dispatcher) {
            serverDataSource.preForgetPassword(phoneNumber, userType).map { it!!.response!! }
        }
    }

    override suspend fun createProfile(
        completeProfileRequest: UserCompleteProfileModel
    ): Resource<CompleteProfileResponse?> =
        withContext(dispatcher) {
            userDataSource.completeProfile(
                CompleteProfileRequest(
                    email = completeProfileRequest.email ?: "",
                    fullName = completeProfileRequest.fullName.trim() ?: "",
                    gender = completeProfileRequest.gender ?: "",
                    profileImage = completeProfileRequest.profileImage ?: ""
                )
            ).map {

                it!!.let { response ->

                    response.response?.let { innerResponse ->
                        updateAuthData(
                            accessToken = innerResponse.accessToken!!,
                            refreshToken = innerResponse.refreshToken!!
                        )
                    }

                    setUserInfo(profilePref.getUserInfo().apply {
                        email = completeProfileRequest.email
                        gender = completeProfileRequest.gender
                        name = completeProfileRequest.fullName.trim()
                        isComplete = true
                    })
                }
                it
            }

        }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Resource<ChangePasswordResponse?> {
        return withContext(dispatcher) {
            userDataSource.changePassword(
                ChangePasswordRequest(
                    currentPassword = currentPassword,
                    newPassword = newPassword,
                    confirmPassword = newPassword,
                    fcmToken = getFCMToken()
                )
            ).map {

                it!!.let { response ->

                    response.response?.let { innerResponse ->
                        updateAuthData(
                            accessToken = innerResponse.accessToken ?: "",
                            refreshToken = innerResponse.refreshToken ?: ""
                        )
                    }

                }
                it
            }
        }
    }


    private fun setUserInfo(user: User) {
        profilePref.setUserInfo(user)
    }

    private fun handleLoginResponse(
        updatedPhoneNumber: String,
        response: LoginResponse.Response
    ) {

        updateAuthData(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            isLoggedIn = false
        )

        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            isComplete = response.isComplete
            isActivated = response.isActivated
            isSuspended = response.isSuspended
            phoneNumber = updatedPhoneNumber

            id = response.userId

            emailConfirmed = response.emailConfirmed
            shouldShowVerifyEmailScreen = response.showConfirmation

        })
    }

    private fun handleLoginWithPasswordResponse(
        requestPhoneNumber: String,
        response: LoginWithPasswordBody
    ) {

        updateAuthData(
            accessToken = response.access_token ?: "",
            refreshToken = response.refreshToken ?: ""
        )

        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            phoneNumber = requestPhoneNumber

            isActivated = response.isActivated
            hasPassword = response.hasPassword
            isComplete = response.isComplete
            isSuspended = response.isSuspended
            isNewDriver = response.isNewDriver

            email = response.email
            name = response.fullName
            gender = response.gender
            id = response.userId

            licenseNumber = response.licenseNumber
            licenseNumberPicture = response.licenseNumberPicture

            nationalId = response.nationalId
            nationalIdImageUrl = response.nationalIdImageUrl
            natilonalityWithProfileImage = response.photoWithIdImageURL
            profilePictureUrl = response.profilePictureUrl
            profilePicturePath = response.profilePictureUrl
            vehicleRegistrationImageURL =
                response.vehicleRegistrationImageURL

            hasEnteredPassword = true

            emailConfirmed = response.emailConfirmed
            shouldShowVerifyEmailScreen = response.showConfirmation
        })
    }

    override suspend fun getLocaleUserProfileAsync(): User {
        return withContext(dispatcher) {
            val user = profilePref.getUserInfo()
            user
        }
    }

    override suspend fun updateLocaleUserProfile(user: User) {
        withContext(dispatcher) {
            profilePref.setUserInfo(user)
        }
    }

    override suspend fun getUserProfile(refresh: Boolean): Flow<User> {
        return flow {
            val user = profilePref.getUserInfo()
            emit(user)
            if (refresh) {
                userDataSource.getUserProfile().map {
                    it!!.response?.let { response ->
                        user.apply {
                            profilePictureUrl = response.profilePictureUrl
                            name = response.fullName
                            gender = response.genderKey
                            email = response.email
                            phoneNumber = response.phoneNumber

                            emailConfirmed = response.emailConfirmed
                            shouldShowVerifyEmailScreen = response.showConfimation

                            nationalIdImageUrl = response.nationalIdImageUrl
                            nationalId = response.nationalId
                            licenseNumber = response.licenseNumber
                            licenseNumberPicture = response.licenseNumberPicture
                            vehicleRegistrationImageURL = response.vehicleRegistrationImageURL
                            natilonalityWithProfileImage = response.photoWithIdImageURL

                        }
                        profilePref.setUserInfo(user)
                        emit(user)
                    }
                }
            }
        }.flowOn(dispatcher)
    }

    override suspend fun validationNationalId(
        nationalId: String,
        userType: Int
    ): Resource<ValidateNationIdResponse.Response> {
        return withContext(dispatcher) {
            userDataSource.validateNationalId(nationalId, userType).map { it!!.response }
        }
    }

    private suspend fun getFCMToken(): String {
        return suspendCoroutine {
            app.generateFcmTokenHandlingException { token ->
                it.resumeWith(Result.success(token ?: ""))
            }
        }
    }

    override suspend fun refreshToken(model: RefreshTokenModel): Resource<AuthData?> {
        return userDataSource.refreshToken(model).map {
            auth.saveAuthData(auth.getAuthData().apply {
                accessToken = it?.response?.accessToken
                refreshToken = it?.response?.refreshToken
            })
            auth.getAuthData()
        }
    }

    override suspend fun createCourierProfile(request: CourierCompleteProfileRequest): Resource<CourierCompleteProfileResponse> {
        return withContext(dispatcher) {

            val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
            val requestBody = builder.addFormDataPart("fullName", request.fullName ?: "")
                .addFormDataPart("email", request.email ?: "")
                .addFormDataPart("nationalId", request.nationalId ?: "")
                .addFormDataPart("email", request.email ?: "")
                .addFormDataPart("gender", request.gender ?: "")
                .addFormDataPart("areaId", request.areaId?.toString() ?: "")
                .addFormDataPart("cityId", request.cityId?.toString() ?: "")

                .addFormDataPart(
                    "licenceImage",
                    request.drivingLicenceImage?.name,
                    request.drivingLicenceImage!!.asRequestBody(MultipartBody.FORM)
                )

                .addFormDataPart(
                    "natilonalityWithProfileImage",
                    request.photoWithNationalIdImage?.name,
                    request.photoWithNationalIdImage!!.asRequestBody(MultipartBody.FORM)
                )

                .addFormDataPart(
                    "nationalityImage",
                    request.nationalityIdImage?.name,
                    request.nationalityIdImage!!.asRequestBody(MultipartBody.FORM)
                )

                .addFormDataPart(
                    "VehicleRegistration",
                    request.vehicleRegistrationImage?.name,
                    request.vehicleRegistrationImage!!.asRequestBody(MultipartBody.FORM)
                )
                .addFormDataPart(
                    "profileImage",
                    request.profileImage?.name,
                    request.profileImage!!.asRequestBody(MultipartBody.FORM)
                ).build()

            userDataSource.completeCourierProfile(requestBody).map {
                handleCourierCompleteProfile(it!!.response)
                it
            }
        }
    }

    private fun handleCourierCompleteProfile(
        response: CourierCompleteProfileResponse.Response
    ) {

        updateAuthData(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken
        )

        val mUser = profilePref.getUserInfo().apply {

            email = response.email
            name = response.fullName
            nationalId = response.nationalId
            gender = response.gender

            profilePictureUrl = response.profileImageURL
            response.licenseNumberImageURL?.let { licenseNumberPicture = imageIdentityURL + it }
            response.nationalIdImageURL?.let { nationalIdImageUrl = imageIdentityURL + it }
            response.photoWithIdImageURL?.let {
                natilonalityWithProfileImage = imageIdentityURL + it
            }
            response.vehicleRegistrationImageURL?.let {
                vehicleRegistrationImageURL = imageIdentityURL + it
            }

            isActivated = response.isActivated
            isSuspended = response.isSuspended
            isComplete = true
        }

        profilePref.setUserInfo(mUser)
    }


    override suspend fun verifyPhoneNumber(phoneNumber: String): Resource<VerifyPhoneNumberResponse.Response> {
        return withContext(dispatcher) {
            serverDataSource.verifyPhoneNumber(phoneNumber).map { it!!.response }
        }
    }

    override suspend fun changePhoneNumber(
        newPhoneNumber: String,
        userType: Int
    ): Resource<Boolean> {
        return withContext(dispatcher) {
            userDataSource.changePhoneNumber(
                ChangePhoneNumberRequest(
                    newPhoneNumber = newPhoneNumber,
                    userType = userType,
                    fcmToken = getFCMToken()
                )
            ).map {
                profilePref.setUserInfo(profilePref.getUserInfo().apply {
                    phoneNumber = newPhoneNumber
                })
                true
            }
        }
    }


    private fun updateAuthData(
        accessToken: String,
        refreshToken: String,
        isLoggedIn: Boolean = true
    ) {

        val authData = auth.getAuthData()
        authData.apply {
            this.accessToken = accessToken
            this.refreshToken = refreshToken
            this.isLoggedIn = isLoggedIn
        }
        auth.saveAuthData(authData)
    }


    override suspend fun checkUserSession(): Resource<CheckSessionResponse.Response> {
        return withContext(dispatcher) {
            userDataSource.checkSession(
                CheckSessionRequest(
                    auth.getRefreshToken() ?: ""
                )
            ).map { it!!.response }
        }
    }

    override suspend fun getUserStatus(): Resource<UserStatusResponse.Response> {
        return withContext(dispatcher) {
            userDataSource.getUserStatus().map {
                val response = it!!.response
                profilePref.setUserInfo(profilePref.getUserInfo().apply {
                    isComplete = response.isCompleted
                    isActivated = response.isActivated
                    isSuspended = response.isSuspended
                    hasPassword = response.hasPassword
                    isDedicatedCourier = response.isDedicatedCourier
                })
                response
            }
        }
    }

    override suspend fun logout(triggerLogoutAPI: Boolean) {
        if (triggerLogoutAPI)
            userDataSource.logout()
        profilePref.clear()
        auth.logout()
    }

    override suspend fun changeServerLanguage(lang: String): Resource<Unit> {
        return withContext(dispatcher) {
            userDataSource.changeServerLanguage(LanguageRequest(lang)).map {
                it?.let {
                    auth.saveAuthData(auth.getAuthData().apply {
                        accessToken = it.response.accessToken
                        refreshToken = it.response.refreshToken
                    })
                }
                Unit
            }
        }
    }

    override suspend fun updateUserProfile(
        name: String,
        gender: String,
        image: String?
    ): Resource<Unit> {
        return withContext(dispatcher) {
            userDataSource.updateUserProfile(
                UpdateUserProfileRequest(
                    fullName = name,
                    gender = gender,
                    profilePicture = image,
                    email = profilePref.getUserInfo().email //Because the API expecting the email
                )
            ).map {
                profilePref.setUserInfo(profilePref.getUserInfo().apply {
                    this.name = name
                    this.gender = gender
                })
                it?.let {
                    auth.saveAuthData(auth.getAuthData().apply {
                        accessToken = it.response.accessToken
                        refreshToken = it.response.refreshToken
                    })
                }
                Unit
            }
        }
    }

}

