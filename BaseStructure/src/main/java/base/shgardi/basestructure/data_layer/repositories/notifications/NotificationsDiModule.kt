package base.shgardi.basestructure.data_layer.repositories.notifications

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.datasource.notifications.InboxDataSource
import base.shgardi.basestructure.data_layer.datasource.notifications.InboxDataSourceImpl
import base.shgardi.basestructure.data_layer.datasource.notifications.NotificationsDataSource
import base.shgardi.basestructure.data_layer.datasource.notifications.NotificationsDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationsDiModule {

    @Provides
    @Singleton
    fun provideNotificationDataSource(
        api: BaseApiService,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): NotificationsDataSource {
        return NotificationsDataSourceImpl(
            api,
            dispatcher
        )
    }

    @Provides
    @Singleton
    fun provideInboxDataSource(
        api: BaseApiService,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): InboxDataSource {
        return InboxDataSourceImpl(
            api,
            dispatcher
        )
    }


    @Provides
    @Singleton
    fun provideNotificationRepository(
        notificationsDataSource: NotificationsDataSource,
        inboxDataSource: InboxDataSource,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): NotificationsRepository {
        return NotificationsRepositoryImpl(
            notificationsDataSource,
            inboxDataSource,
            dispatcher
        )
    }


}