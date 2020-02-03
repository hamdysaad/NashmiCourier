package com.mnasat.nashmi.courier.ui.compensation.model

class Question(
        var id: String = "",
        var orderNumber: String = "",
        var isYes: Boolean = true,
        var text: String = "Confirmed the order Chat with the customer?",
        var type: CompensationType = CompensationType.ORDER_AMOUNT

)