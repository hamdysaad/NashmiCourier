package base.shgardi.basestructure.data_layer.models.response

data class UnreadNotificationsCountResponse(
    val inBox: CountWrapper,
    val others: CountWrapper
)

data class CountWrapper(val unReadedCount: Int)