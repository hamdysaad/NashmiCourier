package base.shgardi.basestructure.domain.usecaes.notifications

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.datasource.notifications.CourierNotificationsPagingDataSource
import base.shgardi.basestructure.presentation.notifications.notifications.courier.CourierNotificationUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import java.util.*
import javax.inject.Inject

class GetCourierNotificationsUseCase @Inject constructor(
    private val notificationPagingDataSource: CourierNotificationsPagingDataSource,
    private val dateFormatUseCase: DateAndTimeFormatUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    private val rotationY = if (Locale.getDefault().language == "ar") -180f else 0F

    suspend operator fun invoke(): Flow<PagingData<CourierNotificationUiState>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { notificationPagingDataSource.getPagingSource() }
        ).flow.flowOn(dispatcher).mapLatest { page ->
            page.map { item ->
                with(item) {
                    CourierNotificationUiState(
                        id = id,
                        rotationY = rotationY,
                        pushNotificationType = pushNotificationType,
                        title = title,
                        body = text,
                        date = createdAt.split("T")[0],
                        groupDate = dateFormatUseCase.formatNotificationDate(createdAt)
                    )
                }
            }
        }
    }

}