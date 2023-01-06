package base.shgardi.basestructure.presentation.rate

import androidx.annotation.StringRes
import base.shgardi.basestructure.R

class OrderType {

    companion object {
        const val NORMAL = 1
        const val PACKAGE = 2
        const val SERVE = 3
        const val SEARCH = 4
        const val MERCHANT = 5
        const val GROCERY = 6
        const val PHARMACY = 7
        const val INTEGRATION = 8
        const val FOOD = 10
    }

    enum class Type(val value: Int,@StringRes val nameResId: Int) {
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
            private val map = Type.values().associateBy(Type::value)
            fun fromType(type: Int) = map[type]
        }
    }
}