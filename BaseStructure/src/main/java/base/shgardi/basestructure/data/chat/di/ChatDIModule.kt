package base.shgardi.basestructure.data.chat.di

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data.chat.datasources.ChatSocketDataSource
import base.shgardi.basestructure.data.chat.respositories.ChatDataRepositry
import base.shgardi.basestructure.domain.repositories.ChatRepository
import base.shgardi.basestructure.socket.SocketService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object ChatDIModule {

    @Provides
    fun chatRepository(
        baseApiService: BaseApiService,
        dataSource: ChatSocketDataSource
    ): ChatRepository = ChatDataRepositry(baseApiService, dataSource)


    @Provides
    fun provideChatSocketDataSource(socketService: SocketService) =
        ChatSocketDataSource(socketService)
}