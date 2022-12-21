package base.shgardi.basestructure.domain.usecaes.authentication

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerificationInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ResendVerificationSMSUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend operator  fun invoke(info: VerificationInfo) = withContext(dispatcher) {
        authenticationRepository.resendVerificationCodeSMS(info)
    }

}