package base.shgardi.basestructure.notify_func.testNotificationsFragment

import base.shgardi.basestructure.app_base.data.identity.IdentityApiServices
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import base.shgardi.basestructure.notify_func.testNotificationsFragment.model.TestNotificationModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TestNotificationRepo @Inject constructor(
    private val identityApiServices: IdentityApiServices,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend fun updateNotificationToken(testNotificationModel: TestNotificationModel): Resource<Unit> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                identityApiServices.updateNotificationToken(testNotificationModel)
            }.run().map {
            }
        }
    }
}