package com.mnasat.nashmi.courier.utilis

import android.util.Log
import com.mnasat.nashmi.courier.model.queue.QueueItem

var queue = ArrayList<QueueItem>()


fun remove(orderId: String) {
    val removedIndex = queue.indexOfFirst { it.id == orderId }

    Log.d("TestingRemoveHome ", "Triggered")
    if (removedIndex == -1)
        return

    queue.removeAt(removedIndex)
}

fun add(queueItem: QueueItem): Boolean {
    if (queue.contains(queueItem))
        return false

    // to make filter to check if item is in adapter or not
    val filter = queue.filter { it.id == queueItem.id }
    if (filter.isNotEmpty())
        return false


    queue.add(queueItem)
    return true
}