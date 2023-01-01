package base.shgardi.basestructure.data_layer.models.response

data class InboxResponse(
    val pageIndex: Int = 0,
    val totalPages: Int = 0,
    val totalCount: Int = 0,
    val hasPreviousPage: Boolean = false,
    val hasNextPage: Boolean = true,
    val items: List<RemoteInboxItem> = emptyList()
)


class RemoteInboxItem {
    val id: String = ""
    val title: String? = null
    val text: String = ""
    val pushNotificationType: Int = 0
    val orderId: String? = null
    val userId: String? = null
    val driverId: String? = null
    val isRead: Boolean = false
    val isInbox: Boolean = true
    val createdAt: String = ""
}