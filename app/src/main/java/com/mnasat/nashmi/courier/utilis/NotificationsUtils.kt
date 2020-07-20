package com.mnasat.nashmi.courier.utilis

import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
import com.mnasat.nashmi.courier.utilis.DateUtils.extractDateToNewFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

var items = mutableMapOf<String, MutableList<NotificationsItem>>()
 fun groupNotificationsByDate(response: List<NotificationsItem>?, pageIndex:Int ): MutableMap<String, MutableList<NotificationsItem>> {
    CoroutineScope(Dispatchers.Main).launch{
            items.putAll(response!!.groupByTo(mutableMapOf()) {
                extractDateToNewFormat(it.createdAt)!!
            })
    }
     return items
}