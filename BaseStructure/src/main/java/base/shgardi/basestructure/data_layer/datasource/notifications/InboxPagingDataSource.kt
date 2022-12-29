package base.shgardi.basestructure.data_layer.datasource.notifications

import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.service.response.BaseApiResponse
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.datasource.AbstractPagingSource
import base.shgardi.basestructure.data_layer.models.response.RemoteInboxItem
import base.shgardi.basestructure.data_layer.repositories.notifications.NotificationsRepository
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class InboxPagingDataSource @Inject constructor(
    private val notificationsRepository: NotificationsRepository,
    private val wrapper: ResourcesWrapper,
   @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : AbstractPagingSource<RemoteInboxItem>() {

    private var canGoNext = false

    override suspend fun fetchData(pageIndex: Int, pageSize: Int): List<RemoteInboxItem> {
        return withContext(dispatcher) {
            canGoNext = false
            notificationsRepository.getInbox(pageIndex, pageSize).let {
                when (it.status) {
                    Status.SUCCESS -> {
                        it.data?.let { response ->
                            canGoNext = response.hasNextPage
                            response.items
                        } ?: emptyList()
                    }
                    Status.ERROR -> throw Exception(it.dataLayerError?.getErrorMessage(wrapper))
                    else -> throw Exception(wrapper.getString(R.string.anErrorOccured))
                }
            }
        }
    }

    override fun hasNextPages(): Boolean {
        return canGoNext
    }
}