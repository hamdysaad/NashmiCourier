package base.shgardi.basestructure.data_layer.datasource.notifications

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data.service.response.BaseApiResponse
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.CourierNotificationsResponse
import base.shgardi.basestructure.data_layer.models.response.UnreadNotificationsCountResponse
import base.shgardi.basestructure.data_layer.models.response.UserNotificationsResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext


class NotificationsDataSourceImpl(
    private val api: BaseApiService,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : NotificationsDataSource {

    override suspend fun getUnreadNotificationsCount(): Flow<Resource<BaseApiResponse<UnreadNotificationsCountResponse>>> {
        return flow {
            val response = api.getUnreadNotificationsCount()
            if (response.isSuccessful)
                emit(Resource.success(response.body()))
            else emit(
                Resource.error(
                    data = null,
                    dataLayerError = DataLayerError.createFromErrorBody(
                        response.errorBody()
                    )
                )
            )
        }.catch { emit(Resource.error(null)) }.flowOn(dispatcher)
    }

    override suspend fun getNotificationsList(
        pageIndex: Int,
        pageSize: Int
    ): Resource<UserNotificationsResponse> {
        return withContext(dispatcher) {
            try {
                val response = api.getUserNotifications(pageIndex, pageSize)
                if (response.isSuccessful)
                    Resource.success(response.body()?.response)
                else
                    Resource.error(
                        data = null,
                        dataLayerError = DataLayerError.createFromErrorBody(response.errorBody())
                    )
            } catch (ex: Exception) {
                ex.printStackTrace()
                Resource.error(null)
            }
        }
    }

    override suspend fun getCourierNotifications(
        pageIndex: Int,
        pageSize: Int
    ): Resource<CourierNotificationsResponse> {
        return withContext(dispatcher) {
            try {
                val response = api.getCourierNotificationsAsync(pageIndex, pageSize)
                if (response.isSuccessful)
                    Resource.success(response.body()?.response)
                else
                    Resource.error(
                        data = null,
                        dataLayerError = DataLayerError.createFromErrorBody(response.errorBody())
                    )
            } catch (ex: Exception) {
                ex.printStackTrace()
                Resource.error(null)
            }
        }
    }

    override suspend fun setReadNotifications(): Flow<Resource<Boolean>> {
        return flow {
            val response = api.setNotificationReadAsync()
            if (response.isSuccessful)
                emit(Resource.success(true))
            else emit(
                Resource.error(
                    data = null,
                    dataLayerError = DataLayerError.createFromErrorBody(
                        response.errorBody()
                    )
                )
            )
        }.catch { emit(Resource.error(null)) }.flowOn(dispatcher)
    }


}