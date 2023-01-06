package base.shgardi.basestructure.data_layer.datasource.notifications

import base.shgardi.basestructure.R
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.datasource.AbstractPagingSource
import base.shgardi.basestructure.data_layer.models.response.RemoteNotificationItem
import base.shgardi.basestructure.data_layer.repositories.notifications.NotificationsRepository
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserNotificationsPagingDataSource @Inject constructor(
    private val notificationsRepository: NotificationsRepository,
    private val wrapper: ResourcesWrapper,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : AbstractPagingSource<RemoteNotificationItem>() {

    private var canGoNext = false

    override suspend fun fetchData(pageIndex: Int, pageSize: Int): List<RemoteNotificationItem> {
        return withContext(dispatcher) {
            canGoNext = false
            notificationsRepository.getNotifications(pageIndex, pageSize).let {
                when (it.status) {
                    Status.SUCCESS -> {
                        it.data?.let { response ->
                            canGoNext = response.hasNextPage
                            val list: MutableList<RemoteNotificationItem> = mutableListOf()
                            response.items.forEach { itemsHolder ->
                                itemsHolder.content.forEachIndexed { index, item ->
                                    list.add(
                                        item.run {
                                            if (index == 0)
                                                isFirstInDay = true
                                            this
                                        }
                                    )
                                }
                            }
                            list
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