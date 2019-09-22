package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction

data class Response(
        val monthData: List<MonthData>,
        val year: Int
)