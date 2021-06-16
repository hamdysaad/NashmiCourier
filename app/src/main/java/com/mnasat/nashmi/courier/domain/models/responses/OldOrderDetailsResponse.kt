package com.mnasat.nashmi.courier.domain.models.responses

class OldOrderDetailsResponse(
    var driver: Driver = Driver(),
    var order: Order = Order(),
    var store: User = User(),
    var user: User = User()
)