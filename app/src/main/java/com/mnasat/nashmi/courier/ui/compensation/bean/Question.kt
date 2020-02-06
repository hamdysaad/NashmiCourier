package com.mnasat.nashmi.courier.ui.compensation.bean

class Question(
        var id: Int = 0,
        var answer: Boolean = false,
        var text: String = "Confirmed the order Chat with the customer?",
        var type: Int = CompensationType.ORDER_AMOUNT

)