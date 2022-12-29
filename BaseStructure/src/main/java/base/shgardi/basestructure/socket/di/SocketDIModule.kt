package base.shgardi.basestructure.socket.di

import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketConnectionUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketErrorListenerUseCase
import base.shgardi.basestructure.socket.BaseSocket
import base.shgardi.basestructure.socket.SocketService
import base.shgardi.basestructure.socket.SocketServiceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object SocketDIModule {

    @Provides
    @Singleton
    fun socketInvocation(
        baseSocket: BaseSocket,
        socketConnectionUseCase: SocketConnectionUseCase,
        socketErrorListenerUseCase: SocketErrorListenerUseCase,
        refreshTokenUseCase: RefreshTokenUseCase
    ): SocketService = SocketServiceImpl(
        baseSocket,
        socketConnectionUseCase,
        socketErrorListenerUseCase,
        refreshTokenUseCase
    )
}