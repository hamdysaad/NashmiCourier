package com.mnasat.nashmi.courier.domain.models.responses

class OrderPaymentInfo(
    var paymentMethod : Int? ,
    var paidCashToStore : Float? ,
    var paidCashFromUser : Float? ,
    var deliverFee : Float? ,
)
