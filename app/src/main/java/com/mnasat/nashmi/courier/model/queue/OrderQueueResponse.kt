package com.mnasat.nashmi.courier.model.queue

data class OrderQueueResponse(
        val message: String,
        val response: ArrayList<QueueItem>,
        val status: String
)