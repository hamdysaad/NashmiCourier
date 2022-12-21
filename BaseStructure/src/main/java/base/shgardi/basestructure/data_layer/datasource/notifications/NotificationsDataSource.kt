package base.shgardi.basestructure.data_layer.datasource.notifications

import base.shgardi.basestructure.data.service.response.BaseApiResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.CourierNotificationsResponse
import base.shgardi.basestructure.data_layer.models.response.UnreadNotificationsCountResponse
import base.shgardi.basestructure.data_layer.models.response.UserNotificationsResponse
import kotlinx.coroutines.flow.Flow

interface NotificationsDataSource {

    suspend fun getUnreadNotificationsCount(): Flow<Resource<BaseApiResponse<UnreadNotificationsCountResponse>>>

    suspend fun getNotificationsList(pageIndex: Int,
                                     pageSize: Int): Resource<UserNotificationsResponse>

    suspend fun setReadNotifications(): Flow<Resource<Boolean>>

    suspend fun getCourierNotifications(
        pageIndex: Int,
        pageSize: Int
    ): Resource<CourierNotificationsResponse>


}