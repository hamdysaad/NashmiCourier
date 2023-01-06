
package base.shgardi.basestructure.data.identity.repositories.di

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data.identity.datasources.user.UserDataSource
import base.shgardi.basestructure.data.identity.datasources.verification.VerificationDataSource
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
object AuthenticationDIModule {

    @Provides
    fun authenticationRepository(serverDataSource: VerificationDataSource,//TODO to change the var name to verificationDataSource not server datasource
                                 userDataSource: UserDataSource,
                                 app: App, //TODO FCM need refactoring, We don't need to pass the App to pass the App here. best way is to make a datasource for providing FCM token.
                                 auth: ShgardiAuthenticate,
                                 profilePref: ProfilePref,//TODO to be refactored
    ) : AuthenticationRepository = AuthenticationRepositoryImpl(serverDataSource , userDataSource , app , auth , profilePref , Dispatchers.IO)

}