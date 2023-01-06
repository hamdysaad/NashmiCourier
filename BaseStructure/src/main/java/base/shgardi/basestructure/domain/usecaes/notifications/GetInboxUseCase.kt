package base.shgardi.basestructure.domain.usecaes.notifications

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.datasource.notifications.InboxPagingDataSource
import base.shgardi.basestructure.presentation.notifications.inbox.InboxUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import javax.inject.Inject

class GetInboxUseCase @Inject constructor(
    private val inboxPagingDataSource: InboxPagingDataSource,
    private val mapperUseCase: DateAndTimeFormatUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend operator fun invoke(): Flow<PagingData<InboxUiState>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),pagingSourceFactory = {inboxPagingDataSource.getPagingSource()}
        ).flow.mapLatest { page->
            page.map { item->
                with(item){
                    InboxUiState(
                        id = id,
                        title = title ?: "",
                        body = text,
                        dateTime = mapperUseCase.formatInboxDateTime(createdAt),
                        date = mapperUseCase.formatInboxDate(createdAt),
                        pushNotificationType = pushNotificationType
                    )
                }
            }
        }.flowOn(dispatcher)
    }

}