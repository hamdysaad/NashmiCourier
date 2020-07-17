package com.mnasat.nashmi.courier.model.old_order_details

class Response(
    var driver: Driver = Driver(),
    var order: Order = Order(),
    var store: Any = Any(),
    var user: User = User()
)