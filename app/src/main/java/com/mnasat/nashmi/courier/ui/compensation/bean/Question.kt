package com.mnasat.nashmi.courier.ui.compensation.bean

class Question(
        var id: Int = 0,
        var orderNumber: String = "",
        var isYes: Boolean = true,
        var text: String = "Confirmed the order Chat with the customer?",
        var type: Int = CompensationType.ORDER_AMOUNT

)