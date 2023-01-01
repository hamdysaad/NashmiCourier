package base.shgardi.basestructure.data.identity.datasources.verification

import base.shgardi.basestructure.app_base.data.identity.IdentityApiServices
import base.shgardi.basestructure.data.identity.Encryptor
import base.shgardi.basestructure.data.identity.models.requests.*
import base.shgardi.basestructure.data.identity.models.responses.*
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerificationInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class VerificationDataSourceImpl @Inject constructor(
    private val identityApiServices: IdentityApiServices,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : VerificationDataSource {

    override suspend fun verifySMSCode(
        code: String,
        verificationInfo: VerificationInfo
    ): Resource<VerifySMSCodeResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.verifySMSCode(
                    VerifySmsCodeRequest(
                        phoneNumber = verificationInfo.phoneNumber,
                        userType = verificationInfo.userType,
                        code = code,
                        smsType = verificationInfo.smsType
                    )
                )
            }.run()
        }
    }

    override suspend fun resendVerificationCodeSMS(info: VerificationInfo): Resource<ResendSMSResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.resendVerificationSMS(
                    RetrySmsCodeRequest(
                        phoneNUmber = Encryptor.encryptPhoneNumber(info.phoneNumber),
                        smsType = info.smsType,
                        userType = info.userType
                    )
                )
            }.run()
        }
    }

    override suspend fun sendVerifyEmail(email: SendVerificationEmailRequest): Resource<SendVerificationEmailResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.sendVerificationEmail(email)
            }.run()
        }
    }

    override suspend fun verifyEmail(code: VerifyEmailRequest): Resource<VerifyEmailResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.verifyEmail(code)
            }.run()
        }
    }

    override suspend fun verifyLater(): Resource<VerifyEmailLaterResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.verifyLater()
            }.run()
        }
    }


    override suspend fun verifyAccount(phoneNumber: String, userType: Int)
            : Resource<VerifyAccountResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.verifyAccount(
                    VerifyAccountRequest(
                        phoneNumber = Encryptor.encryptPhoneNumber(phoneNumber),
                        userType = userType
                    )
                )
            }.run()
        }
    }


    override suspend fun preForgetPassword(
        phoneNumber: String,
        userType: Int
    ): Resource<PreForgetPassResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.preForgetPassword(
                    PreForgetPasswordRequest(
                        Encryptor.encryptPhoneNumber(phoneNumber),
                        userType
                    )
                )
            }.run()
        }
    }

    override suspend fun verifyPhoneNumber(phoneNumber: String): Resource<VerifyPhoneNumberResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.verifyPhoneNumber(
                    VerifyPhoneNumberRequest(Encryptor.encryptPhoneNumber(phoneNumber))
                )
            }.run()
        }
    }
}


