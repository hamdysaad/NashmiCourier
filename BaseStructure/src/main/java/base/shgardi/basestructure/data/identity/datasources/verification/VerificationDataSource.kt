package base.shgardi.basestructure.data.identity.datasources.verification

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.requests.SendVerificationEmailRequest
import base.shgardi.basestructure.data.identity.models.requests.VerifyEmailRequest
import base.shgardi.basestructure.data.identity.models.responses.PreForgetPassResponse
import base.shgardi.basestructure.data.identity.models.responses.ResendSMSResponse
import base.shgardi.basestructure.data.identity.models.responses.VerifyAccountResponse
import base.shgardi.basestructure.data.identity.models.responses.VerifySMSCodeResponse
import base.shgardi.basestructure.data.identity.models.responses.VerifyPhoneNumberResponse
import base.shgardi.basestructure.data.identity.models.responses.SendVerificationEmailResponse
import base.shgardi.basestructure.data.identity.models.responses.VerifyEmailLaterResponse
import base.shgardi.basestructure.data.identity.models.responses.VerifyEmailResponse
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerificationInfo


interface VerificationDataSource {

    suspend fun verifySMSCode(
        code: String,
        verificationInfo: VerificationInfo
    ): Resource<VerifySMSCodeResponse?>

    suspend fun resendVerificationCodeSMS(info: VerificationInfo): Resource<ResendSMSResponse?>

    suspend fun verifyAccount(phoneNumber: String, userType: Int): Resource<VerifyAccountResponse?>

    suspend fun preForgetPassword(
        phoneNumber: String,
        userType: Int
    ): Resource<PreForgetPassResponse?>

    suspend fun sendVerifyEmail(email: SendVerificationEmailRequest): Resource<SendVerificationEmailResponse?>

    suspend fun verifyEmail(code: VerifyEmailRequest): Resource<VerifyEmailResponse?>

    suspend fun verifyLater(): Resource<VerifyEmailLaterResponse?>

    suspend fun verifyPhoneNumber(phoneNumber: String): Resource<VerifyPhoneNumberResponse?>

}
