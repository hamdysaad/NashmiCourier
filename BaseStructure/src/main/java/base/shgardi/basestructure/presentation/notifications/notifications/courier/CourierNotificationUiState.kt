package base.shgardi.basestructure.presentation.notifications.notifications.courier

import androidx.paging.PagingData

data class CourierNotificationsListUiState(
    val paddingList: PagingData<CourierNotificationUiState> = PagingData.empty()
)

data class CourierNotificationUiState(
    val id: String,
    val rotationY: Float = 0F,
    val pushNotificationType: Int = 0,
    val title: String = "",
    val body: String = "",
    val date: String = "",
    val groupDate: String = ""
)
