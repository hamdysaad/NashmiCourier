package com.mnasat.nashmi.courier.presentation.models

class Question(
        var id: Int = 0,
        var answer: Boolean = false,
        var text: String = "Confirmed the order Chat with the customer?",
        var type: Int = CompensationType.ORDER_AMOUNT

)