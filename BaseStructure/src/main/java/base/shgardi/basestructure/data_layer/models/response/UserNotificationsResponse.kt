package base.shgardi.basestructure.data_layer.models.response

import java.util.*

data class UserNotificationsResponse(
    val pageIndex: Int = 0,
    val totalPages: Int = 0,
    val totalCount: Int = 0,
    val hasPreviousPage: Boolean = false,
    val hasNextPage: Boolean = true,
    val items: List<ItemsHolder> = emptyList()
)

data class ItemsHolder(
    val date: String,
    val content: List<RemoteNotificationItem> = emptyList()
)

class RemoteNotificationItem {

    val time: String = ""
    val id: String = ""
    val titleEn: String = ""
    val titleAr: String = ""
    val textEn: String = ""
    val textAr: String = ""
    val pushNotificationType: Int = 0
    val orderId: String = ""
    val userId: String = ""
    val driverId: String = ""
    val storeId: String = ""
    val isRead: Boolean = false
    val isInbox: Boolean = false
    val createdAt: String = ""
    var isFirstInDay: Boolean = false

    fun getTitle() = if (Locale.getDefault().language == "ar") titleAr else titleEn
    fun getBody() = if (Locale.getDefault().language == "ar") textAr else textEn
}