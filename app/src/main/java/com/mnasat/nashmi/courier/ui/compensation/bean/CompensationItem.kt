package com.mnasat.nashmi.courier.ui.compensation.bean

class CompensationItem(
        var id: String = "",
        var compensationNumber: String = "",
        var orderNumber: String = "",
        var orderId: String = "",
        var date: String = "",
        var notes: String = "",
        var amount: Double = 0.0,
        var rejectedNotes: String = "",
        var status: Int = CompensationStatus.PENDING,
        var type: Int = CompensationType.ORDER_AMOUNT,
        var images: ArrayList<CompensationImage> = arrayListOf(),
        var questions: ArrayList<Question> = arrayListOf()
)