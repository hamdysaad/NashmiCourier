package com.mnasat.nashmi.courier.presentation.utiles

import androidx.annotation.StringRes
import com.mnasat.nashmi.courier.R

enum class OrderType(val type: Int, @StringRes val nameResId: Int) {


    NORMAL(1, R.string.order_type_normal_string_value),
    PACKAGE(2, R.string.order_type_package_string_value),
    SERVE(3, R.string.order_type_serve_string_value),
    SEARCH(4, R.string.order_type_anything_string_value),
    MERCHANT(5, R.string.order_type_anything_string_value),
    GROCERY(6, R.string.order_type_supermarket_string_value),
    PHARMACY(7, R.string.order_type_pharmacy_string_value),
    INTEGRATION(8, R.string.order_type_anything_string_value),
    SYSTEM_INTEGRATION(9, R.string.order_type_anything_string_value),
    FOOD(10, R.string.order_type_food_string_value),
    SYSTEM_INTEGRATION_CASH(11, R.string.order_type_anything_string_value),
    SYSTEM_INTEGRATION_CASH_SILENT(12, R.string.order_type_anything_string_value),
    SYSTEM_INTEGRATION_SILENT(13, R.string.order_type_anything_string_value);

    companion object {
        private val map = OrderType.values().associateBy(OrderType::type)
        fun fromType(type: Int) = map[type]
    }
}
