package com.mnasat.nashmi.courier.presentation.utiles

import com.mnasat.nashmi.courier.domain.models.responses.NotificationsItem
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.extractDateToNewFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

var items = mutableMapOf<String, MutableList<NotificationsItem>>()
 fun groupNotificationsByDate(response: List<NotificationsItem>?, pageIndex:Int ): MutableMap<String, MutableList<NotificationsItem>> {
    CoroutineScope(Dispatchers.Main).launch{
            items.putAll(response!!.groupByTo(mutableMapOf()) {
                extractDateToNewFormat(it.createdAt)!!
            })
    }
     return items
}