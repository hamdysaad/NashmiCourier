package com.mnasat.nashmi.courier.presentation.utiles

enum class OrderType(val type: Int) {


    NORMAL(1),
    PACKAGE(2),
    SERVE(3),
    SEARCH(4),
    MERCHANT(5),
    GROCERY(6),
    PHARMACY(7),
    INTEGRATION(8),
    SYSTEM_INTEGRATION(9),
    FOOD(10),
    SYSTEM_INTEGRATION_CASH(11),
    SYSTEM_INTEGRATION_CASH_SILENT(12),
    SYSTEM_INTEGRATION_SILENT(13),
    Logistic(16),
    ShipmentServes(19);

    companion object {
        private val map = OrderType.values().associateBy(OrderType::type)
        fun fromType(type: Int) = map[type]
    }
}
