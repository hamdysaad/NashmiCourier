package base.shgardi.basestructure.presentation.authentication

sealed class AuthenticationStep{

    object VerifyAccount: AuthenticationStep()
    object LoginWithPassword: AuthenticationStep()

}
