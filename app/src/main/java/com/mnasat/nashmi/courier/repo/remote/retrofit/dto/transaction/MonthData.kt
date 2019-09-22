package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction

data class MonthData(
        val dayData: List<DayData>,
        val month: Int
)