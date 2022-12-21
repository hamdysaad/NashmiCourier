package base.shgardi.basestructure.data_layer.repositories.notifications

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.CourierNotificationsResponse
import base.shgardi.basestructure.data_layer.models.response.InboxResponse
import base.shgardi.basestructure.data_layer.models.response.UnreadNotificationsCountResponse
import base.shgardi.basestructure.data_layer.models.response.UserNotificationsResponse
import kotlinx.coroutines.flow.Flow

interface NotificationsRepository {

    suspend fun getUnreadNotificationsCount(): Flow<Resource<UnreadNotificationsCountResponse>>

    //notifications
    suspend fun getNotifications(
        pageIndex: Int,
        pageSize: Int
    ): Resource<UserNotificationsResponse>

    suspend fun getCourierNotifications(
        pageIndex: Int,
        pageSize: Int
    ): Resource<CourierNotificationsResponse>

    suspend fun setReadNotifications(): Flow<Resource<Boolean>>

    //Inbox
    suspend fun setReadInbox(): Flow<Resource<Boolean>>

    suspend fun getInbox(
        pageIndex: Int,
        pageSize: Int
    ): Resource<InboxResponse>
}