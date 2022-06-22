package com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails

import android.view.View
import androidx.annotation.StringRes
import base.shgardi.basestructure.presentation.rate.OrderType
import com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details.OrderDetailsInvoiceUiState
import com.mnasat.nashmi.courier.presentation.models.Order

data class HistoryOrderDetailsUiState(
    val order: OrderUiState? = null,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null
)

data class OrderUiState(
    val orderId: String,
    val orderNumber: String = "0",
    val store: StoreUiState = StoreUiState(),
    val user: UserUiState = UserUiState(),
    val invoice: InvoiceUiState = InvoiceUiState(),
    val address: AddressUiState = AddressUiState(),
    val date: String = "",
    val time: String = "",
    @StringRes val status: Int? = null,
    @StringRes val payment: Int? = null,
    val orderType: OrderType.Type = OrderType.Type.FOOD,
    val products: List<ProductUiState> = emptyList(),
    val orderType_2: Int? = null
) {
    val viewInvoiceVisibility =
        if (orderType == OrderType.Type.FOOD || invoice.invoiceImage == null) View.GONE else View.VISIBLE
}

data class StoreUiState(
    val name: String? = "",
    @StringRes val nameRes: Int? = null,
    val image: String? = null,
    val rate: String = "",
    val isRealStore: Boolean = true
) {
    val imageVisibility
        get() = if (isRealStore) View.VISIBLE else View.GONE

    val rateVisibility
        get() = if (isRealStore) View.VISIBLE else View.GONE
}

data class UserUiState(
    val id: String = "",
    val name: String? = "",
    val image: String? = null,
    val imageName: String? = null,//we using image name to pass it to unrated model as it expects image name not url.
    val rate: Float = 0F,
    val isRated: Boolean = false
) {
    val canRateUserVisibility
        get() = if (isRated) View.INVISIBLE else View.VISIBLE
}

data class InvoiceUiState(
    val invoiceImage: String? = null,
    val totalInvoice: Float = 0f,
    val orderPrice: Float = 0f,
    val deliveryFees: Float = 0f,
    val tips: Float = 0f
) {
    val orderPriceStr
        get() = orderPrice.toString()
    val deliveryFeesStr
        get() = deliveryFees.toString()
    val tipsStr
        get() = tips.toString()
    val totalInvoiceStr
        get() = totalInvoice.toString()
    val tipVisibility
        get() = if (tips > 0) View.VISIBLE else View.GONE
}

data class AddressUiState(
    val from: String = "",
    val to: String = ""
)

data class ProductUiState(
    val id: Long,
    val image: String? = null,
    val quantity: Int = 0,
    val name: String = "",
    val description: String = "",
    val totalPrice: Int = 0
) {

    val quantityStr
        get() = quantity.toString()
    val totalPriceStr
        get() = if (totalPrice > 0) "$totalPrice SAR" else ""
    val detailsVisibility
        get() = if (description.isEmpty()) View.GONE else View.VISIBLE
}

fun HistoryOrderDetailsUiState.toOrderDetailsInvoiceUiState(): OrderDetailsInvoiceUiState {
    val order = Order()
    order.orderType = this.order?.orderType_2
    order.paymentType = this.order?.payment
    order.deliveryFee = this.order?.invoice?.deliveryFees?.toDouble()
    order.finalTotal = this.order?.invoice?.totalInvoice?.toDouble()
    order.price = this.order?.invoice?.orderPrice?.toDouble()
    //order.toWallet
    order.extraFee = this.order?.invoice?.tips?.toDouble()
    //order.profit
    //order.rangeAmount

    val invoiceOrder = OrderDetailsInvoiceUiState(order)
    return invoiceOrder
}