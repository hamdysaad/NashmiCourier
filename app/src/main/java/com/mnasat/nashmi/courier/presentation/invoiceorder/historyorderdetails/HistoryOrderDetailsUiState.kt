package com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails

import android.content.Context
import android.view.View
import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.mnasat.nashmi.courier.R
import com.shgardi.basecore.data.OrderType
import kotlin.math.absoluteValue

@Keep
data class HistoryOrderDetailsUiState(
    val order: OrderUiState? = null,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null
)

@Keep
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
        if (orderType in listOf(
                OrderType.Type.FOOD,
                OrderType.Type.Logistic,
                OrderType.Type.SHIPMENT_SERVICE
            ) || invoice.invoiceImage == null
        ) View.GONE else View.VISIBLE
}

@Keep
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

@Keep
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

@Keep
data class InvoiceUiState(
    val invoiceImage: String? = null,
    val cashFromCustomerUi: Float = 0f,
    val cashToStoreUi: Float = 0f,
    val deliveryFees: Float = 0f,
    val tips: Float = 0f,
    val estimatingOrderPrice: Int? = null,
    val wallet: Float = 0f,
    val profit: Float = 0f,
    val walletLabel: String = "",
    var walletAction: Float? = 0.0f
) {
    fun cashToStoreStr(context: Context) = if (cashToStoreUi != 0.0f)
        cashToStoreUi.toString().plus(context.getString(R.string.sar))
    else context.getString(R.string.nothing)

    fun deliveryFeesStr(context: Context) =
        deliveryFees.toString().plus(" ").plus(context.getString(R.string.sar))

    fun tipsStr(context: Context) = tips.toString().plus(" ").plus(context.getString(R.string.sar))

    fun cashFromCustomerStr(context: Context) = if (cashFromCustomerUi != 0.0f)
        cashFromCustomerUi.toString().plus(" ").plus(context.getString(R.string.sar))
    else context.getString(R.string.nothing)

    fun walletStr(context: Context) =
        wallet.toString().plus(" ").plus(context.getString(R.string.sar))

    fun profitStr(context: Context) =
        profit.toString().plus(" ").plus(context.getString(R.string.sar))

    fun getWalletActionLabel(context: Context) = if (walletAction!! < 0f)
        context.getString(R.string.deduction_from_wallet)
    else context.getString(R.string.compensation_to_wallet)

    fun getActionWallet(context: Context) =
        walletAction?.absoluteValue?.toString().plus(" ${context.getString(R.string.sar)}")

    fun getWalletActionVisibility() = if (walletAction!! == 0f) View.GONE else View.VISIBLE

    val tipVisibility
        get() = if (tips > 0) View.VISIBLE else View.GONE

}

@Keep
data class AddressUiState(
    val from: String = "",
    val to: String = ""
)

@Keep
data class ProductUiState(
    val id: Long,
    val image: String? = null,
    val quantity: Int = 0,
    val name: String = "",
    val description: String = "",
    val totalPrice: Int = 0,
    val skuSize: String = "",
    val priceVisibility: Int = View.VISIBLE
) {

    val quantityStr
        get() = quantity.toString()
    val totalPriceStr
        get() = if (totalPrice > 0) "$totalPrice SAR" else ""
    val detailsVisibility
        get() = if (description.isEmpty()) View.GONE else View.VISIBLE

    fun getItemPrice(context: Context) =
        totalPrice.toString().plus(" ").plus(context.getString(R.string.currency_unit))

    fun getProductName() = name

    fun getSkuName() = skuSize

}
