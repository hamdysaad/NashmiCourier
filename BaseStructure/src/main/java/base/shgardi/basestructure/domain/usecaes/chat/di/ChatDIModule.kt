package base.shgardi.basestructure.domain.usecaes.chat.di

import base.shgardi.basestructure.domain.repositories.ChatRepository
import base.shgardi.basestructure.domain.usecaes.chat.GetChatListUseCase
import base.shgardi.basestructure.domain.usecaes.chat.GetUnreadMessagesUseCase
import base.shgardi.basestructure.domain.usecaes.chat.ReceiveChatMessageUseCase
import base.shgardi.basestructure.domain.usecaes.chat.SendChatMessageUseCase
import base.shgardi.basestructure.socket.BaseSocket
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object ChatDIModule {

    @Provides
    @Singleton
    fun socketReceiveChatMessageUseCase(baseSocket: BaseSocket, repository: ChatRepository) =
        ReceiveChatMessageUseCase(baseSocket, repository)

    @Provides
    fun provideGetChatListUseCase(repository: ChatRepository) = GetChatListUseCase(repository)

    @Provides
    @Singleton
    fun provideGetUnreadMessagesUseCase(repository: ChatRepository) =
        GetUnreadMessagesUseCase(repository)

    @Provides
    fun provideSendChatMessageUseCase(repository: ChatRepository) =
        SendChatMessageUseCase(repository)

}