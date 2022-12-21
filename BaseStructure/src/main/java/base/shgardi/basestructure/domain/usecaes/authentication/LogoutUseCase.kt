package base.shgardi.basestructure.domain.usecaes.authentication

import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.domain.usecaes.socket.SocketConnectionUseCase
import base.shgardi.basestructure.intercom.logoutFromIntercom
import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val socketConnectionUseCase: SocketConnectionUseCase
) {

    suspend operator fun invoke(triggerLogoutAPI: Boolean = false) {
        try {
            authenticationRepository.logout(triggerLogoutAPI)
            logoutFromIntercom()
            FirebaseAuth.getInstance().signOut()
            socketConnectionUseCase.disConnect()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}