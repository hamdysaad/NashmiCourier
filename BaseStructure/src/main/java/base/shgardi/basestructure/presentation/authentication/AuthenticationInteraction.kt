package base.shgardi.basestructure.presentation.authentication

interface AuthenticationInteraction : AuthenticationUserType {
    fun goToMainScreen(withoutLogin: Boolean = false)

    open fun whenUserLoggedIn() {}
    open fun whenUserRegistered() {}

    fun goToUserSuspendedScreen(
        reason: String,
        tempSuspended: Boolean,
        time: Long,
        loggedIn: Boolean
    )

    fun logout(triggerLogoutAPI: Boolean = false)
    fun setAuthenticationInteraction(authenticationInteraction: AuthenticationInteraction?)
}