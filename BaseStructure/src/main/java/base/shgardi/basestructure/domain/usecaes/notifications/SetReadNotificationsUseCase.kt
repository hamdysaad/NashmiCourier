package base.shgardi.basestructure.domain.usecaes.notifications

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.repositories.notifications.NotificationsRepository
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.*
import timber.log.Timber
import javax.inject.Inject

class SetReadNotificationsUseCase @Inject constructor(
    private val notificationsRepository: NotificationsRepository,
    private val wrapper: ResourcesWrapper,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Flow<Resource<Boolean>> {
       return notificationsRepository.setReadNotifications()
           .catch { emit(Resource.error(null)) }
           .flowOn(dispatcher)
           .onEach {
            if (it.status == Status.SUCCESS)
                Timber.d("Set notifications read success")
            else Timber.e("Set notifications read error: ${it.getErrorMessage(wrapper)}")
        }
    }
}