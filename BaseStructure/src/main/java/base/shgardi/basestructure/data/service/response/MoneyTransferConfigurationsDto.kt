package base.shgardi.basestructure.data.service.response

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class MoneyTransferConfigurationsListDto(val response: List<MoneyTransferConfigurationsDto>): AppBaseResponse()
class MoneyTransferConfigurationsDto(
    val id: String, fromUserType: Int, fromUserTypeName: String,
    val toUserType: Int,
    val totalCommissionValue: String,
    val minimumAmount: String,
    val maximumAmount: String,
    val isActive: Boolean
) : AppBaseResponse()