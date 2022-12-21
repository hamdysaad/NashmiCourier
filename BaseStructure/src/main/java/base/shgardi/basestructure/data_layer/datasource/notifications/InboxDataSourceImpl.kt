package base.shgardi.basestructure.data_layer.datasource.notifications

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.InboxResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class InboxDataSourceImpl(
    private val api: BaseApiService,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : InboxDataSource {

    override suspend fun getInboxList(pageIndex: Int, pageSize: Int): Resource<InboxResponse> {
        return withContext(dispatcher) {
            try {
                val response = api.getInbox(pageIndex, pageSize)
                if (response.isSuccessful)
                    Resource.success(response.body()?.response)
                else
                    Resource.error(
                        data = null,
                        dataLayerError = DataLayerError.createFromErrorBody(
                            response.errorBody()
                        )
                    )
            }catch (ex : Exception){
                ex.printStackTrace()
                Resource.error(null)
            }
        }
    }

    override suspend fun setInboxRead(): Flow<Resource<Boolean>> {
        return flow {
            val response = api.setInboxReadAsync()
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