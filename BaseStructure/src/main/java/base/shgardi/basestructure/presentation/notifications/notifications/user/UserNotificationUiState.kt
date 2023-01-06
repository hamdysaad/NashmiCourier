package base.shgardi.basestructure.presentation.notifications.notifications.user

import android.view.View
import androidx.paging.PagingData

data class UserNotificationsListUiState(
    val paddingList: PagingData<UserNotificationUiState> = PagingData.empty()
)


data class UserNotificationUiState(
    val id: String,
    val groupDateVisibility: Int = View.GONE,
    val date: String = "",
    val time: String = "",
    val pushNotificationType: Int = 0,
    val title: String = "",
    val body: String = "",
)
