package base.shgardi.basestructure.data_layer.models.response


data class CourierNotificationsResponse(
    val pageIndex: Int = 0,
    val totalPages: Int = 0,
    val totalCount: Int = 0,
    val hasPreviousPage: Boolean = false,
    val hasNextPage: Boolean = true,
    val items: List<RemoteCourierNotificationItem> = emptyList()
)


data class RemoteCourierNotificationItem(
    val id: String = "",
    val title: String = "",
    val text: String = "",
    val pushNotificationType: Int = 0,
    val orderId: String = "",
    val userId: String = "",
    val driverId: String = "",
    val isRead: Boolean = false,
    val isInbox: Boolean = false,
    val createdAt: String = ""
)

