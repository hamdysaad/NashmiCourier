package com.mnasat.nashmi.courier.model.compensation.list

data class Response(
        val hasNextPage: Boolean,
        val hasPreviousPage: Boolean,
        val items: List<Item>,
        val pageIndex: Int,
        val totalCount: Int,
        val totalPages: Int
)