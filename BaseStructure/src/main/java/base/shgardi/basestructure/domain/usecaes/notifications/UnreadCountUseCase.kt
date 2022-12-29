package base.shgardi.basestructure.domain.usecaes.notifications

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.repositories.notifications.NotificationsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UnreadCountUseCase @Inject constructor(
    private val notificationsRepository: NotificationsRepository,
   @IoDispatcher  private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend operator fun invoke(): Flow<Resource<UnreadCount>> {
        return notificationsRepository.getUnreadNotificationsCount().map { resource->
            resource.map {
                UnreadCount(
                    notificationsUnreadCount = it.others.unReadedCount,
                    inboxUnreadCount = it.inBox.unReadedCount
                )
            }
        }.flowOn(dispatcher)
    }
}

data class UnreadCount(
    val notificationsUnreadCount: Int,
    val inboxUnreadCount: Int
)