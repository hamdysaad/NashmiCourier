package base.shgardi.basestructure.data_layer.repositories.notifications

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.datasource.notifications.InboxDataSource
import base.shgardi.basestructure.data_layer.datasource.notifications.NotificationsDataSource
import base.shgardi.basestructure.data_layer.models.response.CourierNotificationsResponse
import base.shgardi.basestructure.data_layer.models.response.InboxResponse
import base.shgardi.basestructure.data_layer.models.response.UnreadNotificationsCountResponse
import base.shgardi.basestructure.data_layer.models.response.UserNotificationsResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class NotificationsRepositoryImpl(
    private val dataSource: NotificationsDataSource,
    private val inboxDataSource: InboxDataSource,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : NotificationsRepository {

    override suspend fun getUnreadNotificationsCount(): Flow<Resource<UnreadNotificationsCountResponse>> {
        return dataSource.getUnreadNotificationsCount().map { resource ->
            resource.map { it.response!! }
        }.flowOn(dispatcher)
    }


    override suspend fun getNotifications(
        pageIndex: Int,
        pageSize: Int
    ): Resource<UserNotificationsResponse> {
        return withContext(dispatcher) {
            dataSource.getNotificationsList(pageIndex, pageSize)
        }
    }

    override suspend fun getCourierNotifications(
        pageIndex: Int,
        pageSize: Int
    ): Resource<CourierNotificationsResponse> {
        return withContext(dispatcher) {
            dataSource.getCourierNotifications(pageIndex, pageSize)
        }
    }

    override suspend fun setReadNotifications(): Flow<Resource<Boolean>> {
        return dataSource.setReadNotifications().flowOn(dispatcher)
    }

    override suspend fun setReadInbox(): Flow<Resource<Boolean>> {
        return inboxDataSource.setInboxRead().flowOn(dispatcher)
    }

    override suspend fun getInbox(
        pageIndex: Int,
        pageSize: Int
    ): Resource<InboxResponse> {
        return withContext(dispatcher) { inboxDataSource.getInboxList(pageIndex, pageSize) }
    }
}