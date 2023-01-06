package base.shgardi.basestructure.domain.usecaes.socket.di

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object SocketDomainDIModule {

    @Provides
    @Singleton
    fun refreshTokenUseCase(
        authenticationRepository: AuthenticationRepository,
        shgardiAuthenticate: ShgardiAuthenticate,
        app: App
    ): RefreshTokenUseCase = RefreshTokenUseCase.getInstance(authenticationRepository, shgardiAuthenticate, app)

}