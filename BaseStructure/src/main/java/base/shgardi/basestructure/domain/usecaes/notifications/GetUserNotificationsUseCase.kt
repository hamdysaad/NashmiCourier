package base.shgardi.basestructure.domain.usecaes.notifications

import android.view.View
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import base.shgardi.basestructure.base.utiles.DateUtils
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.datasource.notifications.UserNotificationsPagingDataSource
import base.shgardi.basestructure.presentation.notifications.notifications.user.UserNotificationUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import javax.inject.Inject

class GetUserNotificationsUseCase @Inject constructor(
    private val userNotificationsDataSource: UserNotificationsPagingDataSource,
    private val mapperUseCase: DateAndTimeFormatUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    operator fun invoke(): Flow<PagingData<UserNotificationUiState>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ), pagingSourceFactory = { userNotificationsDataSource.getPagingSource() }
        ).flow.mapLatest { page ->
            page.map { item ->
                with(item) {
                    UserNotificationUiState(
                        id = id,
                        groupDateVisibility = if (isFirstInDay) View.VISIBLE else View.GONE,
                        date = mapperUseCase.formatNotificationDate(createdAt),
                        time = convertTimeTo24Format(time),
                        pushNotificationType = pushNotificationType,
                        title = getTitle(),
                        body = getBody()
                    )
                }
            }
        }.flowOn(dispatcher)
    }

    private fun convertTimeTo24Format(time: String): String {
        return DateUtils.convertDate(
            date = time,
            fromFormat = DateUtils.simpleDateFormat("hh:mm a"),
            toFormat = DateUtils.simpleDateFormat("HH:mm")
        )
    }
}