package base.shgardi.basestructure.data_layer.models.request

data class RateOrderRequest(
    val orderId: String,
    val ratedUsers: List<RatedUser>
)

data class RatedUser(
    val comment: String = "",
    val proprtiesId: List<String> = emptyList(),
    val ratedUserId: String = "",
    val ratedUserTypeId: Int = 0,
    val value: Float
)