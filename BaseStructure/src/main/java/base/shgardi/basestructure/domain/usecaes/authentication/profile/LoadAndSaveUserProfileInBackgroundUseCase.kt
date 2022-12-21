package base.shgardi.basestructure.domain.usecaes.authentication.profile

import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

class LoadAndSaveUserProfileInBackgroundUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository
) {

    operator fun invoke(scope: CoroutineScope) {
        scope.launch {
            var isLocaleValueIgnored = false
            authenticationRepository.getUserProfile(true).collect {
                if (isLocaleValueIgnored) {
                    cancel()
                    return@collect
                }
                isLocaleValueIgnored = true
            }
        }
    }

}